package ru.teatr.theatre;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ru.teatr.api.ApiException;
import ru.teatr.api.Ordering;
import ru.teatr.accounts.UserEntity;
import ru.teatr.accounts.UserService;
import ru.teatr.accounts.UserRole;
import ru.teatr.security.AuthUserDetails;
import ru.teatr.theatre.dto.BookingCreateRequest;
import ru.teatr.theatre.dto.BookingDto;
import ru.teatr.theatre.dto.BookingUpdateRequest;

@Service
public class BookingService {
    private static final int PAGE_SIZE = 20;
    private static final Map<String, String> BOOKING_ORDERING = Map.of(
        "created_at", "createdAt",
        "status", "status",
        "quantity", "quantity"
    );

    private static final EnumSet<UserRole> CAN_VIEW_ALL = EnumSet.of(UserRole.CASHIER, UserRole.MANAGER, UserRole.ADMIN);
    private static final EnumSet<UserRole> CAN_CANCEL_ANY = EnumSet.of(UserRole.CASHIER, UserRole.MANAGER, UserRole.ADMIN);

    private final BookingRepository bookings;
    private final SessionService sessions;
    private final UserService users;

    public BookingService(BookingRepository bookings, SessionService sessions, UserService users) {
        this.bookings = bookings;
        this.sessions = sessions;
        this.users = users;
    }

    public BookingDto retrieve(AuthUserDetails principal, long id) {
        BookingEntity booking = bookings.findDetailedById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Бронирование не найдено."));

        boolean canViewAll = principal.getRole() != null && CAN_VIEW_ALL.contains(principal.getRole());
        boolean isOwner = booking.getUser().getId() == principal.getId();
        if (!canViewAll && !isOwner) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Нет доступа к этому бронированию.");
        }

        return toDto(booking);
    }

    public Page<BookingEntity> list(AuthUserDetails principal, String search, String ordering, int page) {
        int safePage = Math.max(page, 1);
        Sort sort = Ordering.parse(ordering, BOOKING_ORDERING);
        Pageable pageable = PageRequest.of(safePage - 1, PAGE_SIZE, sort);

        BookingStatus status = null;
        if (search != null && !search.isBlank()) {
            try {
                status = BookingStatus.fromCode(search);
            } catch (IllegalArgumentException ignored) {
                status = null;
            }
        }

        if (principal.getRole() != null && CAN_VIEW_ALL.contains(principal.getRole())) {
            return bookings.searchAll(search, status, pageable);
        }
        return bookings.searchByUserId(principal.getId(), search, status, pageable);
    }

    public BookingDto create(AuthUserDetails principal, BookingCreateRequest req) {
        UserEntity user = users.findByIdOrThrow(principal.getId());
        TheatreSessionEntity session = sessions.getOrThrow(req.getSessionId());
        validateBookingAllowed(session);

        int reserved = bookings.sumQuantityBySessionIdExcludingStatus(session.getId(), BookingStatus.CANCELLED);
        int available = session.getHall().getSeats() - reserved;
        if (req.getQuantity() > available) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Недостаточно мест. Доступно: " + Math.max(available, 0) + ".");
        }

        BookingEntity b = new BookingEntity();
        b.setUser(user);
        b.setSession(session);
        b.setQuantity(req.getQuantity());
        b.setStatus(BookingStatus.PENDING);
        BookingEntity saved = bookings.save(b);
        return toDto(saved);
    }

    public BookingDto update(AuthUserDetails principal, long id, BookingUpdateRequest req) {
        BookingEntity booking = bookings.findDetailedById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Бронирование не найдено."));

        boolean isOwner = booking.getUser().getId() == principal.getId();
        boolean isAdmin = principal.getRole() == UserRole.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Изменять чужие бронирования может только администратор.");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Изменять можно только бронирование со статусом 'pending'.");
        }

        if (req.getSessionId() != null && req.getSessionId() != booking.getSession().getId()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Нельзя изменить сеанс у существующего бронирования. Создайте новое бронирование.");
        }

        TheatreSessionEntity session = booking.getSession();
        validateBookingAllowed(session);

        int reserved = bookings.sumQuantityBySessionIdExcludingStatus(session.getId(), BookingStatus.CANCELLED);
        int existing = booking.getQuantity();
        int availableForUpdate = session.getHall().getSeats() - reserved + existing;
        if (req.getQuantity() > availableForUpdate) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Недостаточно мест. Доступно: " + Math.max(availableForUpdate, 0) + ".");
        }

        booking.setQuantity(req.getQuantity());
        BookingEntity saved = bookings.save(booking);
        return toDto(saved);
    }

    public BookingDto confirm(AuthUserDetails principal, long id) {
        if (!(principal.getRole() == UserRole.CASHIER || principal.getRole() == UserRole.ADMIN)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Подтверждать бронирования может только кассир или администратор.");
        }

        BookingEntity booking = bookings.findDetailedById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Бронирование не найдено."));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Подтвердить можно только бронирование со статусом 'pending'.");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(Instant.now());
        BookingEntity saved = bookings.save(booking);
        return toDto(saved);
    }

    public BookingDto cancel(AuthUserDetails principal, long id) {
        BookingEntity booking = bookings.findDetailedById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Бронирование не найдено."));

        boolean canCancelAny = principal.getRole() != null && CAN_CANCEL_ANY.contains(principal.getRole());
        boolean isOwner = booking.getUser().getId() == principal.getId();
        if (!canCancelAny && !isOwner) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Нельзя отменить чужое бронирование.");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return toDto(booking);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(Instant.now());
        BookingEntity saved = bookings.save(booking);
        return toDto(saved);
    }

    public void delete(AuthUserDetails principal, long id) {
        if (principal.getRole() != UserRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Удалять бронирования из базы данных может только администратор.");
        }
        BookingEntity booking = bookings.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Бронирование не найдено."));
        bookings.delete(booking);
    }

    public BookingDto toDto(BookingEntity booking) {
        TheatreSessionEntity session = booking.getSession();
        var sessionDto = sessions.toDto(session);
        return BookingDto.from(booking, sessionDto);
    }

    private static void validateBookingAllowed(TheatreSessionEntity session) {
        if (!session.isActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Сеанс недоступен (неактивен).");
        }
        if (session.getStartsAt() != null && session.getStartsAt().toInstant().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Нельзя бронировать сеанс, который уже начался/завершился.");
        }
    }
}
