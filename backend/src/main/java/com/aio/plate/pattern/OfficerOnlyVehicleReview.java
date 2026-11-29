package com.aio.plate.pattern;

import com.aio.plate.model.User;
import com.aio.plate.model.Vehicle;
import com.aio.plate.service.VehicleReview;
import com.aio.plate.service.VehicleReviewService;
import java.util.List;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

// Proxy pattern: same interface as the real service, checks the role before passing the call on.
@Component
@Primary
public class OfficerOnlyVehicleReview implements VehicleReview {

    private final VehicleReview target;

    public OfficerOnlyVehicleReview(VehicleReviewService target) {
        this.target = target;
    }

    @Override
    public List<Vehicle> pending(User actor) {
        OfficerOnly.check(actor);
        return target.pending(actor);
    }

    @Override
    public Vehicle approve(Long vehicleId, User actor) {
        OfficerOnly.check(actor);
        return target.approve(vehicleId, actor);
    }

    @Override
    public Vehicle reject(Long vehicleId, User actor) {
        OfficerOnly.check(actor);
        return target.reject(vehicleId, actor);
    }
}
