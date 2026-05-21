package com.re.bookmanagement.model.dto;

import java.time.LocalDate;

public class DateOptionDTO {
    private LocalDate date;
    private int dayOfMonth;
    private String dayOfWeek;
    private String month;
    private boolean selected;

    public DateOptionDTO() {
    }

    public DateOptionDTO(LocalDate date, int dayOfMonth, String dayOfWeek, String month, boolean selected) {
        this.date = date;
        this.dayOfMonth = dayOfMonth;
        this.dayOfWeek = dayOfWeek;
        this.month = month;
        this.selected = selected;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getDayOfMonth() {
        return dayOfMonth;
    }

    public void setDayOfMonth(int dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
