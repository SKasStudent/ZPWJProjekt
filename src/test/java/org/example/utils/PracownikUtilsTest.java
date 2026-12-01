package org.example.utils;

import org.example.encje.Pracownik;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testy PracownikUtils")
@Tag("lab9")
class PracownikUtilsTest {

    private PracownikUtils utils;
    private Pracownik jan;
    private Pracownik anna;
    private Pracownik piotr;

    @BeforeEach
    void setUp() {
        utils = new PracownikUtils();

        jan = new Pracownik(1L, "Jan", "Programista", 5000, true);
        anna = new Pracownik(2L, "Anna", "Tester", 7000, false);
        piotr = new Pracownik(3L, "Piotr", "Programista", 3000, true);
    }

    @Nested
    @DisplayName("Aktywnosc i pensja")
    class AktywnoscIPensjaTests {

        @Test
        void czyAktywnyDlaAktywnegoPracownika() {
            assertTrue(utils.czyAktywny(jan));
        }

        @Test
        void czyAktywnyDlaNieaktywnegoPracownika() {
            assertFalse(utils.czyAktywny(anna));
        }

        @Test
        void czyAktywnyDlaNull() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czyAktywny(null)
            );
        }

        @Test
        void czyWysokaPensjaPowyzejProgu() {
            assertTrue(utils.czyWysokaPensja(jan, 4999));
        }

        @Test
        void czyWysokaPensjaNaGranicy() {
            assertFalse(utils.czyWysokaPensja(jan, 5000));
        }

        @ParameterizedTest
        @ValueSource(doubles = {-1.0, Double.NaN})
        void czyWysokaPensjaOdrzucaBlednyProg(double prog) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czyWysokaPensja(jan, prog)
            );
        }

        @Test
        void czyPensjaCoNajmniejNaGranicy() {
            assertTrue(utils.czyPensjaCoNajmniej(jan, 5000));
        }

        @Test
        void czyPensjaCoNajmniejPonizejMinimum() {
            assertFalse(utils.czyPensjaCoNajmniej(jan, 5001));
        }
    }

    @Nested
    @DisplayName("Stanowisko")
    class StanowiskoTests {
        @Test
        void czyStanowiskoDlaInnejNazwy() {
            assertFalse(utils.czyStanowisko(jan, "Tester"));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" "})
        void czyStanowiskoOdrzucaPusteDane(String stanowisko) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.czyStanowisko(jan, stanowisko)
            );
        }
    }

    @Nested
    @DisplayName("Porownywanie pensji i podwyzki")
    class ObliczeniaTests {

        @Test
        void porownajPensjePierwszyZarabiaWiecej() {
            assertTrue(utils.porownajPensje(anna, jan) > 0);
        }

        @Test
        void porownajPensjeRowne() {
            piotr.setPensja(5000);

            assertEquals(0, utils.porownajPensje(jan, piotr));
        }

        @Test
        void porownajPensjeDlaNull() {
            assertAll(
                    () -> assertThrows(
                            IllegalArgumentException.class,
                            () -> utils.porownajPensje(null, jan)
                    ),
                    () -> assertThrows(
                            IllegalArgumentException.class,
                            () -> utils.porownajPensje(jan, null)
                    )
            );
        }
        @Test
        void roznicaPensjiDlaTejSamejOsoby() {
            assertEquals(0, utils.roznicaPensji(jan, jan));
        }

        @Test
        void roznicaPensjiDlaNull() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.roznicaPensji(jan, null)
            );
        }

        @ParameterizedTest
        @ValueSource(doubles = {
                -1.0,
                Double.NaN,
                Double.POSITIVE_INFINITY
        })
        void pensjaPoPodwyzceOdrzucaBlednyProcent(
                double procent
        ) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.pensjaPoPodwyzce(jan, procent)
            );
        }
    }

    @Nested
    @DisplayName("Operacje na listach pracownikow")
    class ListaPracownikowTests {

        @Test
        void policzAktywnychDlaMieszanejListy() {
            assertEquals(
                    2L,
                    utils.policzAktywnych(List.of(jan, anna, piotr))
            );
        }

        @Test
        void policzAktywnychDlaPustejListy() {
            assertEquals(0L, utils.policzAktywnych(List.of()));
        }

        @Test
        void policzAktywnychDlaListyZNull() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.policzAktywnych(
                            Arrays.asList(jan, null)
                    )
            );
        }

        @Test
        void sredniaPensjaDlaKilkuPracownikow() {
            assertEquals(
                    5000,
                    utils.sredniaPensja(List.of(jan, anna, piotr))
            );
        }

        @Test
        void najlepiejZarabiajacyDlaKilkuPracownikow() {
            assertSame(
                    anna,
                    utils.najlepiejZarabiajacy(
                            List.of(jan, anna, piotr)
                    )
            );
        }

        @Test
        void najlepiejZarabiajacyDlaNullListy() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> utils.najlepiejZarabiajacy(null)
            );
        }
    }

    @TestFactory
    @DisplayName("Dynamiczne testy podwyzek")
    Stream<DynamicTest> dynamiczneTestyPodwyzek() {
        double[] procenty = {0, 10};
        double[] wyniki = {5000, 5500};

        return java.util.stream.IntStream.range(
                0, procenty.length
        ).mapToObj(i -> DynamicTest.dynamicTest(
                "Podwyzka: " + procenty[i] + "%",
                () -> assertEquals(
                        wyniki[i],
                        utils.pensjaPoPodwyzce(jan, procenty[i]),
                        0.000001
                )
        ));
    }
}
