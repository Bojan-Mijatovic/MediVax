package com.medivax.regression;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.medivax.common.ConflictException;
import com.medivax.dose.DoseRequest;
import com.medivax.dose.DoseService;
import com.medivax.dose.DoseView;
import com.medivax.patient.Patient;
import com.medivax.patient.PatientRepository;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses the Flyway seed as is: patient 6 (Ricci Sara, born 1943-08-19, V1) got INFL dose 1 on 2025-11-16 and
// TDAP dose 1 on 2017-10-03 (V4). Both are 1-dose series with a booster (V2): INFL every 12 months, TDAP every
// 120 months. So the INFL booster is due from 2026-11-16 and the TDAP booster from 2027-10-03; REGISTRA
// (POST /api/doses -> DoseService.record) must refuse either one before that day, as it does inside a series.
// Lots: INFL-26N (expiry 2027-05-31, 200 doses) and TDAP-26A (expiry 2028-02-29, 50 doses), V3.
@SpringBootTest
@Transactional
class Vax27RegressionTest {

    private static final long RICCI_SARA = 6L;

    private static final LocalDate LAST_INFLUENZA = LocalDate.of(2025, 11, 16);
    private static final LocalDate INFLUENZA_BOOSTER_DUE = LocalDate.of(2026, 11, 16);
    private static final LocalDate INFLUENZA_TOO_EARLY = LocalDate.of(2026, 5, 12);

    private static final LocalDate LAST_TDAP = LocalDate.of(2017, 10, 3);
    private static final LocalDate TDAP_BOOSTER_DUE = LocalDate.of(2027, 10, 3);
    private static final LocalDate TDAP_TOO_EARLY = LocalDate.of(2026, 11, 18);

    @Autowired
    DoseService doses;

    @Autowired
    PatientRepository patients;

    private void assertIsRicciSara() {
        Patient ricci = patients.findById(RICCI_SARA).orElseThrow();
        assertThat(ricci.displayName()).isEqualTo("Ricci Sara");
        assertThat(ricci.getBirthDate()).isEqualTo(LocalDate.of(1943, 8, 19));
    }

    @Test
    @DisplayName("VAX-27: REGISTRA refuses Ricci Sara's influenza booster on 12/05/2026, before 16/11/2026 (12 months after 16/11/2025)")
    void anInfluenzaBoosterBeforeTwelveMonthsFromTheLastDoseIsRefused() {
        assertIsRicciSara();

        // The card already says the influenza booster (dose 2) is due on 16/11/2026: the due date is right.
        assertThat(doses.card(RICCI_SARA).next())
                .filteredOn(n -> n.vaccineCode().equals("INFL"))
                .singleElement()
                .satisfies(n -> {
                    assertThat(n.doseNumber()).isEqualTo(2);
                    assertThat(n.booster()).isTrue();
                    assertThat(n.dueOn())
                            .as("INFL booster due date (last dose %s + 12 months)", LAST_INFLUENZA)
                            .isEqualTo(INFLUENZA_BOOSTER_DUE);
                });

        // The reporter's case: an influenza dose recorded on 12/05/2026, six months after the previous one.
        AtomicReference<DoseView> recorded = new AtomicReference<>();
        Throwable refused = catchThrowable(() -> recorded.set(doses.record(new DoseRequest(RICCI_SARA, "INFL", INFLUENZA_TOO_EARLY, "INFL-26N"))));
        assertThat(refused)
                .as("the INFL booster on %s is 6 months early (due on %s) and must be refused, but REGISTRA recorded %s",
                        INFLUENZA_TOO_EARLY, INFLUENZA_BOOSTER_DUE, recorded.get())
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("givenOn:")
                .hasMessageContaining("not before 16/11/2026");
    }

    @Test
    @DisplayName("VAX-27: REGISTRA refuses Ricci Sara's TDAP booster on 18/11/2026, before 03/10/2027 (10 years after 03/10/2017)")
    void aTdapBoosterBeforeTenYearsFromTheLastDoseIsRefused() {
        assertIsRicciSara();

        assertThat(doses.card(RICCI_SARA).next())
                .filteredOn(n -> n.vaccineCode().equals("TDAP"))
                .singleElement()
                .satisfies(n -> {
                    assertThat(n.doseNumber()).isEqualTo(2);
                    assertThat(n.booster()).isTrue();
                    assertThat(n.dueOn())
                            .as("TDAP booster due date (last dose %s + 120 months)", LAST_TDAP)
                            .isEqualTo(TDAP_BOOSTER_DUE);
                });

        AtomicReference<DoseView> recorded = new AtomicReference<>();
        Throwable refused = catchThrowable(() -> recorded.set(doses.record(new DoseRequest(RICCI_SARA, "TDAP", TDAP_TOO_EARLY, "TDAP-26A"))));
        assertThat(refused)
                .as("the TDAP booster on %s is early (due on %s, 10 years after %s) and must be refused, but REGISTRA recorded %s",
                        TDAP_TOO_EARLY, TDAP_BOOSTER_DUE, LAST_TDAP, recorded.get())
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("givenOn:")
                .hasMessageContaining("not before 03/10/2027");
    }
}
