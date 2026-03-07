package com.sb_maven.playground.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sb_maven.playground.dto.CreateReservationRequest;
import com.sb_maven.playground.service.HotelService;

@Controller
@RequestMapping("/hotel")
public class HotelViewController {

    private final HotelService hotelService;

    public HotelViewController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public String showHotelPage(Model model) {
        model.addAttribute("hotelName", "Advaith Hotel");
        model.addAttribute("rooms", hotelService.getAllRooms());
        return "hotel";
    }

    @GetMapping("/reservations")
    public String showReservations(Model model) {
        model.addAttribute("reservations", hotelService.getAllReservations());
        return "reservations";
    }

    @PostMapping("/reserve")
    public String reserveRoom(
            @RequestParam Long roomId,
            @RequestParam String guestName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate,
            RedirectAttributes redirectAttributes
    ) {
        try {
            CreateReservationRequest request = new CreateReservationRequest();
            request.setRoomId(roomId);
            request.setGuestName(guestName);
            request.setCheckInDate(checkInDate);
            request.setCheckOutDate(checkOutDate);

            hotelService.createReservation(request);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Reservation confirmed for " + guestName + "."
            );
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/hotel";
    }
}

