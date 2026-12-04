package com.medivax.regression;

import static org.assertj.core.api.Assertions.assertThat;

import com.medivax.patient.Patient;
import com.medivax.patient.PatientController;
import com.medivax.patient.PatientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses the Flyway seed as is: patient 8 is De Luca Laura (DLCLRA26D68F205F, V1), the only surname starting with "De"
// (no fiscal code starts with "DE"). Patients 6, 7, 22 are Ricci and 5 is Rinaldi, the only ones starting with "Ri".
// The Pazienti page asks GET /api/patients?q=... once the nurse has typed "almeno 2 caratteri" (VAX-2).
@SpringBootTest
@Transactional
class Vax25RegressionTest {

    private static final long DE_LUCA_LAURA = 8L;

    @Autowired
    PatientController search;

    @Autowired
    PatientRepository patients;

    @Test
    @DisplayName("VAX-25: Pazienti finds De Luca Laura with the two letters \"De\" (the page asks for at least 2 characters)")
    void twoLettersFindThePatientsWhoseSurnameStartsWithThem() {
        Patient deLuca = patients.findById(DE_LUCA_LAURA).orElseThrow();
        assertThat(deLuca.displayName()).isEqualTo("De Luca Laura");
        assertThat(deLuca.getFiscalCode()).isEqualTo("DLCLRA26D68F205F");

        // As reported: "De L" (4 characters) already finds her.
        assertThat(search.search("De L"))
                .as("GET /api/patients?q=De L")
                .extracting(Patient::getId)
                .containsExactly(DE_LUCA_LAURA);

        // GET /api/patients?q=De: two characters are enough, so she must be found.
        assertThat(search.search("De"))
                .as("GET /api/patients?q=De (2 characters, the minimum the Pazienti page asks for)")
                .extracting(Patient::displayName)
                .containsExactly("De Luca Laura");

        // The same for any surname typed with two letters, in any case.
        assertThat(search.search("ri"))
                .as("GET /api/patients?q=ri (2 characters)")
                .extracting(Patient::displayName)
                .containsExactly("Ricci Iolanda", "Ricci Luca", "Ricci Sara", "Rinaldi Aurora");

        // One character is still too few.
        assertThat(search.search("D"))
                .as("GET /api/patients?q=D (1 character, below the minimum)")
                .isEmpty();
    }
}
