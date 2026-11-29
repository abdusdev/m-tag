package com.aio.plate.service;

import com.aio.plate.model.TransferRequest;
import com.aio.plate.model.User;

/** The officer actions on transfers. */
public interface TransferReview {

    TransferRequest approve(Long requestId, User actor);

    TransferRequest reject(Long requestId, User actor);
}
