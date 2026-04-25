package com.ticketing.notificationservice.sms;

import com.ticketing.common.messaging.NotificationCommand;
import com.ticketing.notificationservice.service.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SmsNotificationChannel implements NotificationChannel {

    @Override
    public void dispatch(NotificationCommand command) {
        log.info("SMS sent for booking {} with subject {}", command.bookingId(), command.subject());
    }
}
