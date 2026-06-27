package ru.teatr.core;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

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

/**
 * Скрипт для генерации тестовых данных.
 * Запуск через Maven с указанием главного класса:
 * mvnw spring-boot:run -Dspring-boot.run.main-class=ru.teatr.core.GenerateDataScript -Dspring-boot.run.arguments="--spring.profiles.active=generate-data"
 */
@SpringBootApplication
@EnableConfigurationProperties(ru.teatr.config.AppProperties.class)
@ComponentScan(
    basePackages = "ru.teatr",
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ANNOTATION,
        classes = RestController.class
    )
)
public class GenerateDataScript {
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

    public static void main(String[] args) {
        System.out.println("Запуск генератора данных...");
        SpringApplication.run(GenerateDataScript.class, args);
    }

    @Bean
    @Profile("generate-data")
    @Transactional
    public CommandLineRunner generateData(
        UserRepository userRepository,
        HallRepository hallRepository,
        PlayRepository playRepository,
        TheatreSessionRepository sessionRepository,
        BookingRepository bookingRepository
    ) {
        return args -> {
            PasswordEncoder encoder = new BCryptPasswordEncoder();
            Random random = new Random();

            int usersCount = getIntArg(args, "users", 20);
            int hallsCount = getIntArg(args, "halls", 3);
            int playsCount = getIntArg(args, "plays", 10);
            int sessionsCount = getIntArg(args, "sessions", 30);
            int bookingsCount = getIntArg(args, "bookings", 50);
            boolean clear = hasArg(args, "clear");

            System.out.println("Параметры генерации:");
            System.out.println("  Пользователи: " + usersCount);
            System.out.println("  Залы: " + hallsCount);
            System.out.println("  Спектакли: " + playsCount);
            System.out.println("  Сеансы: " + sessionsCount);
            System.out.println("  Бронирования: " + bookingsCount);
            System.out.println("  Очистить существующие: " + clear);
            System.out.println();

            try {
                if (clear) {
                    System.out.println("Очистка существующих данных...");
                    bookingRepository.deleteAll();
                    sessionRepository.deleteAll();
                    playRepository.deleteAll();
                    hallRepository.deleteAll();
                    userRepository.findAll().stream()
                        .filter(u -> u.getRole() != UserRole.ADMIN)
                        .forEach(userRepository::delete);
                    System.out.println("Данные очищены");
                }

                System.out.println("Создание пользователей...");
                List<UserEntity> users = createUsers(userRepository, encoder, random, usersCount);
                System.out.println("✓ Создано " + users.size() + " пользователей");

                System.out.println("Создание залов...");
                List<HallEntity> halls = createHalls(hallRepository, random, hallsCount);
                System.out.println("✓ Создано " + halls.size() + " залов");

                System.out.println("Создание спектаклей...");
                List<PlayEntity> plays = createPlays(playRepository, random, playsCount);
                System.out.println("✓ Создано " + plays.size() + " спектаклей");

                System.out.println("Создание сеансов...");
                List<TheatreSessionEntity> sessions = createSessions(
                    sessionRepository, random, sessionsCount, halls, plays
                );
                System.out.println("✓ Создано " + sessions.size() + " сеансов");

                System.out.println("Создание бронирований...");
                List<BookingEntity> bookings = createBookings(
                    bookingRepository, random, bookingsCount, sessions, users
                );
                System.out.println("✓ Создано " + bookings.size() + " бронирований");

                System.out.println();
                System.out.println("✓✓✓ Генерация данных завершена успешно! ✓✓✓");
            } catch (Exception ex) {
                System.err.println("ОШИБКА при генерации данных:");
                ex.printStackTrace();
                System.exit(1);
            }
        };
    }

    private static int getIntArg(String[] args, String name, int defaultValue) {
        for (int i = 0; i < args.length - 1; i++) {
            if (("--" + name).equals(args[i])) {
                try {
                    return Integer.parseInt(args[i + 1]);
                } catch (NumberFormatException e) {
                    return defaultValue;
                }
            }
        }
        return defaultValue;
    }

    private static boolean hasArg(String[] args, String name) {
        for (String arg : args) {
            if (("--" + name).equals(arg)) {
                return true;
            }
        }
        return false;
    }

    private static List<UserEntity> createUsers(
        UserRepository repository, PasswordEncoder encoder, Random random, int count
    ) {
        List<UserEntity> users = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            String username = String.format("%s_%s_%d", firstName.toLowerCase(), lastName.toLowerCase(), i + 1);

            while (repository.findByUsername(username).isPresent()) {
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
            user.setPasswordHash(encoder.encode("password123"));
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPhone(phone);
            user.setRole(role);
            user.setActive(true);
            user.setDateJoined(Instant.now());

            users.add(repository.save(user));
        }
        return users;
    }

    private static List<HallEntity> createHalls(HallRepository repository, Random random, int count) {
        List<HallEntity> halls = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String name = HALL_NAMES[random.nextInt(HALL_NAMES.length)];
            final int index = i;
            boolean exists;
            do {
                final String checkName = name;
                exists = repository.findAll().stream().anyMatch(h -> h.getName().equals(checkName));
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

            halls.add(repository.save(hall));
        }
        return halls;
    }

    private static List<PlayEntity> createPlays(PlayRepository repository, Random random, int count) {
        List<PlayEntity> plays = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String title = PLAY_TITLES[random.nextInt(PLAY_TITLES.length)];
            String genre = GENRES[random.nextInt(GENRES.length)];
            final int index = i;
            boolean exists;
            do {
                final String checkTitle = title;
                final String checkGenre = genre;
                exists = repository.findAll().stream()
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

            plays.add(repository.save(play));
        }
        return plays;
    }

    private static List<TheatreSessionEntity> createSessions(
        TheatreSessionRepository repository,
        Random random,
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

            sessions.add(repository.save(session));
        }

        return sessions;
    }

    private static List<BookingEntity> createBookings(
        BookingRepository repository,
        Random random,
        int count,
        List<TheatreSessionEntity> sessions,
        List<UserEntity> users
    ) {
        if (sessions.isEmpty() || users.isEmpty()) {
            return List.of();
        }

        List<UserEntity> spectators = users.stream()
            .filter(u -> u.getRole() == UserRole.SPECTATOR)
            .collect(Collectors.toList());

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

            bookings.add(repository.save(booking));
        }

        return bookings;
    }
}

