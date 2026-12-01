package org.example.integration;

import jakarta.persistence.EntityManager;
import org.example.encje.Drzewo;
import org.example.repository.jpa.DrzewoJpaRepository;
import org.example.service.DrzewoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("Testy integracyjne drzew")
class DrzewoIntegrationTest {

    @Autowired
    private DrzewoService service;
    @Autowired
    private DrzewoJpaRepository repository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void dodawanieDrzewa() {
        Drzewo drzewo = new Drzewo(null, "Dab", 20, 40, false);

        Drzewo zapisane = service.add(drzewo);
        assertNotNull(zapisane.getId());
        entityManager.flush();
        entityManager.clear();

        Drzewo wynik = repository.findById(zapisane.getId()).orElseThrow();

        assertAll(
                () -> assertEquals("Dab", wynik.getGatunek()),
                () -> assertEquals(20.0, wynik.getWysokosc()),
                () -> assertEquals(40.0, wynik.getSrednica()),
                () -> assertTrue(wynik.isAktywny())
        );
    }

    @Test
    void aktualizacjaDrzewa() {
        Drzewo zapisane = service.add(
                new Drzewo(null, "Dab", 20, 40, false)
        );
        Long id = zapisane.getId();

        Drzewo noweDane = new Drzewo(null, "Sosna", 25, 50, true);
        service.update(id, noweDane);
        entityManager.flush();
        entityManager.clear();

        Drzewo wynik = repository.findById(id)
                .orElseThrow();

        assertAll(
                () -> assertEquals("Sosna", wynik.getGatunek()),
                () -> assertEquals(25.0, wynik.getWysokosc()),
                () -> assertEquals(50.0, wynik.getSrednica()),
                () -> assertTrue(wynik.isSciete())
        );
    }

    @Test
    void usuwanieDrzewa() {
        Drzewo zapisane = service.add(new Drzewo(null, "Brzoza", 15, 30, false));

        Long id = zapisane.getId();
        service.delete(id);
        entityManager.flush();
        entityManager.clear();

        assertFalse(repository.existsById(id));
    }
}