package com.ticketing.notificationservice.email;

import com.ticketing.common.messaging.NotificationCommand;
import com.ticketing.notificationservice.service.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailNotificationChannel implements NotificationChannel {

    @Override
    public void dispatch(NotificationCommand command) {
        log.info("Email sent for booking {} with subject {}", command.bookingId(), command.subject());
    }
}
