package com.aio.plate.service;

import com.aio.plate.model.ExciseOfficer;
import com.aio.plate.model.TransferRequest;
import com.aio.plate.model.User;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.pattern.TransferPublisher;
import com.aio.plate.repository.TransferRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The business rules of a decision. Role checks are done by the proxy in front of it. */
@Service
public class TransferReviewService implements TransferReview {

    private final TransferRequestRepository requests;

    private final TransferPublisher publisher;

    private final WalletService wallets;

    public TransferReviewService(
            TransferRequestRepository requests,
            TransferPublisher publisher,
            WalletService wallets) {
        this.requests = requests;
        this.publisher = publisher;
        this.wallets = wallets;
    }

    /**
     * Commits the sale in one transaction. Any failure rolls back the owner link, the wallet link
     * and the request status together (the rollback of the diagrams).
     */
    @Override
    @Transactional
    public TransferRequest approve(Long requestId, User actor) {
        TransferRequest request = find(requestId);
        if (!request.getVehicle().getOwner().getId().equals(request.getSeller().getId())) {
            throw ApiException.conflict("The seller no longer owns this vehicle");
        }
        request.commit(officer(actor), wallets.walletOf(request.getBuyer()));
        return saved(request, actor);
    }

    @Override
    @Transactional
    public TransferRequest reject(Long requestId, User actor) {
        TransferRequest request = find(requestId);
        request.reject();
        return saved(request, actor);
    }

    private TransferRequest saved(TransferRequest request, User actor) {
        TransferRequest stored = requests.save(request);
        AuditLogger.getInstance()
                .record(actor.getCnic(), "transfer " + stored.getId() + " " + stored.getStatus());
        publisher.publish(stored);
        return stored;
    }

    private TransferRequest find(Long requestId) {
        return requests.findById(requestId)
                .orElseThrow(() -> ApiException.notFound("Transfer not found"));
    }

    private ExciseOfficer officer(User actor) {
        if (actor instanceof ExciseOfficer officer) {
            return officer;
        }
        throw ApiException.forbidden("Only an excise officer can do this");
    }
}
