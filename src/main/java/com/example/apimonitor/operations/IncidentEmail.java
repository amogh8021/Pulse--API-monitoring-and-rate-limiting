package com.example.apimonitor.operations;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class IncidentEmail {

    private static final Logger LOG = LoggerFactory.getLogger(IncidentEmail.class);
    private final JdbcClient jdbc;
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String sender;
    private final String recipient;

    public IncidentEmail(JdbcClient jdbc, @Value("${SMTP_HOST:}") String host,
            @Value("${SMTP_PORT:587}") int port, @Value("${SMTP_USERNAME:}") String username,
            @Value("${SMTP_PASSWORD:}") String password, @Value("${SMTP_FROM:}") String sender,
            @Value("${SMTP_ALERT_EMAIL:}") String recipient) {
        this.jdbc = jdbc;
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.sender = sender;
        this.recipient = recipient;
    }

    @Scheduled(fixedDelay = 15_000, initialDelay = 15_000)
    public void sendNext() {
        if (host.isBlank() || sender.isBlank() || recipient.isBlank()) {
            return;
        }
        var alert = jdbc.sql("""
                WITH due AS (
                    SELECT n.id FROM notifications n JOIN users u ON u.id = n.owner_id
                    WHERE u.email = :recipient AND u.enabled AND n.email_sent_at IS NULL
                        AND n.email_due_at <= now() AND n.email_attempts < 5
                    ORDER BY n.email_due_at, n.id LIMIT 1 FOR UPDATE OF n SKIP LOCKED
                )
                UPDATE notifications n SET email_due_at = now() + interval '2 minutes',
                    email_attempts = email_attempts + 1
                FROM due WHERE n.id = due.id
                RETURNING n.id, n.incident_id, n.event
                """).param("recipient", recipient).query((row, index) -> new Alert(row.getLong(1),
                row.getLong(2), row.getString(3))).optional();
        if (alert.isEmpty()) {
            return;
        }

        Alert notification = alert.get();
        try {
            send(notification);
            jdbc.sql("UPDATE notifications SET email_sent_at = now() WHERE id = :id")
                    .param("id", notification.id()).update();
        } catch (MessagingException exception) {
            LOG.warn("SMTP delivery failed for notification {} ({})", notification.id(),
                    exception.getClass().getSimpleName());
        }
    }

    private void send(Alert notification) throws MessagingException {
        Properties settings = new Properties();
        settings.setProperty("mail.smtp.starttls.enable", "true");
        settings.setProperty("mail.smtp.starttls.required", "true");
        settings.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        settings.setProperty("mail.smtp.auth", Boolean.toString(!username.isBlank()));
        settings.setProperty("mail.smtp.connectiontimeout", "5000");
        settings.setProperty("mail.smtp.timeout", "5000");
        settings.setProperty("mail.smtp.writetimeout", "5000");
        Session session = Session.getInstance(settings);
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender, true));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipient, true));
        message.setSubject("API Monitor incident #" + notification.incidentId() + " " + notification.event());
        message.setText("Open API Monitor to view incident #" + notification.incidentId() + ".");
        message.saveChanges();
        try (Transport transport = session.getTransport("smtp")) {
            transport.connect(host, port, username.isBlank() ? null : username,
                    username.isBlank() ? null : password);
            transport.sendMessage(message, message.getAllRecipients());
        }
    }

    private record Alert(long id, long incidentId, String event) {}
}
