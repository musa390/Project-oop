package com.luxeperfume.domain.notification;
import java.util.*;
/** [POL] Development default. Keeps sent messages so tests can assert on them. */
public class LogNotification implements NotificationService {
    private final List<NotificationMessage> sent = Collections.synchronizedList(new ArrayList<>());
    @Override public void send(NotificationMessage m) {
        sent.add(m);
        System.getLogger("notification").log(System.Logger.Level.INFO, "[{0}] to={1} subject={2}", m.event(), m.recipient(), m.subject());
    }
    public List<NotificationMessage> sent() { return List.copyOf(sent); }
}
