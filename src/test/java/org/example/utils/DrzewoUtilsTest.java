package org.example.utils;

import org.example.encje.Drzewo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testy DrzewoUtils")
@Tag("lab9")
class DrzewoUtilsTest {

    private DrzewoUtils utils;
    private Drzewo dab;
    private Drzewo sosna;
    private Drzewo brzoza;

    @BeforeEach
    void setUp() {
        utils = new DrzewoUtils();

        dab = new Drzewo(1L, "Dab", 20, 40, false, true);
        sosna = new Drzewo(2L, "Sosna", 15, 30, false, false);
        brzoza = new Drzewo(3L, "Brzoza", 10, 20, true, true);
    }

    @Nested
    @DisplayName("sprawdzanie stanu drzew")
    class StanDrzewaTests {

        @Test
        void czyAktywneDlaAktywnegoDrzewa() {
            assertTrue(utils.czyAktywne(dab));
        }

        @Test
        void czyAktywneDlaNieaktywnegoDrzewa() {
            assertFalse(utils.czyAktywne(sosna));
        }

        @Test
        void czyAktywneDlaNull() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czyAktywne(null)
            );
        }

        @Test
        void czyScieteDlaScietegoDrzewa() {
            assertTrue(utils.czySciete(brzoza));
        }

        @Test
        void czyScieteDlaNiescietegoDrzewa() {
            assertFalse(utils.czySciete(dab));
        }

        @Test
        void czyScieteDlaNull() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czySciete(null)
            );
        }
    }

    @Nested
    @DisplayName("porownanie wymiarow")
    class WymiaryTests {

        @ParameterizedTest
        @ValueSource(doubles = {
                -1.0,
                Double.NaN,
                Double.POSITIVE_INFINITY
        })
        void czyWyzszeNizOdrzucaNiepoprawnyProg(double prog) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czyWyzszeNiz(dab, prog)
            );
        }

        @Test
        void czyGrubszeNizDlaWiekszejSrednicy() {
            assertTrue(utils.czyGrubszeNiz(dab, 39));
        }

        @Test
        void czyGrubszeNizDlaRownejSrednicy() {
            assertFalse(utils.czyGrubszeNiz(dab, 40));
        }

        @ParameterizedTest
        @ValueSource(doubles = {
                -1.0,
                Double.NaN
        })
        void czyGrubszeNizOdrzucaNiepoprawnyProg(double prog) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czyGrubszeNiz(dab, prog)
            );
        }

        @Test
        void porownajWysokoscPierwszeNizsze() {
            assertTrue(utils.porownajWysokosc(sosna, dab) < 0);
        }

        @Test
        void porownajWysokoscRowne() {
            dab.setWysokosc(15);

            assertEquals(0, utils.porownajWysokosc(dab, sosna));
        }

        @Test
        void porownajWysokoscDlaNull() {
            assertAll(
                    () -> assertThrows(
                            IllegalArgumentException.class,
                            () -> utils.porownajWysokosc(null, dab)
                    ),
                    () -> assertThrows(
                            IllegalArgumentException.class,
                            () -> utils.porownajWysokosc(dab, null)
                    )
            );
        }

        @Test
        void roznicaWysokosciDlaTegoSamegoDrzewa() {
            assertEquals(0.0, utils.roznicaWysokosci(dab, dab));
        }

        @Test
        void roznicaWysokosciDlaNull() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.roznicaWysokosci(null, dab)
            );
        }
    }

    @Nested
    @DisplayName("sprawdzanie gatunku")
    class GatunekTests {

        @Test
        void czyGatunekIgnorujeWielkoscLiterISpacje() {
            assertTrue(utils.czyGatunek(dab, "  dAb  "));
        }

        @Test
        void czyGatunekDlaInnegoGatunku() {
            assertFalse(utils.czyGatunek(dab, "Sosna"));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" "})
        void czyGatunekOdrzucaPustyTekst(String gatunek) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czyGatunek(dab, gatunek)
            );
        }

    }

    @Nested
    @DisplayName("operacje na listach")
    class ListaDrzewTests {

        @Test
        void policzAktywneDlaMieszanejListy() {
            assertEquals(
                    2L,
                    utils.policzAktywne(List.of(dab, sosna, brzoza))
            );
        }

        @Test
        void policzAktywneDlaPustejListy() {
            assertEquals(0L, utils.policzAktywne(List.of()));
        }

        @Test
        void policzAktywneDlaListyZNull() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.policzAktywne(
                            java.util.Arrays.asList(dab, null)
                    )
            );
        }

        @Test
        void sredniaWysokoscDlaKilkuDrzew() {
            assertEquals(
                    15.0,
                    utils.sredniaWysokosc(List.of(dab, sosna, brzoza))
            );
        }

        @Test
        void sredniaWysokoscDlaPustejListy() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.sredniaWysokosc(List.of())
            );
        }

        @Test
        void najwyzszeDrzewoDlaKilkuDrzew() {
            assertSame(
                    dab,
                    utils.najwyzszeDrzewo(List.of(dab, sosna, brzoza))
            );
        }

        @Test
        void najwyzszeDrzewoDlaPustejListy() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.najwyzszeDrzewo(List.of())
            );
        }
    }

    @TestFactory
    @DisplayName("testy dynamiczne")
    Stream<DynamicTest> dynamiczneTestyWysokosci() {
        double[] progi = {0, 10, 20};
        boolean[] oczekiwane = {true, true, false};

        return java.util.stream.IntStream.range(0, progi.length)
                .mapToObj(i -> DynamicTest.dynamicTest(
                        "Prog wysokosci: " + progi[i],
                        () -> assertEquals(
                                oczekiwane[i],
                                utils.czyWyzszeNiz(dab, progi[i])
                        )
                ));
    }
}
