package com.example.ticketbooking.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 50)
    private String type; // e.g., MOVIE, CONCERT, SPORTS

    @Column(length = 50)
    private String language;

    @Column(length = 100)
    private String genre;

    @Column(nullable = false)
    private Integer durationMins;
}
