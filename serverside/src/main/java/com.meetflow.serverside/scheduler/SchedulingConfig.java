package com.meetflow.serverside.scheduler;

import com.meetflow.serverside.notification.service.NotificationDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "app.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class SchedulingConfig {
    private static final Logger log = LoggerFactory.getLogger(SchedulingConfig.class);
    private final NotificationDispatcher dispatcher;
    private final AutoCompleteService autoComplete;

    public SchedulingConfig(NotificationDispatcher dispatcher, AutoCompleteService autoComplete) {
        this.dispatcher = dispatcher;
        this.autoComplete = autoComplete;
    }

    // Sends due emails and reminders from the notifications table.
    @Scheduled(fixedDelayString = "${app.notifications.poll-interval-ms:30000}", initialDelay = 10000)
    public void sendDueNotifications() {
        try {
            dispatcher.dispatchDue();
        } catch (RuntimeException e) {
            log.error("Notification dispatch failed", e);
        }
    }

    // Marks meetings and interviews whose end time has passed as COMPLETED.
    @Scheduled(fixedDelay = 60000, initialDelay = 20000)
    public void completeFinishedEvents() {
        try {
            autoComplete.run();
        } catch (RuntimeException e) {
            log.error("Auto-complete failed", e);
        }
    }

}
