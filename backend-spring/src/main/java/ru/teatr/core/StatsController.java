package ru.teatr.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.teatr.accounts.UserRepository;
import ru.teatr.theatre.BookingRepository;
import ru.teatr.theatre.HallRepository;
import ru.teatr.theatre.PlayRepository;
import ru.teatr.theatre.TheatreSessionRepository;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final UserRepository users;
    private final PlayRepository plays;
    private final HallRepository halls;
    private final TheatreSessionRepository sessions;
    private final BookingRepository bookings;

    public StatsController(
        UserRepository users,
        PlayRepository plays,
        HallRepository halls,
        TheatreSessionRepository sessions,
        BookingRepository bookings
    ) {
        this.users = users;
        this.plays = plays;
        this.halls = halls;
        this.sessions = sessions;
        this.bookings = bookings;
    }

    @GetMapping("/")
    public StatsDto stats() {
        long usersTotal = users.count();
        long playsTotal = plays.count();
        long hallsTotal = halls.count();
        long sessionsTotal = sessions.count();
        long bookingsTotal = bookings.count();

        var byStatus = new HashMap<String, Long>();
        for (var row : bookings.countByStatus()) {
            if (row.getStatus() != null) {
                byStatus.put(row.getStatus().getCode(), row.getTotal());
            }
        }

        Long avgWaitSeconds = null;
        Double avg = bookings.avgConfirmationWaitSeconds();
        if (avg != null) {
            avgWaitSeconds = BigDecimal.valueOf(avg).setScale(0, RoundingMode.HALF_UP).longValue();
        }

        return new StatsDto(
            usersTotal,
            playsTotal,
            hallsTotal,
            sessionsTotal,
            bookingsTotal,
            byStatus,
            avgWaitSeconds
        );
    }
}

