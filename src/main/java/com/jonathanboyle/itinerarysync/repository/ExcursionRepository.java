package com.jonathanboyle.itinerarysync.repository;

import com.jonathanboyle.itinerarysync.entity.Excursion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExcursionRepository extends JpaRepository<Excursion, Long> {
    List<Excursion> findByVacationId(Long vacationId);

    boolean existsByVacationId(Long vacationId);
}
