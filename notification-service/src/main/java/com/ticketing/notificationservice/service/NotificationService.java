package com.ticketing.notificationservice.service;

import com.ticketing.common.messaging.NotificationCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final List<NotificationChannel> notificationChannels;
    private final Clock clock;

    public NotificationReceipt dispatch(NotificationCommand command) {
        notificationChannels.forEach(channel -> channel.dispatch(command));
        return new NotificationReceipt(command.bookingId(), Instant.now(clock), notificationChannels.size());
    }
}
