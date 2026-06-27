package ru.teatr.theatre;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ru.teatr.api.ApiException;
import ru.teatr.api.Ordering;
import ru.teatr.theatre.dto.SessionDto;
import ru.teatr.theatre.dto.SessionUpsertRequest;

@Service
public class SessionService {
    private static final int PAGE_SIZE = 20;
    private static final Map<String, String> SESSION_ORDERING = Map.of(
        "starts_at", "startsAt",
        "price", "price",
        "created_at", "createdAt"
    );

    private final TheatreSessionRepository sessions;
    private final PlayRepository plays;
    private final HallRepository halls;
    private final BookingRepository bookings;

    public SessionService(TheatreSessionRepository sessions, PlayRepository plays, HallRepository halls, BookingRepository bookings) {
        this.sessions = sessions;
        this.plays = plays;
        this.halls = halls;
        this.bookings = bookings;
    }

    public Page<TheatreSessionEntity> list(String search, String ordering, int page) {
        int safePage = Math.max(page, 1);
        Sort sort = Ordering.parse(ordering, SESSION_ORDERING);
        Pageable pageable = PageRequest.of(safePage - 1, PAGE_SIZE, sort);
        return sessions.search(search, pageable);
    }

    public TheatreSessionEntity getOrThrow(long id) {
        return sessions.findDetailedById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Сеанс не найден."));
    }

    public SessionDto toDto(TheatreSessionEntity s) {
        int reserved = bookings.sumQuantityBySessionIdExcludingStatus(s.getId(), BookingStatus.CANCELLED);
        int available = Math.max(s.getHall().getSeats() - reserved, 0);
        return SessionDto.from(s, reserved, available);
    }

    public TheatreSessionEntity create(SessionUpsertRequest req) {
        TheatreSessionEntity s = new TheatreSessionEntity();
        apply(s, req);
        return sessions.save(s);
    }

    public TheatreSessionEntity update(long id, SessionUpsertRequest req) {
        TheatreSessionEntity s = getOrThrow(id);
        apply(s, req);
        return sessions.save(s);
    }

    public void delete(long id) {
        TheatreSessionEntity s = getOrThrow(id);
        sessions.delete(s);
    }

    private void apply(TheatreSessionEntity s, SessionUpsertRequest req) {
        var play = plays.findById(req.getPlayId())
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Некорректный play_id."));
        var hall = halls.findById(req.getHallId())
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Некорректный hall_id."));

        OffsetDateTime startsAt = req.getStartsAt();
        if (startsAt == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "starts_at обязателен.");
        }

        s.setPlay(play);
        s.setHall(hall);
        s.setStartsAt(startsAt);
        s.setPrice(req.getPrice());
        s.setActive(req.isIsActive());
    }
}

