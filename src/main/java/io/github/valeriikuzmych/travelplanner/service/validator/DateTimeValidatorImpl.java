package io.github.valeriikuzmych.travelplanner.service.validator;

import io.github.valeriikuzmych.travelplanner.entity.Trip;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DateTimeValidatorImpl implements DateTimeValidator {


    @Override
    public void validateDates(LocalDate date, LocalTime start, LocalTime end, Trip trip) {

        if (date == null || start == null || end == null) {
            throw new IllegalArgumentException("Date and time must not be empty");
        }

        if (date.isBefore(trip.getStartDate()) || date.isAfter(trip.getEndDate())) {
            throw new IllegalArgumentException("Activity date must be within trip dates");
        }

        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start time cannot be after end time");
        }
    }
}
