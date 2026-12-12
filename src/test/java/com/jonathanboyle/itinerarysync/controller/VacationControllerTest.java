package com.jonathanboyle.itinerarysync.controller;

import com.jonathanboyle.itinerarysync.entity.Vacation;
import com.jonathanboyle.itinerarysync.exception.InvalidItineraryException;
import com.jonathanboyle.itinerarysync.exception.ResourceNotFoundException;
import com.jonathanboyle.itinerarysync.service.VacationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VacationController.class)
public class VacationControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private VacationService vacationService;

    @Test void getAllVacations_returns200AndList() throws Exception {
        Vacation sampleVacation = new Vacation();
        sampleVacation.setId(1L);
        sampleVacation.setTitle("Hocking Hills Cabin Trip");
        sampleVacation.setHotel("Cedar Falls Lodge");
        sampleVacation.setStartDate(LocalDate.of(2027, 6, 1));
        sampleVacation.setEndDate(LocalDate.of(2027, 6, 15));

        when(vacationService.getAllVacations(null)).thenReturn(List.of(sampleVacation));
        mockMvc.perform(get("/api/vacations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Hocking Hills Cabin Trip"));
    }

    @Test void getVacationById_returns404() throws Exception {
        when(vacationService.getVacationById(99L)).thenThrow(new ResourceNotFoundException("Vacation not found with id: 99"));
        mockMvc.perform(get("/api/vacations/99"))
                .andExpect(status().isNotFound());
    }

    @Test void createVacation_returns201() throws Exception {
        Vacation sampleVacation = new Vacation();
        sampleVacation.setId(1L);
        sampleVacation.setTitle("Hocking Hills Cabin Trip");
        sampleVacation.setHotel("Cedar Falls Lodge");
        sampleVacation.setStartDate(LocalDate.of(2027, 6, 1));
        sampleVacation.setEndDate(LocalDate.of(2027, 6, 15));

        when(vacationService.createVacation(any(Vacation.class))).thenReturn(sampleVacation);
        mockMvc.perform(post("/api/vacations").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(sampleVacation)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test void updateVacation_returns200() throws Exception {

        Vacation sampleVacation = new Vacation();
        sampleVacation.setId(1L);
        sampleVacation.setTitle("Hocking Hills Cabin Trip");
        sampleVacation.setHotel("Cedar Falls Lodge");
        sampleVacation.setStartDate(LocalDate.of(2027, 6, 10));
        sampleVacation.setEndDate(LocalDate.of(2027, 6, 15));

        when(vacationService.updateVacation(eq(1L), any(Vacation.class))).thenReturn(sampleVacation);
        mockMvc.perform(put("/api/vacations/1").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(sampleVacation)))
                .andExpect(status().isOk());
    }

    @Test void deleteVacation_returns204() throws Exception {
        mockMvc.perform(delete("/api/vacations/1"))
                .andExpect(status().isNoContent());
        verify(vacationService).deleteVacation(1L);
    }
    @Test void deleteVacation_returns400_whenExcursionsExist() throws Exception {
        doThrow(new InvalidItineraryException("Cannot delete vacation with associated excursions")).when(vacationService).deleteVacation(1L);
        mockMvc.perform(delete("/api/vacations/1"))
                .andExpect(status().isBadRequest());
    }
}
