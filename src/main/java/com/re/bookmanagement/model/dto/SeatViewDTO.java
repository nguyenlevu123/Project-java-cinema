package com.re.bookmanagement.model.dto;

public class SeatViewDTO {
    private Long id;
    private String seatName;
    private String rowLabel;
    private int seatNumber;
    private String status;
    private boolean booked;

    public SeatViewDTO() {
    }

    public SeatViewDTO(Long id, String seatName, String rowLabel, int seatNumber, String status, boolean booked) {
        this.id = id;
        this.seatName = seatName;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.status = status;
        this.booked = booked;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeatName() {
        return seatName;
    }

    public void setSeatName(String seatName) {
        this.seatName = seatName;
    }

    public String getRowLabel() {
        return rowLabel;
    }

    public void setRowLabel(String rowLabel) {
        this.rowLabel = rowLabel;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}

