package com.medivax.regression;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.medivax.common.ConflictException;
import com.medivax.dose.DoseRequest;
import com.medivax.dose.DoseService;
import com.medivax.patient.Patient;
import com.medivax.patient.PatientRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses the Flyway seed as is: patient 8 (De Luca Laura, born 2026-04-28) got ESA dose 1 on 2026-07-07
// and dose 2 on 2026-09-21 (V4). ESA has 3 doses 60 days apart (V2), so dose 3 is due from 2026-11-20
// (dose 2 + 60 days), not from 2026-09-05 (dose 1 + 60 days).
@SpringBootTest
@Transactional
class Vax21RegressionTest {

    private static final long DE_LUCA_LAURA = 8L;
    private static final LocalDate SECOND_DOSE = LocalDate.of(2026, 9, 21);
    private static final LocalDate THIRD_DOSE_DUE = LocalDate.of(2026, 11, 20);
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 16);

    @Autowired
    DoseService doses;

    @Autowired
    PatientRepository patients;

    @Test
    @DisplayName("VAX-21: the card shows the third ESA dose due 60 days after the second dose (20/11/2026)")
    void theCardShowsTheThirdEsaDoseDueSixtyDaysAfterTheLastDose() {
        Patient deLuca = patients.findById(DE_LUCA_LAURA).orElseThrow();
        assertThat(deLuca.displayName()).isEqualTo("De Luca Laura");

        assertThat(doses.card(DE_LUCA_LAURA).doses())
                .filteredOn(d -> d.vaccineCode().equals("ESA"))
                .extracting(d -> d.givenOn())
                .containsExactly(LocalDate.of(2026, 7, 7), SECOND_DOSE);

        assertThat(doses.card(DE_LUCA_LAURA).next())
                .filteredOn(n -> n.vaccineCode().equals("ESA"))
                .singleElement()
                .satisfies(n -> {
                    assertThat(n.doseNumber()).isEqualTo(3);
                    assertThat(n.dueOn())
                            .as("ESA dose 3 due date (2nd dose %s + 60 days)", SECOND_DOSE)
                            .isEqualTo(THIRD_DOSE_DUE);
                });
    }

    @Test
    @DisplayName("VAX-21: REGISTRA refuses the third ESA dose before 20/11/2026, 60 days after the second dose")
    void aThirdEsaDoseBeforeSixtyDaysFromTheSecondIsRefused() {
        assertThatThrownBy(() -> doses.record(new DoseRequest(DE_LUCA_LAURA, "ESA", TODAY, "ESA-25B")))
                .as("recording ESA dose 3 on %s, 4 days before %s", TODAY, THIRD_DOSE_DUE)
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not before 20/11/2026");
    }
}
