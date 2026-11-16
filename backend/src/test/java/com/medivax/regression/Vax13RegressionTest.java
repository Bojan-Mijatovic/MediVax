package com.medivax.regression;

import static org.assertj.core.api.Assertions.assertThat;

import com.medivax.dose.DoseService;
import com.medivax.patient.Patient;
import com.medivax.patient.PatientRepository;
import com.medivax.schedule.DueController;
import com.medivax.schedule.DueService.DueRow;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses the Flyway seed as is: patient 27 (Ferrara Iolanda) got HZV dose 1 on 2026-09-23 (V4),
// HZV has 2 doses 60 days apart (V2), so her 2nd dose is due on Sunday 2026-11-22.
@SpringBootTest
@Transactional
class Vax13RegressionTest {

    private static final long FERRARA_IOLANDA = 27L;
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 16);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 11, 22);

    @Autowired
    DueController due;

    @Autowired
    DoseService doses;

    @Autowired
    PatientRepository patients;

    @Test
    @DisplayName("VAX-13: Scadenze lists the doses due on Sunday, the last day of the Monday-to-Sunday week")
    void theWeekListsTheDosesDueOnItsLastDay() {
        Patient ferrara = patients.findById(FERRARA_IOLANDA).orElseThrow();
        assertThat(ferrara.displayName()).isEqualTo("Ferrara Iolanda");

        // Her card shows the 2nd Herpes zoster dose due on Sunday 22/11/2026.
        assertThat(doses.card(FERRARA_IOLANDA).next())
                .anySatisfy(n -> {
                    assertThat(n.vaccineCode()).isEqualTo("HZV");
                    assertThat(n.doseNumber()).isEqualTo(2);
                    assertThat(n.dueOn()).isEqualTo(SUNDAY);
                });

        // GET /api/due?from=2026-11-16&to=2026-11-22: "from and to, both included" (VAX-8).
        List<DueRow> week = due.due(MONDAY, SUNDAY);

        assertThat(week)
                .as("doses due in the week %s..%s (to is included, so Sunday's doses must be listed)", MONDAY, SUNDAY)
                .anySatisfy(r -> {
                    assertThat(r.patientId()).isEqualTo(FERRARA_IOLANDA);
                    assertThat(r.patientName()).isEqualTo("Ferrara Iolanda");
                    assertThat(r.vaccineCode()).isEqualTo("HZV");
                    assertThat(r.doseNumber()).isEqualTo(2);
                    assertThat(r.dueOn()).isEqualTo(SUNDAY);
                });

        // A one-day range (from == to) is a valid range and must list the doses due on that day.
        assertThat(due.due(SUNDAY, SUNDAY))
                .as("doses due on %s alone (from == to)", SUNDAY)
                .extracting(DueRow::patientId)
                .contains(FERRARA_IOLANDA);
    }
}
