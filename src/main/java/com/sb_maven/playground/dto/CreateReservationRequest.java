package com.sb_maven.playground.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class CreateReservationRequest {

    private Long roomId;
    private String guestName;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
}

