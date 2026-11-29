package com.aio.plate.service;

import com.aio.plate.model.User;
import com.aio.plate.model.Vehicle;
import java.util.List;

/** The officer actions on vehicles. */
public interface VehicleReview {

    List<Vehicle> pending(User actor);

    Vehicle approve(Long vehicleId, User actor);

    Vehicle reject(Long vehicleId, User actor);
}
