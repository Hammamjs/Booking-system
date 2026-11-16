package com.app.booking.modules.notification.infrastructure.email.provider;

import com.app.booking.modules.notification.application.port.out.EmailProvider;
import com.app.booking.modules.notification.domain.model.Email;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component("smtp")
@RequiredArgsConstructor
public class SmtpEmailProvider implements EmailProvider {

    private final JavaMailSender mailSender;

    @Override
    public void send(Email email) {

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");


            helper.setTo(email.recipient());
            helper.setSubject(email.subject());
            helper.setText(email.body(), email.html());

            if (email.cc() != null && !email.cc().isEmpty()) {
                helper.setCc(email.cc().toArray(new String[0]));
            }

            if (email.bcc() != null && !email.bcc().isEmpty()) {
                helper.setBcc(email.bcc().toArray(new String[0]));
            }

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send email ", e);
        }

    }
}
