package com.jonathanboyle.itinerarysync.repository;

import com.jonathanboyle.itinerarysync.entity.Vacation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VacationRepository extends JpaRepository<Vacation, Long> {
    List<Vacation> findByTitleContainingIgnoreCaseOrHotelContainingIgnoreCase(String titleQuery, String hotelQuery);
}
