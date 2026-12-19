package io.github.guifami.haktoo.infrastructure;

import io.github.guifami.haktoo.application.port.Mailbox;
import io.github.guifami.haktoo.domain.User;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

/** Sends to the mail server of the Docker Compose, which shows every message in a page instead of delivering it. */
public final class SmtpMailbox implements Mailbox {

    private static final String TIMEOUT_MILLISECONDS = "5000";

    private final Session session;
    private final String from;

    public SmtpMailbox(String host, int port, String from) {
        var properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", String.valueOf(port));
        properties.put("mail.smtp.connectiontimeout", TIMEOUT_MILLISECONDS);
        properties.put("mail.smtp.timeout", TIMEOUT_MILLISECONDS);
        this.session = Session.getInstance(properties);
        this.from = from;
    }

    @Override
    public void sendRecoveryCode(User user, String code) {
        try {
            var message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(user.email()));
            message.setSubject("Seu código do Haktoo", "UTF-8");
            message.setText("""
                    Olá, %s!

                    Seu código para criar outra senha é %s.
                    Ele vale por 15 minutos. Se você não pediu, ignore esta mensagem.
                    """.formatted(user.name(), code), "UTF-8");
            Transport.send(message);
        } catch (MessagingException exception) {
            throw new IllegalStateException("The mail server did not answer", exception);
        }
    }
}
