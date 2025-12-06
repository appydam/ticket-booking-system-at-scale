package com.example.ticketbooking.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "show_seats", uniqueConstraints = {
                @UniqueConstraint(name = "uk_show_seat", columnNames = { "show_id", "seat_id" })
}, indexes = {
                @Index(name = "idx_show_seat_show", columnList = "show_id"),
                @Index(name = "idx_show_seat_status", columnList = "status"),
                @Index(name = "idx_show_seat_lock_expires", columnList = "lock_expires_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowSeat extends BaseEntity {

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "show_id", nullable = false)
        private Show show;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "seat_id", nullable = false)
        private Seat seat;

        @Builder.Default
        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private SeatStatus status = SeatStatus.AVAILABLE;

        @Column
        private LocalDateTime lockExpiresAt;

        @Column(nullable = false, precision = 10, scale = 2)
        private BigDecimal price;

        @Version
        private Long version; // For optimistic locking
}
