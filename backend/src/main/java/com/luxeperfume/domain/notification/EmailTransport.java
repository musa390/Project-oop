package com.luxeperfume.domain.notification;
/** Seam for a real provider (Resend). Not implemented: no API key supplied. */
public interface EmailTransport { void deliver(NotificationMessage message); }
