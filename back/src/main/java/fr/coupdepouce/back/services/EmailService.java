package fr.coupdepouce.back.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final String from;
    private final String frontUrl;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine,
                        @Value("${app.mail-from}") String from,
                        @Value("${app.front-url}") String frontUrl) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.from = from;
        this.frontUrl = frontUrl;
    }

    public void sendValidationEmail(String to, String validationToken) {
        try {
            Context context = new Context();
            context.setVariable("link", frontUrl + "/reservation/confirmer?token=" + validationToken);
            String html = templateEngine.process("email/validation", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setTo(to);
            helper.setFrom(from);
            helper.setSubject("Confirmez votre réservation de cours");
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Impossible d'envoyer l'email de validation", e);
        }
    }
}
