package com.example.ticketbooking.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "screens", indexes = {
        @Index(name = "idx_screen_venue", columnList = "venue_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Screen extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String type; // e.g., IMAX, 4DX, Standard

    @Column(nullable = false)
    private Integer capacity;
}
