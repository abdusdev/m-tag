package com.aio.plate.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.aio.plate.ApiTest;
import com.aio.plate.model.Notification;
import com.aio.plate.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class TransferNotificationTest extends ApiTest {

    @Autowired private NotificationRepository notifications;

    @Test
    void tellsSellerAndBuyerAboutEveryChange() throws Exception {
        notifications.deleteAll();
        long id = transferTo(approvedVehicleId(), BUYER);
        accept(id, BUYER);
        postAs(tokenFor(OFFICER), "/transfers/" + id + "/approve");

        assertThat(notifications.findAll())
                .hasSize(6)
                .extracting(Notification::getMessage)
                .anyMatch(message -> message.endsWith("PENDING"))
                .anyMatch(message -> message.endsWith("ACCEPTED"))
                .anyMatch(message -> message.endsWith("APPROVED"));
        assertThat(notifications.findAll())
                .extracting(notification -> notification.getRecipient().getCnic())
                .containsOnly(SELLER, BUYER);
    }
}
