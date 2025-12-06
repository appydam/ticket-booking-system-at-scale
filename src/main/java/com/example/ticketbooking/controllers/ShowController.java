package com.example.ticketbooking.controllers;

import com.example.ticketbooking.dtos.SeatDto;
import com.example.ticketbooking.services.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shows")
@RequiredArgsConstructor
public class ShowController {

    private final InventoryService inventoryService;

    @GetMapping("/{id}/seats")
    public ResponseEntity<List<SeatDto>> getShowSeats(@PathVariable Long id) {
        List<SeatDto> seats = inventoryService.getSeatMapForShow(id);
        return ResponseEntity.ok(seats);
    }
}
