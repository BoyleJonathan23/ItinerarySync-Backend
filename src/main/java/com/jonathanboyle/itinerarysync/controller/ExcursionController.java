package com.jonathanboyle.itinerarysync.controller;

import com.jonathanboyle.itinerarysync.entity.Excursion;
import com.jonathanboyle.itinerarysync.service.ExcursionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ExcursionController {

    private final ExcursionService excursionService;

    public ExcursionController(ExcursionService excursionService) {
        this.excursionService = excursionService;
    }

    @GetMapping("/vacations/{vacationId}/excursions")
    public List<Excursion> getExcursionsByVacationId(@PathVariable Long vacationId) {
        return excursionService.getExcursionsByVacationId(vacationId);
    }

    @PostMapping("/vacations/{vacationId}/excursions")
    public ResponseEntity<Excursion> createExcursion(@PathVariable Long vacationId, @RequestBody Excursion excursion) {
        Excursion created = excursionService.createExcursion(vacationId, excursion);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/excursions/{id}")
    public Excursion getExcursionById(@PathVariable Long id) {
        return excursionService.getExcursionById(id);
    }

    @PutMapping("/excursions/{id}")
    public Excursion updateExcursion(@PathVariable Long id, @RequestBody Excursion updatedExcursion) {
        return excursionService.updateExcursion(id, updatedExcursion);
    }

    @DeleteMapping("/excursions/{id}")
    public ResponseEntity<Void> deleteExcursion(@PathVariable Long id) {
        excursionService.deleteExcursion(id);
        return ResponseEntity.noContent().build();
    }
}
