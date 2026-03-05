package io.github.valeriikuzmych.travelplanner.service.validator;

import io.github.valeriikuzmych.travelplanner.dto.trip.TripForm;

public interface TripFormValidator {

    void validateTripForm(TripForm form);
}
