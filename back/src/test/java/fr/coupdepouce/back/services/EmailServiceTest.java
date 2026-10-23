package fr.coupdepouce.back.services;

import fr.coupdepouce.back.TestcontainersConfiguration;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// La santé du mail (Actuator) a besoin du vrai JavaMailSender : on la coupe, puisqu'il est remplacé par une doublure
@SpringBootTest(properties = "management.health.mail.enabled=false")
@Import(TestcontainersConfiguration.class)
public class EmailServiceTest {

    @MockitoBean
    JavaMailSender javaMailSender;

    @Autowired
    EmailService emailService;

    @BeforeEach
    void setUp() {
        when(javaMailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));
    }

    @Test
    public void validationEmailContainsTheConfirmationLink() throws Exception {
        emailService.sendValidationEmail("parent@test.fr", "jeton-test");

        MimeMessage message = sentMessage();
        assertThat(message.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo("parent@test.fr");
        assertThat(message.getFrom()[0].toString()).isEqualTo("no-reply@coupdepouce.local");
        assertThat(message.getSubject()).isEqualTo("Confirmez votre réservation de cours");
        assertThat(textParts(message))
            .hasSize(2)
            .allSatisfy(text -> assertThat(text).contains("http://localhost:4200/reservation/confirmer?token=jeton-test"));
    }

    @Test
    public void parentConfirmationEmailContainsTheSummaryAndTheCancelLink() throws Exception {
        emailService.sendParentConfirmationEmail("parent@test.fr", "jeton-annulation", "Léa", "CP", "Mathématiques",
            "samedi 25 octobre 2026 à 14h30", "Médiathèque", "3 rue de la Paix, 41000 Blois");

        MimeMessage message = sentMessage();
        assertThat(message.getSubject()).isEqualTo("Votre réservation est confirmée");
        assertThat(textParts(message))
            .hasSize(2)
            .allSatisfy(text -> assertThat(text)
                .contains("Léa", "CP", "Mathématiques", "samedi 25 octobre 2026 à 14h30", "Médiathèque")
                .contains("http://localhost:4200/reservation/annuler?token=jeton-annulation"));
    }

    // Récupère le message que EmailService a donné à la doublure de JavaMailSender
    private MimeMessage sentMessage() {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(javaMailSender).send(captor.capture());
        return captor.getValue();
    }

    // Descend dans les parties imbriquées du message et renvoie ses contenus texte (version texte et version HTML)
    private List<String> textParts(Part part) throws Exception {
        List<String> texts = new ArrayList<>();
        Object content = part.getContent();
        if (content instanceof Multipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                texts.addAll(textParts(multipart.getBodyPart(i)));
            }
        } else if (content instanceof String text) {
            texts.add(text);
        }
        return texts;
    }
}
