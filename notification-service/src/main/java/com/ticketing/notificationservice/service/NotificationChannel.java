package com.ticketing.notificationservice.service;

import com.ticketing.common.messaging.NotificationCommand;

public interface NotificationChannel {

    void dispatch(NotificationCommand command);
}
