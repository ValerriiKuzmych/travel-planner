package io.github.valeriikuzmych.travelplanner.controller.api;

import io.github.valeriikuzmych.travelplanner.dto.activity.ActivityForm;
import io.github.valeriikuzmych.travelplanner.entity.Activity;
import io.github.valeriikuzmych.travelplanner.mapper.ActivityMapper;
import io.github.valeriikuzmych.travelplanner.service.activity.ActivityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService activityService;

    private final ActivityMapper activityMapper;

    public ActivityController(ActivityService activityService, ActivityMapper activityMapper) {

        this.activityService = activityService;
        this.activityMapper = activityMapper;
    }


    @PostMapping
    public ResponseEntity<ActivityForm> create(@RequestBody ActivityForm form,
                                               Principal principal) {

        Activity created = activityService.createActivity(form, principal.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(activityMapper.fromEntityToForm(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityForm> getActivity(@PathVariable Long id,
                                                    Principal principal) {

        Activity activity = activityService.getActivityForUser(id, principal.getName());

        return ResponseEntity.ok(activityMapper.fromEntityToForm(activity));
    }


    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<ActivityForm>> getByTrip(@PathVariable Long tripId,
                                                        Principal principal) {

        List<Activity> activities =
                activityService.getActivitiesByTripForUser(tripId, principal.getName());

        List<ActivityForm> dtos = activities.stream()
                .map(activityMapper::fromEntityToForm)
                .toList();

        return ResponseEntity.ok(dtos);
    }


    @PutMapping("/{id}")
    public ResponseEntity<ActivityForm> updateActivity(@PathVariable Long id,
                                                       @RequestBody ActivityForm form,
                                                       Principal principal) {


        Activity updated = activityService.updateActivity(id, form, principal.getName());

        return ResponseEntity.ok(activityMapper.fromEntityToForm(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       Principal principal) {

        activityService.deleteActivity(id, principal.getName());

        return ResponseEntity.noContent().build();
    }


}


