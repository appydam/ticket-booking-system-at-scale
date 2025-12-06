package com.example.ticketbooking.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seats", uniqueConstraints = {
                @UniqueConstraint(name = "uk_seat_screen_row_number", columnNames = { "screen_id", "row_label",
                                "seat_number" })
}, indexes = {
                @Index(name = "idx_seat_screen", columnList = "screen_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat extends BaseEntity {

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "screen_id", nullable = false)
        private Screen screen;

        @Column(nullable = false, length = 5)
        private String rowLabel; // A, B, C, etc.

        @Column(nullable = false)
        private Integer seatNumber;

        @Builder.Default
        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private SeatType seatType = SeatType.REGULAR;
}
