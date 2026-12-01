package org.example.integration;

import org.example.encje.Uzytkownik;
import org.example.repository.jpa.UzytkownikRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class AuthIntegrationTest extends IntegrationTest {
    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UzytkownikRepository userRepo;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private void register(String login, String pass, int expectedStatus) throws Exception {
        mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"" + login + "\",\"haslo\":\"" + pass + "\"}"))
                .andExpect(status().is(expectedStatus));
    }

    // Test sprawdza czy nowo zarejestrowany użytkownik ma uprawnienia do odczytu (powinien), modyfikowania (niepowinien) bazy danych,
    // dodatkowo sprawdza poprawność szyfrowania haseł
    @Test
    void permissionTest() throws Exception {
        register("testuser","testpass123", 201);
        Uzytkownik testuser = userRepo.findByLogin("testuser").orElseThrow();

        assertThat(testuser.getHasloHash()).isNotEqualTo("testpass123").startsWith("$2");

        // niezalogowany użytkownik -> GET -> oczekiwany unauthorized
        mvc.perform(get("/api/drzewa")).andExpect(status().isUnauthorized());

        // zalogowany użytkownik -> GET -> oczekiwany ok
        mvc.perform(get("/api/drzewa").with(httpBasic("testuser","testpass123"))).andExpect(status().isOk());

        // zalogowany użytkownik NIE ADMIN -> POST -> oczekiwany forbidden
        mvc.perform(post("/api/drzewa").with(httpBasic("testuser","testpass123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"gatunek\":\"Dab\",\"wysokosc\":20,\"srednica\":40}"))
                .andExpect(status().isForbidden());

    }

    @Test
    void registerTest() throws Exception {
        // test rejestracji tym samym loginem
        register("testuser2", "testpass1", 201);
        register("testuser2", "testpass2", 409);
        // test rejestracji za krotkim haslem
        register("testuser3", "pswd", 400);

        assertThat(userRepo.existsByLogin("testuser3")).isFalse();
    }
}
