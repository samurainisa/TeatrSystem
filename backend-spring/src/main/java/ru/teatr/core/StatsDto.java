package ru.teatr.core;

import java.util.Map;

public class StatsDto {
    private final long usersTotal;
    private final long playsTotal;
    private final long hallsTotal;
    private final long sessionsTotal;
    private final long bookingsTotal;
    private final Map<String, Long> bookingsByStatus;
    private final Long avgBookingConfirmationWaitSeconds;

    public StatsDto(
        long usersTotal,
        long playsTotal,
        long hallsTotal,
        long sessionsTotal,
        long bookingsTotal,
        Map<String, Long> bookingsByStatus,
        Long avgBookingConfirmationWaitSeconds
    ) {
        this.usersTotal = usersTotal;
        this.playsTotal = playsTotal;
        this.hallsTotal = hallsTotal;
        this.sessionsTotal = sessionsTotal;
        this.bookingsTotal = bookingsTotal;
        this.bookingsByStatus = bookingsByStatus;
        this.avgBookingConfirmationWaitSeconds = avgBookingConfirmationWaitSeconds;
    }

    public long getUsersTotal() {
        return usersTotal;
    }

    public long getPlaysTotal() {
        return playsTotal;
    }

    public long getHallsTotal() {
        return hallsTotal;
    }

    public long getSessionsTotal() {
        return sessionsTotal;
    }

    public long getBookingsTotal() {
        return bookingsTotal;
    }

    public Map<String, Long> getBookingsByStatus() {
        return bookingsByStatus;
    }

    public Long getAvgBookingConfirmationWaitSeconds() {
        return avgBookingConfirmationWaitSeconds;
    }
}

