package io.github.valeriikuzmych.travelplanner.mapper;

import io.github.valeriikuzmych.travelplanner.dto.activity.ActivityDTO;
import io.github.valeriikuzmych.travelplanner.dto.activity.ActivityForm;
import io.github.valeriikuzmych.travelplanner.entity.Activity;
import io.github.valeriikuzmych.travelplanner.entity.Trip;
import org.springframework.stereotype.Component;

@Component
public class ActivityMapper {

    public ActivityForm fromEntityToForm(Activity a) {

        ActivityForm f = new ActivityForm();
        f.setId(a.getId());
        f.setTripId(a.getTrip().getId());
        f.setName(a.getName());
        f.setNote(a.getNote());
        f.setDate(a.getDate());
        f.setStartTime(a.getStartTime());
        f.setEndTime(a.getEndTime());

        return f;

    }

    public Activity fromFormToEntity(ActivityForm form, Trip trip) {

        Activity activity = new Activity();

        activity.setTrip(trip);
        activity.setName(form.getName());
        activity.setNote(form.getNote());
        activity.setDate(form.getDate());
        activity.setStartTime(form.getStartTime());
        activity.setEndTime(form.getEndTime());

        return activity;
    }

    public ActivityDTO fromActivityToActivityDTO(Activity activity) {

        ActivityDTO dto = new ActivityDTO();
        dto.setId(activity.getId());
        dto.setName(activity.getName());
        dto.setNote(activity.getNote());
        dto.setDate(activity.getDate());
        dto.setStartTime(activity.getStartTime());
        dto.setEndTime(activity.getEndTime());

        return dto;
    }
}
