package com.hemovia.api.expedicao.controller;

import com.hemovia.api.expedicao.dto.request.TripPlanRequest;
import com.hemovia.api.expedicao.dto.internal.TripPlan;
import com.hemovia.api.expedicao.service.usecase.ListDispatchCandidates;
import com.hemovia.api.expedicao.service.usecase.PreviewTrip;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/trips/planning")
public class TripPlanningController {
    private final ListDispatchCandidates candidates;
    private final PreviewTrip preview;

    public TripPlanningController(ListDispatchCandidates candidates, PreviewTrip preview) {
        this.candidates = candidates;
        this.preview = preview;
    }

    @GetMapping("/candidates")
    public List<TripPlan.Candidate> candidates() {
        return candidates.execute();
    }

    @GetMapping("/drivers")
    public List<TripPlan.Driver> drivers(@RequestParam UUID vehicleId) {
        return candidates.drivers(vehicleId);
    }

    @PostMapping("/preview")
    public TripPlan preview(@Valid @RequestBody TripPlanRequest input) {
        return preview.execute(input);
    }
}
