package com.medivax.regression;

import static org.assertj.core.api.Assertions.assertThat;

import com.medivax.vaccine.Vaccine;
import com.medivax.vaccine.VaccineController;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses the Flyway seed as is: V2 inserts the 7 vaccines of the catalog in this order:
// ESA, MPRV, HPV, TDAP, INFL, HZV, PCV. The Vaccini page and the vaccine list of "Registra una dose"
// both show GET /api/vaccines as it comes, with no sorting in the frontend, so the backend must return
// the catalog in alphabetical order by name (Antinfluenzale first).
@SpringBootTest
@Transactional
class Vax29RegressionTest {

    @Autowired
    VaccineController vaccines;

    @Test
    @DisplayName("VAX-29: GET /api/vaccines returns the catalog in alphabetical order by name, Antinfluenzale first")
    void theCatalogIsListedInAlphabeticalOrderByName() {
        // GET /api/vaccines, as the Vaccini page and "Registra una dose" ask it.
        List<Vaccine> catalog = vaccines.list();

        assertThat(catalog).hasSize(7);

        assertThat(catalog)
                .extracting(Vaccine::getName)
                .as("vaccine names returned by GET /api/vaccines (must be in alphabetical order)")
                .containsExactly(
                        "Antinfluenzale stagionale",
                        "Difterite-Tetano-Pertosse (adulti)",
                        "Esavalente (DTPa-IPV-HB-Hib)",
                        "Herpes zoster ricombinante",
                        "Morbillo-Parotite-Rosolia-Varicella",
                        "Papillomavirus 9-valente",
                        "Pneumococco coniugato 20-valente");

        assertThat(catalog)
                .extracting(Vaccine::getCode)
                .as("vaccine codes returned by GET /api/vaccines, in the order of their names")
                .containsExactly("INFL", "TDAP", "ESA", "HZV", "MPRV", "HPV", "PCV");
    }
}
