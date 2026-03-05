package io.github.valeriikuzmych.travelplanner.service.validator;

import io.github.valeriikuzmych.travelplanner.dto.trip.TripForm;
import org.springframework.stereotype.Component;

@Component
public class TripFormValidatorImpl implements TripFormValidator {

    @Override
    public void validateTripForm(TripForm form) {

        if (form == null) throw new IllegalArgumentException("Trip form must not be null");

        if (form.getCity() == null || form.getCity().isBlank())

            throw new IllegalArgumentException("City must not be empty");

        if (form.getStartDate() == null || form.getEndDate() == null)

            throw new IllegalArgumentException("Start date and end date must not be null");

        if (form.getStartDate().isAfter(form.getEndDate()))

            throw new IllegalArgumentException("Start date cannot be after end date");
    }
}
