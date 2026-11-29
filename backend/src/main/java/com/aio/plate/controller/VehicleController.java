package com.aio.plate.controller;

import com.aio.plate.model.Owner;
import com.aio.plate.service.VehicleDetails;
import com.aio.plate.service.VehicleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicles;

    public VehicleController(VehicleService vehicles) {
        this.vehicles = vehicles;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse register(Owner owner, @Valid @RequestBody VehicleDetails details) {
        return VehicleResponse.from(vehicles.register(owner, details));
    }

    @GetMapping("/mine")
    public List<VehicleResponse> mine(Owner owner) {
        return VehicleResponse.from(vehicles.ownedBy(owner));
    }
}
