package com.jonathanboyle.itinerarysync.service;

import com.jonathanboyle.itinerarysync.entity.Excursion;
import com.jonathanboyle.itinerarysync.entity.Vacation;
import com.jonathanboyle.itinerarysync.exception.InvalidItineraryException;
import com.jonathanboyle.itinerarysync.exception.ResourceNotFoundException;
import com.jonathanboyle.itinerarysync.repository.ExcursionRepository;
import com.jonathanboyle.itinerarysync.repository.VacationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VacationService {

    private final VacationRepository vacationRepository;
    private final ExcursionRepository excursionRepository;

    public VacationService(VacationRepository vacationRepository, ExcursionRepository excursionRepository) {
        this.vacationRepository = vacationRepository;
        this.excursionRepository = excursionRepository;
    }

    public List<Vacation> getAllVacations(String search) {
        if (search == null || search.isBlank()) {
            return vacationRepository.findAll();
        } else {
            String trimmed = search.trim();
             return vacationRepository.findByTitleContainingIgnoreCaseOrHotelContainingIgnoreCase(trimmed, trimmed);
        }
    }

    public Vacation getVacationById(Long id) {
        return vacationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vacation not found with id: " + id));
    }

    private void validateVacationDates(Vacation vacation) {
        if (vacation.getStartDate() == null || vacation.getEndDate() == null) {
            throw new InvalidItineraryException("Start date and end date are required");
        }
        if (vacation.getEndDate().isBefore(vacation.getStartDate())) {
            throw new InvalidItineraryException("End date cannot be before start date");
        }
    }

    public Vacation createVacation(Vacation vacation) {
        validateVacationDates(vacation);
        vacation.setId(null);
        return vacationRepository.save(vacation);
    }

    @Transactional
    public Vacation updateVacation(Long id, Vacation updatedVacation) {
        Vacation existing = getVacationById(id);
        validateVacationDates(updatedVacation);

        for (Excursion excursion : existing.getExcursions()) {
            if (excursion.getDate().isBefore(updatedVacation.getStartDate()) || excursion.getDate().isAfter(updatedVacation.getEndDate())) {
                throw new InvalidItineraryException("Excursion date must be during the dates of Vacation");
            }
        }

        existing = getVacationById(id);
        existing.setTitle(updatedVacation.getTitle());
        existing.setHotel(updatedVacation.getHotel());
        existing.setEndDate(updatedVacation.getEndDate());

        return vacationRepository.save(existing);
    }

    public void deleteVacation(Long id) {
        getVacationById(id);
        if (excursionRepository.existsByVacationId(id)) {
            throw new InvalidItineraryException("Cannot delete vacation with associated excursions");
        }
        vacationRepository.deleteById(id);
    }
}
