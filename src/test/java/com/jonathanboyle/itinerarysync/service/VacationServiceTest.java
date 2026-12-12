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
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class VacationServiceTest {

    @Mock
    private VacationRepository vacationRepository;
    @Mock
    private ExcursionRepository excursionRepository;

    @InjectMocks
    private VacationService vacationService;

    @Test void getVacationById_throwsResourceNotFound_whenMissing() {
        when(vacationRepository.findById(99L)).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> vacationService.getVacationById(99L));
        assertEquals("Vacation not found with id: 99", ex.getMessage());
    }

    @Test void createVacation_throwsInvalidItinerary_whenEndDateBeforeStartDate() {
        Vacation vacation = new Vacation();
        vacation.setTitle("Hocking Hills Cabin Trip");
        vacation.setHotel("Cedar Falls Lodge");
        vacation.setStartDate(LocalDate.of(2027, 6,10));
        vacation.setEndDate(LocalDate.of(2027, 6, 5));
        assertThrows(InvalidItineraryException.class, () -> vacationService.createVacation(vacation));
        verify(vacationRepository, never()).save(any());
    }

    @Test void updateVacation_throwsInvalidItinerary_whenExcursionFallsOutsideNewDates() {
        Vacation existingVacation = new Vacation();
        existingVacation.setId(1L);
        existingVacation.setTitle("Test");
        existingVacation.setHotel("Hotel1");
        existingVacation.setStartDate(LocalDate.of(2027, 5, 10));
        existingVacation.setEndDate(LocalDate.of(2027, 5, 15));
        Excursion excursion = new Excursion();
        excursion.setTitle("Excursion1");
        excursion.setDate(LocalDate.of(2027, 5, 12));
        existingVacation.setExcursions(List.of(excursion));

        when(vacationRepository.findById(1L)).thenReturn(Optional.of(existingVacation));
        Vacation updatedVacation = new Vacation();
        updatedVacation.setTitle("Test");
        updatedVacation.setHotel("Hotel1");
        updatedVacation.setStartDate(LocalDate.of(2027, 5,14));
        updatedVacation.setEndDate(LocalDate.of(2027, 5, 15));
        assertThrows(InvalidItineraryException.class, () -> vacationService.updateVacation(1L, updatedVacation));
        verify(vacationRepository, never()).save(any());
    }

    @Test void deleteVacation_throwsInvalidItinerary_whenExcursionsExist() {
        when(vacationRepository.findById(1L)).thenReturn(Optional.of(new Vacation()));
        when(excursionRepository.existsByVacationId(1L)).thenReturn(true);
        assertThrows(InvalidItineraryException.class, () -> vacationService.deleteVacation(1L));
        verify(vacationRepository, never()).deleteById(any());
    }
}
