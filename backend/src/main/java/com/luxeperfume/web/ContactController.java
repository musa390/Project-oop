package com.luxeperfume.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/contact")
public class ContactController {
    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    private final JdbcTemplate jdbc;
    private final ObjectProvider<JavaMailSender> mailSenders;
    private final String sender;
    private final String recipient;

    public ContactController(JdbcTemplate jdbc, ObjectProvider<JavaMailSender> mailSenders,
                             @Value("${app.contact.from:}") String sender,
                             @Value("${app.contact.to:}") String recipient) {
        this.jdbc = jdbc;
        this.mailSenders = mailSenders;
        this.sender = sender;
        this.recipient = recipient;
    }

    @PostMapping
    public ResponseEntity<?> send(@Valid @RequestBody ContactRequest request) {
        JavaMailSender mailSender = mailSenders.getIfAvailable();
        if (mailSender == null || sender.isBlank() || recipient.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(M3Response.error("CONTACT_EMAIL_NOT_CONFIGURED",
                            "SMTP contact email is not configured. Set SMTP and contact email environment variables."));
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO contact_messages(name,email,subject,phone,message,status)
                    VALUES(?,?,?,?,?,'NEW')
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, request.name().trim());
            statement.setString(2, request.email().trim().toLowerCase());
            statement.setString(3, request.subject().trim());
            statement.setString(4, blankToNull(request.phone()));
            statement.setString(5, request.message().trim());
            return statement;
        }, keyHolder);
        long id = Objects.requireNonNull(keyHolder.getKey()).longValue();

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(sender);
        email.setTo(recipient);
        email.setReplyTo(request.email().trim());
        email.setSubject("LUXE PERFUME contact: " + request.subject().trim());
        email.setText("Name: " + request.name().trim()
                + "\nEmail: " + request.email().trim()
                + "\nPhone: " + (request.phone() == null || request.phone().isBlank() ? "Not provided" : request.phone().trim())
                + "\n\nMessage:\n" + request.message().trim());
        try {
            mailSender.send(email);
            jdbc.update("UPDATE contact_messages SET status='SENT' WHERE id=?", id);
            return ResponseEntity.ok(M3Response.ok("Message sent", new ContactReceipt(id)));
        } catch (MailException ex) {
            jdbc.update("UPDATE contact_messages SET status='EMAIL_FAILED' WHERE id=?", id);
            log.warn("Contact email delivery failed for message {}", id, ex);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(M3Response.error("CONTACT_EMAIL_DELIVERY_FAILED",
                            "Message was saved but email delivery failed. Please try again later."));
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record ContactRequest(@NotBlank @Size(min = 2, max = 80) String name,
                                 @NotBlank @Email @Size(max = 120) String email,
                                 @Size(max = 24) String phone,
                                 @NotBlank @Size(min = 3, max = 120) String subject,
                                 @NotBlank @Size(min = 10, max = 2000) String message) {}
    public record ContactReceipt(long id) {}
}
