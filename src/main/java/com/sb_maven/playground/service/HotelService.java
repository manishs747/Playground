package com.sb_maven.playground.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.sb_maven.playground.dto.CreateReservationRequest;
import com.sb_maven.playground.model.Reservation;
import com.sb_maven.playground.model.ReservationStatus;
import com.sb_maven.playground.model.Room;

@Service
public class HotelService {

    private final Map<Long, Room> rooms = new ConcurrentHashMap<>();
    private final Map<Long, Reservation> reservations = new ConcurrentHashMap<>();
    private final AtomicLong roomIdSequence = new AtomicLong(0);
    private final AtomicLong reservationIdSequence = new AtomicLong(0);

    public HotelService() {
        seedRooms();
    }

    private void seedRooms() {
        addRoom("101", "Deluxe King", "DELUXE", 2, new BigDecimal("149.00"));
        addRoom("102", "Deluxe Twin", "DELUXE", 2, new BigDecimal("139.00"));
        addRoom("201", "Family Suite", "SUITE", 4, new BigDecimal("219.00"));
        addRoom("301", "Executive Suite", "SUITE", 2, new BigDecimal("259.00"));
    }

    private Room addRoom(String number, String name, String type, int capacity, BigDecimal pricePerNight) {
        Long id = roomIdSequence.incrementAndGet();
        Room room = new Room(id, number, name, type, capacity, pricePerNight, true);
        rooms.put(id, room);
        return room;
    }

    public List<Room> getAllRooms() {
        List<Room> list = new ArrayList<>(rooms.values());
        list.sort(Comparator.comparing(Room::getNumber));
        return list;
    }

    public Optional<Room> getRoomById(Long id) {
        return Optional.ofNullable(rooms.get(id));
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>(reservations.values());
        list.sort(Comparator.comparing(Reservation::getCheckInDate));
        return list;
    }

    public Reservation createReservation(CreateReservationRequest request) {
        if (request.getRoomId() == null) {
            throw new IllegalArgumentException("roomId is required");
        }
        if (request.getGuestName() == null || request.getGuestName().isBlank()) {
            throw new IllegalArgumentException("guestName is required");
        }
        if (request.getCheckInDate() == null || request.getCheckOutDate() == null) {
            throw new IllegalArgumentException("checkInDate and checkOutDate are required");
        }
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new IllegalArgumentException("checkOutDate must be after checkInDate");
        }

        Room room = getRoomById(request.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found with id " + request.getRoomId()));

        ensureDatesAvailable(room.getId(), request.getCheckInDate(), request.getCheckOutDate());

        Long id = reservationIdSequence.incrementAndGet();
        Reservation reservation = new Reservation(
                id,
                room.getId(),
                request.getGuestName(),
                request.getCheckInDate(),
                request.getCheckOutDate(),
                ReservationStatus.CONFIRMED
        );

        reservations.put(id, reservation);
        return reservation;
    }

    private void ensureDatesAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        boolean overlaps = reservations.values().stream()
                .filter(r -> r.getRoomId().equals(roomId) && r.getStatus() == ReservationStatus.CONFIRMED)
                .anyMatch(existing -> datesOverlap(
                        checkIn,
                        checkOut,
                        existing.getCheckInDate(),
                        existing.getCheckOutDate()
                ));

        if (overlaps) {
            throw new IllegalStateException("Room is not available for the selected dates");
        }
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !end1.isBefore(start2) && !start1.isAfter(end2);
    }
}

