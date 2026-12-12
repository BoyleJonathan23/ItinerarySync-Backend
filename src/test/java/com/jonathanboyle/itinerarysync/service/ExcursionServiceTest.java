package com.jonathanboyle.itinerarysync.service;

import com.jonathanboyle.itinerarysync.entity.Excursion;
import com.jonathanboyle.itinerarysync.entity.Vacation;
import com.jonathanboyle.itinerarysync.exception.InvalidItineraryException;
import com.jonathanboyle.itinerarysync.exception.ResourceNotFoundException;
import com.jonathanboyle.itinerarysync.repository.ExcursionRepository;
import com.jonathanboyle.itinerarysync.repository.VacationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ExcursionServiceTest {

    @Mock
    VacationRepository vacationRepository;
    @Mock
    ExcursionRepository excursionRepository;
    @InjectMocks
    ExcursionService excursionService;

    @Test void createExcursion_throwsResourceNotFound_whenVacationDoesNotExist() {
        when(vacationRepository.findById(99L)).thenReturn(Optional.empty());
        Excursion excursion = new Excursion();
        assertThrows(ResourceNotFoundException.class, () -> excursionService.createExcursion(99L, excursion));
        verify(excursionRepository, never()).save(any());
    }

    @Test void createExcursion_throwsInvalidItinerary_whenDateOutsideVacationRange() {
        Vacation vacation = new Vacation();
        vacation.setId(1L);
        vacation.setStartDate(LocalDate.of(2027, 5, 10));
        vacation.setEndDate(LocalDate.of(2027, 5, 15));
        when(vacationRepository.findById(1L)).thenReturn(Optional.of(vacation));
        Excursion excursion = new Excursion();
        excursion.setTitle("Too Early Hike");
        excursion.setDate(LocalDate.of(2027, 5, 9));
        assertThrows(InvalidItineraryException.class, () -> excursionService.createExcursion(1L, excursion));
        verify(excursionRepository, never()).save(any());
    }

    @Test void createExcursion_setsVacationAndSaves_whenValid() {
        Vacation vacation = new Vacation();
        vacation.setId(1L);
        vacation.setStartDate(LocalDate.of(2027, 5, 10));
        vacation.setEndDate(LocalDate.of(2027, 5, 15));
        when(vacationRepository.findById(1L)).thenReturn(Optional.of(vacation));
        Excursion excursion = new Excursion();
        excursion.setTitle("Old Man's Cave Hike");
        excursion.setDate(LocalDate.of(2027, 5, 12));
        when(excursionRepository.save(excursion)).thenReturn(excursion);
        Excursion saved = excursionService.createExcursion(1L, excursion);
        assertEquals(vacation, saved.getVacation());
        verify(excursionRepository).save(excursion);
    }

    @Test void updateExcursion_throwsInvalidItinerary_whenUpdatedDateOutsideVacationRange() {
        Vacation vacation = new Vacation();
        vacation.setStartDate(LocalDate.of(2027, 5, 10));
        vacation.setEndDate(LocalDate.of(2027, 5, 15));
        Excursion existingExcursion = new Excursion();
        existingExcursion.setId(1L);
        existingExcursion.setTitle("Old Man's Cave Hike");
        existingExcursion.setDate(LocalDate.of(2027, 5, 12));
        existingExcursion.setVacation(vacation);
        when(excursionRepository.findById(1L)).thenReturn(Optional.of(existingExcursion));
        Excursion updatedExcursion = new Excursion();
        updatedExcursion.setTitle("Updated Hike");
        updatedExcursion.setDate(LocalDate.of(2027, 5, 16));
        assertThrows(InvalidItineraryException.class, () -> excursionService.updateExcursion(1L, updatedExcursion));
        verify(excursionRepository, never()).save(any());
    }
}
