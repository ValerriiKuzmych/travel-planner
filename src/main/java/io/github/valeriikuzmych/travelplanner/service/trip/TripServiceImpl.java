package io.github.valeriikuzmych.travelplanner.service.trip;

import io.github.valeriikuzmych.travelplanner.dto.trip.TripResponse;
import io.github.valeriikuzmych.travelplanner.dto.trip.TripDetailsResponse;
import io.github.valeriikuzmych.travelplanner.dto.trip.TripForm;
import io.github.valeriikuzmych.travelplanner.entity.Trip;
import io.github.valeriikuzmych.travelplanner.entity.User;
import io.github.valeriikuzmych.travelplanner.exception.ResourceNotFoundException;
import io.github.valeriikuzmych.travelplanner.mapper.TripMapper;
import io.github.valeriikuzmych.travelplanner.repository.TripRepository;
import io.github.valeriikuzmych.travelplanner.repository.UserRepository;
import io.github.valeriikuzmych.travelplanner.service.validator.OwnershipValidator;
import io.github.valeriikuzmych.travelplanner.service.validator.TripFormValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final OwnershipValidator ownershipValidator;
    private final UserRepository userRepository;
    private final TripMapper tripMapper;
    private final TripFormValidator tripFormValidator;

    public TripServiceImpl(TripRepository tripRepository,
                           OwnershipValidator validator,
                           UserRepository userRepository,
                           TripMapper tripMapper,
                           TripFormValidator tripFormValidator) {

        this.tripRepository = tripRepository;
        this.ownershipValidator = validator;
        this.userRepository = userRepository;
        this.tripMapper = tripMapper;
        this.tripFormValidator = tripFormValidator;
    }

    @Override
    public List<TripResponse> getTripsForUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return tripRepository.findByUserId(user.getId())
                .stream()
                .map(tripMapper::fromEntityToResponse)
                .toList();

    }

    @Override
    public Trip createTrip(TripForm form, String email) {

        tripFormValidator.validateTripForm(form);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Trip trip = new Trip();

        trip.setCity(form.getCity());
        trip.setStartDate(form.getStartDate());
        trip.setEndDate(form.getEndDate());
        trip.setUser(user);

        return tripRepository.save(trip);
    }


    @Override
    public Trip getTrip(Long id, String email) {

        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        ownershipValidator.assertUserOwnTrip(trip, email);

        return trip;

    }


    @Override
    public Trip updateTrip(Long id, TripForm form, String email) {

        tripFormValidator.validateTripForm(form);

        Trip trip = getTrip(id, email);

        trip.setCity(form.getCity());
        trip.setStartDate(form.getStartDate());
        trip.setEndDate(form.getEndDate());

        return tripRepository.save(trip);

    }

    @Override
    public TripDetailsResponse getTripDetails(Long id, String email) {

        Trip trip = getTrip(id, email);

        TripDetailsResponse response = tripMapper.fromEntityToTripDetails(trip);

        return response;
    }


    @Override
    public void deleteTrip(Long id, String email) {

        Trip trip = getTrip(id, email);

        tripRepository.delete(trip);
    }


}