package com.example.ticketbooking.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatDto {

    private Long seatId;
    private Long showSeatId;
    private String rowLabel;
    private Integer seatNumber;
    private String seatType;
    private String status;
    private BigDecimal price;
}
