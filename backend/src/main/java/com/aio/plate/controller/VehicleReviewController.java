package com.aio.plate.controller;

import com.aio.plate.model.User;
import com.aio.plate.service.VehicleReview;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles")
public class VehicleReviewController {

    private final VehicleReview review;

    public VehicleReviewController(VehicleReview review) {
        this.review = review;
    }

    @GetMapping("/pending")
    public List<VehicleResponse> pending(User user) {
        return VehicleResponse.from(review.pending(user));
    }

    @PostMapping("/{id}/approve")
    public VehicleResponse approve(@PathVariable Long id, User user) {
        return VehicleResponse.from(review.approve(id, user));
    }

    @PostMapping("/{id}/reject")
    public VehicleResponse reject(@PathVariable Long id, User user) {
        return VehicleResponse.from(review.reject(id, user));
    }
}
