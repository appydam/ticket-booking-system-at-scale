package com.example.ticketbooking.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatLock {

    private Long userId;
    private LocalDateTime expiresAt;
}
