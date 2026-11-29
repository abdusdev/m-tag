package com.aio.plate.pattern;

import com.aio.plate.model.TransferRequest;
import com.aio.plate.model.User;
import com.aio.plate.service.TransferReview;
import com.aio.plate.service.TransferReviewService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

// Proxy pattern: same interface as the real service, checks the role before passing the call on.
@Component
@Primary
public class OfficerOnlyTransferReview implements TransferReview {

    private final TransferReview target;

    public OfficerOnlyTransferReview(TransferReviewService target) {
        this.target = target;
    }

    @Override
    public TransferRequest approve(Long requestId, User actor) {
        OfficerOnly.check(actor);
        return target.approve(requestId, actor);
    }

    @Override
    public TransferRequest reject(Long requestId, User actor) {
        OfficerOnly.check(actor);
        return target.reject(requestId, actor);
    }
}
