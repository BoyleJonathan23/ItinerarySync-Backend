package com.jonathanboyle.itinerarysync.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vacations")
@Getter
@Setter
@NoArgsConstructor
public class Vacation extends ItineraryItem {

    private String hotel;
    private LocalDate startDate;
    private LocalDate endDate;

    @Override
    public String getSummaryDetails() {
        return "Vacation: " + getTitle() + " at " + hotel + " (" + startDate + " to " + endDate + ")";
    }

    @OneToMany(mappedBy = "vacation")
    private List<Excursion> excursions = new ArrayList<>();
}
