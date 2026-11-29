package com.aio.plate.pattern;

import com.aio.plate.model.Notification;
import com.aio.plate.model.TransferRequest;
import com.aio.plate.repository.NotificationRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// Observer pattern: tells the seller and the buyer about every status change.
@Component
public class PartyNotifier implements TransferListener {

    private static final Logger LOG = LoggerFactory.getLogger(PartyNotifier.class);

    private final NotificationRepository notifications;

    public PartyNotifier(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Override
    public void statusChanged(TransferRequest request) {
        String message =
                "Transfer of "
                        + request.getVehicle().getRegistrationNumber()
                        + " is now "
                        + request.getStatus();
        notifications.saveAll(
                List.of(
                        new Notification(request.getSeller(), message),
                        new Notification(request.getBuyer(), message)));
        LOG.info("Notified seller and buyer: {}", message);
    }
}
