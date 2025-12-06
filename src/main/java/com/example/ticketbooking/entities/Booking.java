package com.example.ticketbooking.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_booking_show", columnList = "show_id"),
        @Index(name = "idx_booking_ref", columnList = "booking_ref", unique = true),
        @Index(name = "idx_booking_idempotency", columnList = "idempotency_key", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking extends BaseEntity {

    @Column(length = 100)
    private String customerName;

    @Column(length = 100)
    private String customerEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, unique = true, length = 50)
    private String bookingRef;

    @Column(unique = true, length = 100)
    private String idempotencyKey;
}
