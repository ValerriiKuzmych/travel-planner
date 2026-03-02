package io.github.valeriikuzmych.travelplanner.service.activity;

import io.github.valeriikuzmych.travelplanner.dto.activity.ActivityForm;
import io.github.valeriikuzmych.travelplanner.entity.Activity;
import io.github.valeriikuzmych.travelplanner.entity.Trip;
import io.github.valeriikuzmych.travelplanner.exception.ResourceNotFoundException;
import io.github.valeriikuzmych.travelplanner.mapper.ActivityMapper;
import io.github.valeriikuzmych.travelplanner.repository.ActivityRepository;
import io.github.valeriikuzmych.travelplanner.repository.TripRepository;
import io.github.valeriikuzmych.travelplanner.service.validator.DateTimeValidator;
import io.github.valeriikuzmych.travelplanner.service.validator.OwnershipValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class ActivityServiceImpl implements ActivityService {


    private final ActivityRepository activityRepository;
    private final TripRepository tripRepository;
    private final OwnershipValidator ownershipValidator;
    private final ActivityMapper activityMapper;
    private final DateTimeValidator dateTimeValidator;

    public ActivityServiceImpl(ActivityRepository activityRepository,
                               TripRepository tripRepository,
                               OwnershipValidator ownershipValidator,
                               ActivityMapper activityMapper,
                               DateTimeValidator dateTimeValidator) {

        this.activityRepository = activityRepository;
        this.tripRepository = tripRepository;
        this.ownershipValidator = ownershipValidator;
        this.activityMapper = activityMapper;
        this.dateTimeValidator = dateTimeValidator;
    }


    @Override
    public Activity createActivity(ActivityForm form, String email) {


        Trip trip = tripRepository.findById(form.getTripId())
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        ownershipValidator.assertUserOwnTrip(trip, email);

        dateTimeValidator.validateDates(form.getDate(), form.getStartTime(), form.getEndTime(), trip);

        Activity activity = activityMapper.fromFormToEntity(form, trip);

        activityRepository.save(activity);

        return activity;

    }


    @Override
    public Activity getActivityForUser(Long id, String email) {

        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));

        ownershipValidator.assertUserOwnActivity(activity, email);

        return activity;
    }


    @Override
    public Activity updateActivity(Long id, ActivityForm form, String email) {

        Activity existing = getActivityForUser(id, email);

        dateTimeValidator.validateDates(form.getDate(), form.getStartTime(),
                form.getEndTime(), existing.getTrip());

        existing.setName(form.getName());
        existing.setNote(form.getNote());
        existing.setDate(form.getDate());
        existing.setStartTime(form.getStartTime());
        existing.setEndTime(form.getEndTime());

        activityRepository.save(existing);

        return existing;
    }


    @Override
    public List<Activity> getActivitiesByTripForUser(Long tripId, String email) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        ownershipValidator.assertUserOwnTrip(trip, email);

        return activityRepository.findByTripId(tripId);
    }


    @Override
    public void deleteActivity(Long id, String email) {

        Activity activity = getActivityForUser(id, email);

        activityRepository.delete(activity);
    }
}

