package com.luxeperfume.domain.notification;
/** [POL] Uses the transport when present; otherwise falls back so the order workflow never depends on email. */
public class EmailNotification implements NotificationService {
    private final EmailTransport transport; private final NotificationService fallback;
    public EmailNotification(EmailTransport transport, NotificationService fallback) { this.transport = transport; this.fallback = fallback; }
    @Override public void send(NotificationMessage m) {
        if (transport == null) { fallback.send(m); return; }
        try { transport.deliver(m); } catch (RuntimeException e) { fallback.send(m); }
    }
}
