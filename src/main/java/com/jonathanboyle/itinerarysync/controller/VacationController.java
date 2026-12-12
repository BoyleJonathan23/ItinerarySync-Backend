package com.jonathanboyle.itinerarysync.controller;

import com.jonathanboyle.itinerarysync.entity.Vacation;
import com.jonathanboyle.itinerarysync.service.VacationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vacations")
public class VacationController {

    private final VacationService vacationService;

    public VacationController(VacationService vacationService) {
        this.vacationService = vacationService;
    }

    @GetMapping
    public List<Vacation> getAllVacations(@RequestParam(required = false) String search) {
        return vacationService.getAllVacations(search);
    }

    @GetMapping("/{id}")
    public Vacation getVacationById(@PathVariable Long id) {
        return vacationService.getVacationById(id);
    }

    @PostMapping
    public ResponseEntity<Vacation> createVacation(@RequestBody Vacation vacation) {
        Vacation created = vacationService.createVacation(vacation);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Vacation updateVacation(@PathVariable Long id, @RequestBody Vacation updatedVacation) {
        return vacationService.updateVacation(id, updatedVacation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVacation(@PathVariable Long id) {
        vacationService.deleteVacation(id);
        return ResponseEntity.noContent().build();
    }
}
