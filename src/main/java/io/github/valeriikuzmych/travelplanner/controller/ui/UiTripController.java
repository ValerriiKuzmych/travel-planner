package io.github.valeriikuzmych.travelplanner.controller.ui;


import io.github.valeriikuzmych.travelplanner.dto.trip.TripDetailsResponse;
import io.github.valeriikuzmych.travelplanner.dto.trip.TripForm;
import io.github.valeriikuzmych.travelplanner.dto.trip.TripResponse;
import io.github.valeriikuzmych.travelplanner.entity.Trip;
import io.github.valeriikuzmych.travelplanner.mapper.TripMapper;
import io.github.valeriikuzmych.travelplanner.service.trip.TripService;
import org.springframework.stereotype.Controller;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/trips")
public class UiTripController {

    private final TripService tripService;
    private final TripMapper tripMapper;

    public UiTripController(TripService tripService,
                            TripMapper tripMapper) {

        this.tripService = tripService;
        this.tripMapper = tripMapper;

    }

    @GetMapping
    public String tripsPage(Model model, Principal principal) {

        String email = principal.getName();

        List<TripResponse> trips = tripService.getTripsForUser(email);

        model.addAttribute("trips", trips);

        return "trips";
    }

    @GetMapping("/create")
    public String createTripForm(Model model) {

        model.addAttribute("trip", new TripForm());
        return "create_trip";
    }

    @PostMapping("/create")
    public String createTrip(@Valid @ModelAttribute("trip") TripForm form,
                             BindingResult bindingResult,
                             Model model,
                             Principal principal) {

        if (bindingResult.hasErrors()) {
            return "create_trip";
        }

        try {
            tripService.createTrip(form, principal.getName());
            return "redirect:/trips";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "create_trip";
        }
    }


    @GetMapping("/{id}/edit")
    public String editTripForm(@PathVariable Long id,
                               Model model, Principal principal) {

        String email = principal.getName();

        Trip trip = tripService.getTrip(id, email);

        TripForm form = tripMapper.fromEntityToTripForm(trip);

        model.addAttribute("form", form);

        return "edit_trip";
    }

    @PostMapping("/{id}/edit")
    public String updateTrip(@PathVariable Long id,
                             @Valid @ModelAttribute("form") TripForm form,
                             BindingResult bindingResult,
                             Model model,
                             Principal principal) {

        if (bindingResult.hasErrors()) {
            return "edit_trip";
        }

        try {

            tripService.updateTrip(id, form, principal.getName());

            return "redirect:/trips/" + id;

        } catch (IllegalArgumentException ex) {

            model.addAttribute("form", form);
            model.addAttribute("error", ex.getMessage());

            return "edit_trip";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteTrip(@PathVariable Long id, Principal principal) {

        String email = principal.getName();

        tripService.deleteTrip(id, email);

        return "redirect:/trips";
    }

    @GetMapping("/{id}")
    public String viewTrip(
            @PathVariable Long id, Model model, Principal principal) {

        String email = principal.getName();

        TripDetailsResponse dto = tripService.getTripDetails(id, email);

        model.addAttribute("trip", dto);

        return "trip_details";
    }


}


