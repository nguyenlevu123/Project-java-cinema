package com.re.bookmanagement.model.dto;

import java.util.List;

public class ShowtimeGroupDTO {
    private String roomName;
    private List<ShowtimeTimeDTO> showtimes;

    public ShowtimeGroupDTO() {
    }

    public ShowtimeGroupDTO(String roomName, List<ShowtimeTimeDTO> showtimes) {
        this.roomName = roomName;
        this.showtimes = showtimes;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public List<ShowtimeTimeDTO> getShowtimes() {
        return showtimes;
    }

    public void setShowtimes(List<ShowtimeTimeDTO> showtimes) {
        this.showtimes = showtimes;
    }
}
