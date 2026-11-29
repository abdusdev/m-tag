package com.aio.plate.controller;

import com.aio.plate.model.User;
import com.aio.plate.service.TransferReview;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
public class TransferReviewController {

    private final TransferReview review;

    public TransferReviewController(TransferReview review) {
        this.review = review;
    }

    @PostMapping("/{id}/approve")
    public TransferResponse approve(@PathVariable Long id, User user) {
        return TransferResponse.from(review.approve(id, user));
    }

    @PostMapping("/{id}/reject")
    public TransferResponse reject(@PathVariable Long id, User user) {
        return TransferResponse.from(review.reject(id, user));
    }
}
