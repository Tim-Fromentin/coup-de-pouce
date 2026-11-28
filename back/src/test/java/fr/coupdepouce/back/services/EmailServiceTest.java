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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = "management.health.mail.enabled=false")
@TestPropertySource(properties = "app.instance.name=Association test")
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

    @Test
    public void emailsContainTheConfiguredInstanceName() throws Exception {
        sendAllEmails();

        assertThat(allTexts(sentEmail(4)))
            .hasSize(8)
            .allSatisfy(text -> assertThat(text)
                .contains("Association test"));
    }

    @Test
    public void emailsDoNotContainTheOldHardcodedName() throws Exception {
        sendAllEmails();

        assertThat(allTexts(sentEmail(4)))
            .hasSize(8)
            .allSatisfy(text -> assertThat(text)
                .doesNotContain("Coup de pouce"));
    }

    private void sendAllEmails() {
        emailService.sendValidationEmail("parent@test.fr", "jeton-confirmation");
        emailService.sendParentConfirmationEmail("parent@test.fr", "jeton-annulation", "Léa", "CP", "Mathématiques",
            "samedi 25 octobre 2026 à 14h30", "Médiathèque", "3 rue de la Paix, 41000 Blois");
        emailService.sendVolunteerConfirmationEmail("benevole@test.fr", "jeton-annulation-benevole", "Alice", "Léa", "CP", "Mathématiques",
            "samedi 25 octobre 2026 à 14h30", "Médiathèque", "3 rue de la Paix, 41000 Blois");
        emailService.sendCancellationEmail("benevole@test.fr", "Alice", "PARENT", "CP", "Mathématiques",
            "samedi 25 octobre 2026 à 14h30", "Médiathèque");
    }


    private MimeMessage sentMessage() {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(javaMailSender).send(captor.capture());
        return captor.getValue();
    }

    private List<MimeMessage> sentEmail(int count) {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(javaMailSender, times(count)).send(captor.capture());
        return captor.getAllValues();
    }

    private List<String> allTexts(List<MimeMessage> messages) throws Exception {
        List<String> texts = new ArrayList<>();
        for (MimeMessage message : messages){
            texts.addAll(textParts(message));
        }
        return texts;
    }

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
