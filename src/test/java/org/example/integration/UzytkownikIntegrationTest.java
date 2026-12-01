package org.example.integration;

import jakarta.persistence.EntityManager;
import org.example.dto.RejestracjaRequest;
import org.example.encje.Rola;
import org.example.encje.Uzytkownik;
import org.example.repository.jpa.UzytkownikRepository;
import org.example.service.UzytkownikService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("Testy integracyjne uzytkownikow")
class UzytkownikIntegrationTest {

    @Autowired
    private UzytkownikService service;
    @Autowired
    private UzytkownikRepository repository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EntityManager entityManager;

    @Test
    void rejestracjaUzytkownika() {
        String login = "test_" + UUID.randomUUID();

        service.zarejestruj(new RejestracjaRequest(login, "Haslo1234"));

        entityManager.flush();
        entityManager.clear();

        Uzytkownik wynik = repository.findByLogin(login)
                .orElseThrow();

        assertAll(
                () -> assertNotNull(wynik.getId()),
                () -> assertEquals(login, wynik.getLogin()),
                () -> assertEquals(Rola.USER, wynik.getRola())
        );
    }

    @Test
    void haszowanieHasla() {
        String login = "test_" + UUID.randomUUID();
        String haslo = "Haslo1234";

        service.zarejestruj(new RejestracjaRequest(login, haslo));

        entityManager.flush();
        entityManager.clear();

        Uzytkownik wynik = repository.findByLogin(login)
                .orElseThrow();

        assertNotEquals(haslo, wynik.getHasloHash());

        assertTrue(
                passwordEncoder.matches(
                        haslo, wynik.getHasloHash()
                )
        );
    }

    @Test
    void rejestracjaZajetegoLoginu() {
        String login = "test_" + UUID.randomUUID();

        RejestracjaRequest request = new RejestracjaRequest(login, "Haslo1234");

        service.zarejestruj(request);

        entityManager.flush();
        entityManager.clear();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.zarejestruj(request)
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );
    }
}