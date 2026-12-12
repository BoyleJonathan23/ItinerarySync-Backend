package com.jonathanboyle.itinerarysync.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "excursions")
@Getter
@Setter
@NoArgsConstructor
public class Excursion extends ItineraryItem {
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vacation_id", nullable = false)
    @JsonIgnore
    private Vacation vacation;

    @Override
    public String getSummaryDetails() {
        return "Excursion: " + getTitle() + " on " + date;
    }
}