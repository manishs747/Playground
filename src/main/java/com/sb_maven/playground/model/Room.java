package com.sb_maven.playground.model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    private Long id;
    private String number;
    private String name;
    private String type;
    private int capacity;
    private BigDecimal pricePerNight;
    private boolean available;
}

