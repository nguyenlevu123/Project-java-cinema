package com.re.bookmanagement.model.dto;

public class MovieStatsDTO {
    private final long total;
    private final long activeNow;
    private final long upcoming;
    private final long inactive;

    public MovieStatsDTO(long total, long activeNow, long upcoming, long inactive) {
        this.total = total;
        this.activeNow = activeNow;
        this.upcoming = upcoming;
        this.inactive = inactive;
    }

    public long getTotal() {
        return total;
    }

    public long getActiveNow() {
        return activeNow;
    }

    public long getUpcoming() {
        return upcoming;
    }

    public long getInactive() {
        return inactive;
    }
}
