package io.github.valeriikuzmych.travelplanner.service.planner;

import io.github.valeriikuzmych.travelplanner.dto.TripPlanDTO;
import io.github.valeriikuzmych.travelplanner.entity.Trip;
import io.github.valeriikuzmych.travelplanner.exception.WeatherUnavailableException;
import io.github.valeriikuzmych.travelplanner.repository.TripRepository;
import io.github.valeriikuzmych.travelplanner.service.validator.OwnershipValidator;
import io.github.valeriikuzmych.travelplanner.service.weather.WeatherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TripPlannerServiceImplTest {

    @Mock
    TripRepository tripRepository;

    @Mock
    WeatherService weatherService;

    @Mock
    OwnershipValidator validator;

    @InjectMocks
    TripPlannerServiceImpl plannerService;

    @Test
    void getPlanForTrip_weatherUnavailable_returnsPlanWithoutWeather() {

        Trip trip = new Trip();
        trip.setId(1L);
        trip.setCity("Rome");
        trip.setStartDate(LocalDate.of(2027, 5, 1));
        trip.setEndDate(LocalDate.of(2027, 5, 3));

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(weatherService.getWeather("Rome"))
                .thenThrow(new WeatherUnavailableException("Weather API key is not configured"));

        TripPlanDTO plan = plannerService.getPlanForTrip(1L, "user@mail.com");

        assertEquals(3, plan.getTripDates().size());
        assertTrue(plan.getWeather().isEmpty());
        assertTrue(plan.isWeatherUnavailable());
    }
}
