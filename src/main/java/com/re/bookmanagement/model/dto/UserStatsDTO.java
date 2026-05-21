package com.re.bookmanagement.model.dto;

public class UserStatsDTO {
    private final long total;
    private final long staffCount;
    private final long customerCount;
    private final long lockedCount;

    public UserStatsDTO(long total, long staffCount, long customerCount, long lockedCount) {
        this.total = total;
        this.staffCount = staffCount;
        this.customerCount = customerCount;
        this.lockedCount = lockedCount;
    }

    public long getTotal() {
        return total;
    }

    public long getStaffCount() {
        return staffCount;
    }

    public long getCustomerCount() {
        return customerCount;
    }

    public long getLockedCount() {
        return lockedCount;
    }
}
