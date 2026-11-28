package fr.coupdepouce.back.config;

import fr.coupdepouce.back.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class ReservationRateLimitFilterTest {
    @Autowired
    MockMvcTester mockMvc;

    @Value("${app.anti-spam.ip-requests-per-minute}")
    long ipRequestsPerMinute;

    @Test
    public void rateLimitReturns429AfterTooManyRequestsFromSameIp() {
        for (int i = 0; i < ipRequestsPerMinute; i++) {
            assertThat(postReservationFrom("10.0.0.1")).hasStatus(HttpStatus.BAD_REQUEST);
        }
        assertThat(postReservationFrom("10.0.0.1"))
            .hasStatus(HttpStatus.TOO_MANY_REQUESTS)
            .bodyJson()
            .extractingPath("$.detail")
            .isEqualTo("Trop de demandes de réservation depuis votre connexion. Réessayez dans quelques minutes.");
    }

    @Test
    public void requestsFromDifferentIpsAreCountedSeparately() {
        for (int i = 0; i < ipRequestsPerMinute; i++) {
            assertThat(postReservationFrom("10.0.0.2")).hasStatus(HttpStatus.BAD_REQUEST);
        }
        assertThat(postReservationFrom("10.0.0.2"))
            .hasStatus(HttpStatus.TOO_MANY_REQUESTS);

        assertThat(postReservationFrom("10.0.0.3"))
            .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    public void otherRoutesAreNotRateLimited() {
        for (int i = 0; i < ipRequestsPerMinute; i++) {
            assertThat(getLevelsFrom("10.0.0.4")).hasStatus(HttpStatus.OK);
        }
        assertThat(getLevelsFrom("10.0.0.4"))
            .hasStatus(HttpStatus.OK);
    }

    private MockMvcTester.MockMvcRequestBuilder postReservationFrom(String ip) {
        return mockMvc.post().uri("/api/reservations")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}")
            .with(request -> {
                request.setRemoteAddr(ip);
                return request;
            });
    }

    private MockMvcTester.MockMvcRequestBuilder getLevelsFrom(String ip) {
        return mockMvc.get().uri("/api/levels")
            .with(request -> {
                request.setRemoteAddr(ip);
                return request;
            });
    }
}
