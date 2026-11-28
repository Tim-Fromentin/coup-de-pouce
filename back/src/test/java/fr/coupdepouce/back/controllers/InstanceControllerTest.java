package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.instance.name=Association test")
@Import(TestcontainersConfiguration.class)
public class InstanceControllerTest {
    @Autowired
    MockMvcTester mockMvc;

    @Test
    public void getInstanceReturnsTheConfiguredName() {
        assertThat(getInstance())
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$.name")
            .isEqualTo("Association test");
    }

    @Test
    public void getInstanceReturnsOnlyTheName() {
        assertThat(getInstance())
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .isStrictlyEqualTo("{name: 'Association test'}");
    }

    private MockMvcTester.MockMvcRequestBuilder getInstance() {
        return mockMvc.get().uri("/api/instance");
    }
}
