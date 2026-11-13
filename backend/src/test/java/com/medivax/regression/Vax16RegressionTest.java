package com.medivax.regression;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.medivax.common.Ages;
import com.medivax.common.ConflictException;
import com.medivax.dose.Dose;
import com.medivax.dose.DoseController;
import com.medivax.dose.DoseRepository;
import com.medivax.dose.DoseRequest;
import com.medivax.dose.DoseView;
import com.medivax.patient.Patient;
import com.medivax.patient.PatientRepository;
import com.medivax.vaccine.VaccineRepository;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses the Flyway seed for the catalog and the lots: HPV is given up to 26 years included, 2 doses 180 days apart (V2);
// lot HPV-24X (expiry 2026-09-30) and HPV-25D (expiry 2026-12-31, 30 doses) are in the fridge (V3).
// The patients are synthetic (ZZZ fiscal codes), shaped like the ticket's: dose 1 given last spring, dose 2 today.
@SpringBootTest
@Transactional
class Vax16RegressionTest {

    private static final LocalDate LAST_SPRING = LocalDate.of(2026, 4, 20);
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 13);

    @Autowired
    DoseController registra;

    @Autowired
    DoseRepository doses;

    @Autowired
    PatientRepository patients;

    @Autowired
    VaccineRepository vaccines;

    /** A patient born on `birthDate` whose first HPV dose was recorded last spring. */
    private Patient withFirstHpvDoseLastSpring(String fiscalCode, String firstName, LocalDate birthDate) {
        Patient p = patients.save(new Patient(fiscalCode, "Prova", firstName, "M", birthDate, "Roma"));
        doses.save(new Dose(p.getId(), "HPV", 1, LAST_SPRING, "HPV-24X"));
        return p;
    }

    @Test
    @DisplayName("VAX-16: REGISTRA records the second HPV dose of a patient who is 26 (HPV is given up to 26 years included)")
    void aPatientWhoIs26OnTheDoseDateGetsTheSecondHpvDose() {
        assertThat(vaccines.findById("HPV").orElseThrow().getMaxAgeYears()).isEqualTo(26);

        // Turned 26 on 15/08/2026: 25 when dose 1 was given, 26 today.
        Patient gentile = withFirstHpvDoseLastSpring("ZZZGNT00M15H501E", "Ventiseienne", LocalDate.of(2000, 8, 15));
        assertThat(Ages.years(gentile.getBirthDate(), LAST_SPRING)).isEqualTo(25);
        assertThat(Ages.years(gentile.getBirthDate(), TODAY)).isEqualTo(26);

        // POST /api/doses
        AtomicReference<DoseView> recorded = new AtomicReference<>();
        Throwable refusal = catchThrowable(() -> recorded.set(registra.record(new DoseRequest(gentile.getId(), "HPV", TODAY, "HPV-25D"))));

        assertThat(refusal)
                .as("REGISTRA must accept HPV dose 2 on %s for a patient who is 26 (max age 26 years, included), but refused it", TODAY)
                .isNull();
        assertThat(recorded.get().vaccineCode()).isEqualTo("HPV");
        assertThat(recorded.get().doseNumber()).isEqualTo(2);
        assertThat(recorded.get().givenOn()).isEqualTo(TODAY);
    }

    @Test
    @DisplayName("VAX-16: REGISTRA still refuses HPV for a patient who is 27 (over the 26 years included)")
    void aPatientWhoIs27OnTheDoseDateIsRefusedHpv() {
        // Turned 27 on 15/08/2026: 26 when dose 1 was given, 27 today.
        Patient older = withFirstHpvDoseLastSpring("ZZZVNT99M15H501F", "Ventisettenne", LocalDate.of(1999, 8, 15));
        assertThat(Ages.years(older.getBirthDate(), TODAY)).isEqualTo(27);

        assertThatThrownBy(() -> registra.record(new DoseRequest(older.getId(), "HPV", TODAY, "HPV-25D")))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("up to 26 years")
                .hasMessageContaining("the patient is 27");
    }
}
