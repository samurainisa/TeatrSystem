package ru.teatr.core;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.teatr.accounts.UserEntity;
import ru.teatr.accounts.UserRepository;
import ru.teatr.accounts.UserRole;
import ru.teatr.theatre.BookingEntity;
import ru.teatr.theatre.BookingRepository;
import ru.teatr.theatre.BookingStatus;
import ru.teatr.theatre.HallEntity;
import ru.teatr.theatre.HallRepository;
import ru.teatr.theatre.PlayEntity;
import ru.teatr.theatre.PlayRepository;
import ru.teatr.theatre.TheatreSessionEntity;
import ru.teatr.theatre.TheatreSessionRepository;

@Service
public class DataGeneratorService {
    private static final Logger log = LoggerFactory.getLogger(DataGeneratorService.class);
    private static final String[] FIRST_NAMES = {
        "Александр", "Мария", "Дмитрий", "Анна", "Иван", "Елена",
        "Сергей", "Ольга", "Андрей", "Татьяна", "Николай", "Наталья",
        "Павел", "Ирина", "Михаил", "Светлана"
    };

    private static final String[] LAST_NAMES = {
        "Иванов", "Петров", "Сидоров", "Смирнов", "Кузнецов", "Попов",
        "Васильев", "Соколов", "Михайлов", "Новиков"
    };

    private static final String[] HALL_NAMES = {
        "Большой зал", "Малый зал", "Камерный зал", "Экспериментальный зал",
        "Детский зал", "VIP зал", "Летний зал", "Зал имени Чехова"
    };

    private static final String[] HALL_DESCRIPTIONS = {
        "Просторный зал с отличной акустикой",
        "Уютный камерный зал для небольших постановок",
        "Современный зал с новейшим оборудованием",
        "Исторический зал с богатой историей",
        "Зал для детских спектаклей"
    };

    private static final String[] PLAY_TITLES = {
        "Гамлет", "Ромео и Джульетта", "Ревизор", "Вишнёвый сад",
        "Три сестры", "Чайка", "Дядя Ваня", "Гроза", "Бесприданница",
        "Снегурочка", "Лебединое озеро", "Щелкунчик", "Спящая красавица",
        "Евгений Онегин", "Пиковая дама", "Борис Годунов", "Маскарад",
        "Горе от ума", "Недоросль"
    };

    private static final String[] GENRES = {
        "Драма", "Комедия", "Трагедия", "Мюзикл", "Балет", "Опера",
        "Трагикомедия", "Мелодрама", "Детектив", "Фантастика"
    };

    private static final String[] AGE_RATINGS = {"0+", "6+", "12+", "16+", "18+"};

    private static final String[] PLAY_DESCRIPTIONS = {
        "Классическая постановка великого произведения",
        "Современная интерпретация известного сюжета",
        "Новаторская постановка с элементами современного театра",
        "Традиционная постановка в классическом стиле",
        "Экспериментальная постановка"
    };

    private static final int[] DURATIONS = {60, 75, 90, 105, 120, 135, 150};
    private static final int[] SEATS_COUNTS = {50, 80, 100, 120, 150, 200, 250, 300};
    private static final int[] SESSION_HOURS = {14, 15, 16, 17, 18, 19, 20};
    private static final int[] SESSION_MINUTES = {0, 15, 30, 45};

    private final UserRepository userRepository;
    private final HallRepository hallRepository;
    private final PlayRepository playRepository;
    private final TheatreSessionRepository sessionRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final Random random = new Random();

    public DataGeneratorService(
        UserRepository userRepository,
        HallRepository hallRepository,
        PlayRepository playRepository,
        TheatreSessionRepository sessionRepository,
        BookingRepository bookingRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.hallRepository = hallRepository;
        this.playRepository = playRepository;
        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public record GenerateResult(
        int usersCreated,
        int hallsCreated,
        int playsCreated,
        int sessionsCreated,
        int bookingsCreated,
        String message
    ) {}

    @Transactional
    public GenerateResult generate(
        int usersCount,
        int hallsCount,
        int playsCount,
        int sessionsCount,
        int bookingsCount,
        boolean clear
    ) {
        try {
            log.info("Начало генерации данных: users={}, halls={}, plays={}, sessions={}, bookings={}, clear={}",
                usersCount, hallsCount, playsCount, sessionsCount, bookingsCount, clear);

            if (clear) {
                log.info("Очистка существующих данных...");
                // Удаляем в правильном порядке из-за внешних ключей
                bookingRepository.deleteAll();
                sessionRepository.deleteAll();
                playRepository.deleteAll();
                hallRepository.deleteAll();
                // Не удаляем всех пользователей, чтобы не удалить админа
                // Удаляем только не-админов
                userRepository.findAll().stream()
                    .filter(u -> u.getRole() != UserRole.ADMIN)
                    .forEach(userRepository::delete);
                log.info("Данные очищены");
            }

            List<UserEntity> users = createUsers(usersCount);
            log.info("Создано {} пользователей", users.size());

            List<HallEntity> halls = createHalls(hallsCount);
            log.info("Создано {} залов", halls.size());

            List<PlayEntity> plays = createPlays(playsCount);
            log.info("Создано {} спектаклей", plays.size());

            List<TheatreSessionEntity> sessions = createSessions(sessionsCount, halls, plays);
            log.info("Создано {} сеансов", sessions.size());

            List<BookingEntity> bookings = createBookings(bookingsCount, sessions, users);
            log.info("Создано {} бронирований", bookings.size());

            log.info("Генерация данных завершена успешно");
            return new GenerateResult(
                users.size(),
                halls.size(),
                plays.size(),
                sessions.size(),
                bookings.size(),
                "Данные успешно сгенерированы"
            );
        } catch (Exception ex) {
            log.error("Ошибка при генерации данных", ex);
            throw ex;
        }
    }

    private List<UserEntity> createUsers(int count) {
        List<UserEntity> users = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            String username = String.format("%s_%s_%d", firstName.toLowerCase(), lastName.toLowerCase(), i + 1);

            while (userRepository.findByUsername(username).isPresent()) {
                username = String.format("%s_%s_%d_%d", firstName.toLowerCase(), lastName.toLowerCase(), i + 1, random.nextInt(1000));
            } 

            String email = username + "@example.com";
            String phone = String.format("+7%d%07d", 900 + random.nextInt(100), random.nextInt(10000000));

            UserRole role = switch (random.nextInt(100)) {
                case 0, 1, 2, 3, 4 -> UserRole.ADMIN;
                case 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 -> UserRole.MANAGER;
                case 15, 16, 17, 18, 19, 20, 21, 22, 23, 24 -> UserRole.CASHIER;
                default -> UserRole.SPECTATOR;
            };

            UserEntity user = new UserEntity();
            user.setUsername(username);
            user.setPasswordHash(passwordEncoder.encode("password123"));
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPhone(phone);
            user.setRole(role);
            user.setActive(true);
            user.setDateJoined(Instant.now());

            users.add(userRepository.save(user));
        }

        return users;
    }

    private List<HallEntity> createHalls(int count) {
        List<HallEntity> halls = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String name = HALL_NAMES[random.nextInt(HALL_NAMES.length)];
            final int index = i;
            boolean exists;
            do {
                final String checkName = name;
                exists = hallRepository.findAll().stream().anyMatch(h -> h.getName().equals(checkName));
                if (exists) {
                    name = HALL_NAMES[random.nextInt(HALL_NAMES.length)] + " " + (index + 1);
                }
            } while (exists);
            final String finalName = name;

            int seats = SEATS_COUNTS[random.nextInt(SEATS_COUNTS.length)];
            String description = HALL_DESCRIPTIONS[random.nextInt(HALL_DESCRIPTIONS.length)];

            HallEntity hall = new HallEntity();
            hall.setName(finalName);
            hall.setSeats(seats);
            hall.setDescription(description);

            halls.add(hallRepository.save(hall));
        }

        return halls;
    }

    private List<PlayEntity> createPlays(int count) {
        List<PlayEntity> plays = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String title = PLAY_TITLES[random.nextInt(PLAY_TITLES.length)];
            String genre = GENRES[random.nextInt(GENRES.length)];
            final int index = i;
            boolean exists;
            do {
                final String checkTitle = title;
                final String checkGenre = genre;
                exists = playRepository.findAll().stream()
                    .anyMatch(p -> p.getTitle().equals(checkTitle) && p.getGenre().equals(checkGenre));
                if (exists) {
                    title = PLAY_TITLES[random.nextInt(PLAY_TITLES.length)] + " (" + (index + 1) + ")";
                }
            } while (exists);
            final String finalTitle = title;
            final String finalGenre = genre;

            int duration = DURATIONS[random.nextInt(DURATIONS.length)];
            String ageRating = AGE_RATINGS[random.nextInt(AGE_RATINGS.length)];
            String description = PLAY_DESCRIPTIONS[random.nextInt(PLAY_DESCRIPTIONS.length)];

            PlayEntity play = new PlayEntity();
            play.setTitle(finalTitle);
            play.setGenre(finalGenre);
            play.setAgeRating(ageRating);
            play.setDurationMinutes(duration);
            play.setDescription(description);

            plays.add(playRepository.save(play));
        }

        return plays;
    }

    private List<TheatreSessionEntity> createSessions(
        int count,
        List<HallEntity> halls,
        List<PlayEntity> plays
    ) {
        if (halls.isEmpty() || plays.isEmpty()) {
            return List.of();
        }

        List<TheatreSessionEntity> sessions = new ArrayList<>();
        Set<String> usedCombinations = new HashSet<>();

        for (int i = 0; i < count; i++) {
            PlayEntity play = plays.get(random.nextInt(plays.size()));
            HallEntity hall = halls.get(random.nextInt(halls.size()));

            int daysAhead = random.nextInt(61);
            int hour = SESSION_HOURS[random.nextInt(SESSION_HOURS.length)];
            int minute = SESSION_MINUTES[random.nextInt(SESSION_MINUTES.length)];

            OffsetDateTime startsAt = OffsetDateTime.now(ZoneOffset.UTC)
                .plusDays(daysAhead)
                .withHour(hour)
                .withMinute(minute)
                .withSecond(0)
                .withNano(0);

            String combination = hall.getId() + "_" + startsAt.toString();
            while (usedCombinations.contains(combination)) {
                daysAhead = random.nextInt(61);
                hour = SESSION_HOURS[random.nextInt(SESSION_HOURS.length)];
                minute = SESSION_MINUTES[random.nextInt(SESSION_MINUTES.length)];
                startsAt = OffsetDateTime.now(ZoneOffset.UTC)
                    .plusDays(daysAhead)
                    .withHour(hour)
                    .withMinute(minute)
                    .withSecond(0)
                    .withNano(0);
                combination = hall.getId() + "_" + startsAt.toString();
            }
            usedCombinations.add(combination);

            BigDecimal price = BigDecimal.valueOf(500 + random.nextInt(4501));
            boolean active = random.nextInt(4) != 0;

            TheatreSessionEntity session = new TheatreSessionEntity();
            session.setPlay(play);
            session.setHall(hall);
            session.setStartsAt(startsAt);
            session.setPrice(price);
            session.setActive(active);

            sessions.add(sessionRepository.save(session));
        }

        return sessions;
    }

    private List<BookingEntity> createBookings(
        int count,
        List<TheatreSessionEntity> sessions,
        List<UserEntity> users
    ) {
        if (sessions.isEmpty() || users.isEmpty()) {
            return List.of();
        }

        List<UserEntity> spectators = users.stream()
            .filter(u -> u.getRole() == UserRole.SPECTATOR)
            .toList();

        if (spectators.isEmpty()) {
            spectators = users;
        }

        List<BookingEntity> bookings = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            UserEntity user = spectators.get(random.nextInt(spectators.size()));
            TheatreSessionEntity session = sessions.get(random.nextInt(sessions.size()));

            int maxQuantity = Math.min(5, session.getHall().getSeats());
            int quantity = 1 + random.nextInt(maxQuantity);

            BookingStatus status = switch (random.nextInt(10)) {
                case 0 -> BookingStatus.CANCELLED;
                case 1, 2, 3, 4 -> BookingStatus.CONFIRMED;
                default -> BookingStatus.PENDING;
            };

            BookingEntity booking = new BookingEntity();
            booking.setUser(user);
            booking.setSession(session);
            booking.setQuantity(quantity);
            booking.setStatus(status);

            if (status == BookingStatus.CONFIRMED) {
                booking.setConfirmedAt(Instant.now().minusSeconds(3600L * (1 + random.nextInt(48))));
            }

            if (status == BookingStatus.CANCELLED) {
                booking.setCancelledAt(Instant.now().minusSeconds(3600L * (1 + random.nextInt(24))));
            }

            bookings.add(bookingRepository.save(booking));
        }

        return bookings;
    }
}

