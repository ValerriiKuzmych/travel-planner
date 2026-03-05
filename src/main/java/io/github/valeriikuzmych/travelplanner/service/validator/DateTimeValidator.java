package io.github.valeriikuzmych.travelplanner.service.validator;

import io.github.valeriikuzmych.travelplanner.entity.Trip;

import java.time.LocalDate;
import java.time.LocalTime;

public interface DateTimeValidator {

    void validateDates(LocalDate date, LocalTime start, LocalTime end, Trip trip);
}
