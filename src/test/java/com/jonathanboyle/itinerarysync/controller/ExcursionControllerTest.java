package com.jonathanboyle.itinerarysync.controller;

import com.jonathanboyle.itinerarysync.entity.Excursion;
import com.jonathanboyle.itinerarysync.entity.Vacation;
import com.jonathanboyle.itinerarysync.exception.InvalidItineraryException;
import com.jonathanboyle.itinerarysync.service.ExcursionService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExcursionController.class)
public class ExcursionControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private ExcursionService excursionService;

    @Test void getExcursionsByVacationId_returns200AndList() throws Exception {
        Excursion sampleExcursion = new Excursion();
        sampleExcursion.setId(1L);
        sampleExcursion.setTitle("Excursion1");
        sampleExcursion.setDate(LocalDate.of(2027, 6, 10));

        when(excursionService.getExcursionsByVacationId(1L)).thenReturn(List.of(sampleExcursion));
        mockMvc.perform(get("/api/vacations/1/excursions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test void createExcursion_returns201() throws Exception {
        Excursion sampleExcursion = new Excursion();
        sampleExcursion.setId(1L);
        sampleExcursion.setTitle("Excursion1");
        sampleExcursion.setDate(LocalDate.of(2027, 6, 10));

        when(excursionService.createExcursion(eq(1L), any(Excursion.class))).thenReturn(sampleExcursion);
        mockMvc.perform(post("/api/vacations/1/excursions").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(sampleExcursion)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Excursion1"));
    }

    @Test void createExcursion_returns400_whenInvalidDate() throws Exception {

        Excursion sampleExcursion = new Excursion();
        sampleExcursion.setId(1L);
        sampleExcursion.setTitle("Excursion1");
        sampleExcursion.setDate(LocalDate.of(2027, 6, 10));

        when(excursionService.createExcursion(eq(1L), any(Excursion.class))).thenThrow(new InvalidItineraryException("Excursion date must be within the vacation start and end dates"));
        mockMvc.perform(post("/api/vacations/1/excursions").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(sampleExcursion)))
                .andExpect(status().isBadRequest());
    }

    @Test void updateExcursion_returns200() throws Exception {

        Excursion sampleExcursion = new Excursion();
        sampleExcursion.setId(1L);
        sampleExcursion.setTitle("Excursion1");
        sampleExcursion.setDate(LocalDate.of(2027, 6, 10));

        when(excursionService.updateExcursion(eq(1L), any(Excursion.class))).thenReturn(sampleExcursion);
        mockMvc.perform(put("/api/excursions/1").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(sampleExcursion)))
                .andExpect(status().isOk());
    }

    @Test void deleteExcursion_returns204() throws Exception {
        mockMvc.perform(delete("/api/excursions/1"))
                .andExpect(status().isNoContent());
        verify(excursionService).deleteExcursion(1L);
    }
}
