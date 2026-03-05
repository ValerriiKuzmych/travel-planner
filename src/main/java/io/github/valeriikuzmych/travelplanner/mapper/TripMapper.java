package io.github.valeriikuzmych.travelplanner.mapper;

import io.github.valeriikuzmych.travelplanner.dto.activity.ActivityDTO;
import io.github.valeriikuzmych.travelplanner.dto.trip.TripDetailsResponse;
import io.github.valeriikuzmych.travelplanner.dto.trip.TripForm;
import io.github.valeriikuzmych.travelplanner.dto.trip.TripResponse;
import io.github.valeriikuzmych.travelplanner.entity.Activity;
import io.github.valeriikuzmych.travelplanner.entity.Trip;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class TripMapper {

    private final ActivityMapper activityMapper;

    public TripMapper(ActivityMapper activityMapper) {
        this.activityMapper = activityMapper;
    }

    public TripResponse fromEntityToResponse(Trip t) {

        TripResponse dto = new TripResponse();

        dto.setId(t.getId());
        dto.setCity(t.getCity());
        dto.setStartDate(t.getStartDate());
        dto.setEndDate(t.getEndDate());
        dto.setActivities(t.getActivities().stream()
                .map(activityMapper::fromActivityToActivityDTO).toList());

        return dto;

    }

    public TripForm fromEntityToTripForm(Trip t) {

        TripForm f = new TripForm();

        f.setId(t.getId());
        f.setCity(t.getCity());
        f.setStartDate(t.getStartDate());
        f.setEndDate(t.getEndDate());

        return f;
    }

    public TripDetailsResponse fromEntityToTripDetails(Trip trip) {

        TripDetailsResponse dto = new TripDetailsResponse();

        dto.setId(trip.getId());
        dto.setCity(trip.getCity());
        dto.setStartDate(trip.getStartDate());
        dto.setEndDate(trip.getEndDate());
        dto.setActivitiesByDate(groupActivitiesByDate(trip.getActivities()));

        return dto;
    }


    private Map<LocalDate, List<ActivityDTO>> groupActivitiesByDate(List<Activity> activities) {

        return activities.stream()
                .map(activityMapper::fromActivityToActivityDTO)
                .collect(Collectors.groupingBy(ActivityDTO::getDate));
    }
}
