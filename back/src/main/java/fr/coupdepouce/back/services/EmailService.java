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
    private final String instanceName;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine,
                        @Value("${app.mail-from}") String from,
                        @Value("${app.front-url}") String frontUrl,
                        @Value("${app.instance.name}") String instanceName) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.from = from;
        this.frontUrl = frontUrl;
        this.instanceName = instanceName;
    }

    public void sendValidationEmail(String to, String validationToken) {
        Context context = new Context();
        context.setVariable("link", frontUrl + "/reservation/confirmer?token=" + validationToken);
        send(context, "email/validation", to, "Confirmez votre réservation de cours");
    }

    public void sendParentConfirmationEmail(String to, String cancelToken, String studentFirstName, String level, String subject, String date, String locationName, String locationAddress) {
        Context context = new Context();
        context.setVariable("cancelLink", frontUrl + "/reservation/annuler?token=" + cancelToken);
        context.setVariable("studentFirstName", studentFirstName);
        context.setVariable("level", level);
        context.setVariable("subject", subject);
        context.setVariable("date", date);
        context.setVariable("locationName", locationName);
        context.setVariable("locationAddress", locationAddress);
        send(context, "email/parent-confirmation", to, "Votre réservation est confirmée");
    }

    public void sendVolunteerConfirmationEmail(String to, String cancelToken, String volunteerFirstName, String studentFirstName, String level, String subject, String date, String locationName, String locationAddress) {
        Context context = new Context();
        context.setVariable("cancelLink", frontUrl + "/reservation/annuler?token=" + cancelToken);
        context.setVariable("volunteerFirstName", volunteerFirstName);
        context.setVariable("studentFirstName", studentFirstName);
        context.setVariable("level", level);
        context.setVariable("subject", subject);
        context.setVariable("date", date);
        context.setVariable("locationName", locationName);
        context.setVariable("locationAddress", locationAddress);
        send(context, "email/volunteer-confirmation", to, "Nouveau cours réservé");
    }


    public void sendCancellationEmail(
        String to,
        String name,
        String cancelledBy,
        String level,
        String subject,
        String date,
        String locationName
    ){
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("cancelledBy", cancelledBy);
        context.setVariable("level", level);
        context.setVariable("subject", subject);
        context.setVariable("date", date);
        context.setVariable("locationName", locationName);
        send(context, "email/cancellation", to, "Cours annulé");
    }

    private void send(Context context, String template, String to, String emailSubject) {
        context.setVariable("instanceName", instanceName);
        try {
            String html = templateEngine.process(template, context);
            String text = templateEngine.process(template + ".txt", context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setFrom(from);
            helper.setSubject(emailSubject);
            helper.setText(text, html);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Impossible d'envoyer l'email " + template, e);
        }
    }
}
