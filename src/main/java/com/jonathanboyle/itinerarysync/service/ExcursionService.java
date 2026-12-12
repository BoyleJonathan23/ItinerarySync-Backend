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
@Transactional
public class ExcursionService {

    private final ExcursionRepository excursionRepository;
    private final VacationRepository vacationRepository;

    public ExcursionService(ExcursionRepository excursionRepository, VacationRepository vacationRepository) {
        this.excursionRepository = excursionRepository;
        this.vacationRepository = vacationRepository;
    }

    private void validateExursionDate(Excursion excursion, Vacation vacation) {
        if (excursion.getDate() == null) {
            throw new InvalidItineraryException("Excursion date is required");
        }
        if (excursion.getDate().isBefore(vacation.getStartDate()) || excursion.getDate().isAfter(vacation.getEndDate())) {
            throw new InvalidItineraryException("Excursion date must be within the vacation start and end dates");
        }
    }

    public List<Excursion> getExcursionsByVacationId(Long vacationId) {
        if (!vacationRepository.existsById(vacationId)) {
            throw new ResourceNotFoundException("Vacation not found with id: " + vacationId);
        }
        return excursionRepository.findByVacationId(vacationId);
    }

    public Excursion getExcursionById(Long id) {
        return excursionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Excursion not found with id: " + id));
    }

    public Excursion createExcursion(Long vacationId, Excursion excursion) {
        Vacation vacation = vacationRepository.findById(vacationId).orElseThrow(() -> new ResourceNotFoundException("Vacation not found with id: " + vacationId));
        validateExursionDate(excursion, vacation);
        excursion.setId(null);
        excursion.setVacation(vacation);
        return excursionRepository.save(excursion);
    }

    public Excursion updateExcursion(Long id, Excursion updatedExcursion) {
        Excursion existing = getExcursionById(id);
        Vacation parentVacation = existing.getVacation();
        validateExursionDate(updatedExcursion, parentVacation);
        existing.setTitle(updatedExcursion.getTitle());
        existing.setDate(updatedExcursion.getDate());
        return excursionRepository.save(existing);
    }

    public void deleteExcursion(Long id) {
        getExcursionById(id);
        excursionRepository.deleteById(id);
    }
}
