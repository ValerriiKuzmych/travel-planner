package io.github.valeriikuzmych.travelplanner.controller.ui;

import io.github.valeriikuzmych.travelplanner.entity.Trip;
import io.github.valeriikuzmych.travelplanner.exception.ResourceNotFoundException;
import io.github.valeriikuzmych.travelplanner.service.activity.ActivityService;
import io.github.valeriikuzmych.travelplanner.service.trip.TripService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UiActivityControllerTest {


    @Autowired
    MockMvc mockMvc;


    @MockitoBean
    private TripService tripService;

    @MockitoBean
    private ActivityService activityService;

    @Test
    void redirectIfNotAuthenticated() throws Exception {
        mockMvc.perform(get("/trips/1/activities"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void pageLoads_success() throws Exception {

        Trip trip = new Trip();
        trip.setId(1L);
        trip.setCity("Rome");

        when(tripService.getTrip(1L, "user@mail.com"))
                .thenReturn(trip);

        mockMvc.perform(get("/trips/1/activities"))
                .andExpect(status().isOk())
                .andExpect(view().name("activities_list"))
                .andExpect(model().attributeExists("trip"))
                .andExpect(model().attributeExists("activities"));
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void forbiddenIfNotOwner() throws Exception {

        when(tripService.getTrip(1L, "user@mail.com"))
                .thenThrow(new AccessDeniedException("Forbidden"));

        mockMvc.perform(get("/trips/1/activities"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void notFoundIfTripDoesNotExist() throws Exception {

        when(tripService.getTrip(1L, "user@mail.com"))
                .thenThrow(new ResourceNotFoundException("Trip not found"));

        mockMvc.perform(get("/trips/1/activities"))
                .andExpect(status().isNotFound());

    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void editActivity_blankName_returnsFormWithError() throws Exception {

        mockMvc.perform(post("/trips/1/activities/5/edit").with(csrf())
                        .param("tripId", "1")
                        .param("name", " ")
                        .param("date", "2026-10-11")
                        .param("startTime", "10:00")
                        .param("endTime", "11:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit_activity"))
                .andExpect(model().attributeHasFieldErrors("form", "name"));

        verify(activityService, never()).updateActivity(anyLong(), any(), anyString());
    }
}
