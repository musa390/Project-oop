package com.luxeperfume.domain.notification;
public record NotificationMessage(NotificationEvent event, String recipient, String subject, String body) {}
