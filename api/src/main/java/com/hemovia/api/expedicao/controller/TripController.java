package com.hemovia.api.expedicao.controller;

import com.hemovia.api.expedicao.dto.request.StartTripRequest;
import com.hemovia.api.expedicao.dto.response.TripResponse;
import com.hemovia.api.expedicao.service.usecase.CompleteTripStop;
import com.hemovia.api.expedicao.service.usecase.QueryTrips;
import com.hemovia.api.expedicao.service.usecase.StartTrip;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/trips")
public class TripController {
    private final StartTrip start;
    private final QueryTrips query;
    private final CompleteTripStop complete;

    public TripController(StartTrip start, QueryTrips query, CompleteTripStop complete) {
        this.start = start;
        this.query = query;
        this.complete = complete;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TripResponse start(@Valid @RequestBody StartTripRequest input) {
        return start.execute(input);
    }

    @GetMapping
    public List<TripResponse> list() {
        return query.list();
    }

    @GetMapping("/{id}")
    public TripResponse detail(@PathVariable UUID id) {
        return query.find(id);
    }

    @PostMapping("/{id}/stops/{position}/complete")
    public TripResponse complete(@PathVariable UUID id, @PathVariable int position) {
        return complete.execute(id, position);
    }

    @PostMapping("/{id}/return")
    public TripResponse finishReturn(@PathVariable UUID id) {
        return complete.finishReturn(id);
    }
}
