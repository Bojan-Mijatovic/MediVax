package com.medivax.regression;

import static org.assertj.core.api.Assertions.assertThat;

import com.medivax.dose.DoseService;
import com.medivax.patient.Patient;
import com.medivax.patient.PatientRepository;
import com.medivax.schedule.DueController;
import com.medivax.schedule.DueService.DueRow;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses the Flyway seed as is: patient 15 (Santoro Corrado, SNTCRD38B23H501T, tel. 378 7824527, V1) got HZV dose 1
// on 2026-10-28 (V4). HZV has 2 doses 60 days apart (V2), so his 2nd dose is due on Sunday 2026-12-27.
// The Scadenze page asks GET /api/due for the Monday-to-Sunday week: from=Monday, to=Sunday, both included (VAX-8).
@SpringBootTest
@Transactional
class Vax17RegressionTest {

    private static final long SANTORO_CORRADO = 15L;
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 21);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 27);

    @Autowired
    DueController due;

    @Autowired
    DoseService doses;

    @Autowired
    PatientRepository patients;

    @Test
    @DisplayName("VAX-17: Scadenze for the week 21/12-27/12 lists Santoro Corrado's second Herpes zoster dose, due on Sunday 27/12/2026")
    void theWeekListsTheDosesDueOnSundayItsLastDay() {
        assertThat(MONDAY.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(SUNDAY.getDayOfWeek()).isEqualTo(DayOfWeek.SUNDAY);

        Patient santoro = patients.findById(SANTORO_CORRADO).orElseThrow();
        assertThat(santoro.displayName()).isEqualTo("Santoro Corrado");
        assertThat(santoro.getFiscalCode()).isEqualTo("SNTCRD38B23H501T");

        // His card shows the 2nd Herpes zoster dose due on Sunday 27/12/2026.
        assertThat(doses.card(SANTORO_CORRADO).next())
                .anySatisfy(n -> {
                    assertThat(n.vaccineCode()).isEqualTo("HZV");
                    assertThat(n.doseNumber()).isEqualTo(2);
                    assertThat(n.dueOn()).isEqualTo(SUNDAY);
                });

        // GET /api/due?from=2026-12-21&to=2026-12-27, as the Scadenze page sends it (weekOf: Monday..Monday+6).
        List<DueRow> week = due.due(MONDAY, SUNDAY);

        assertThat(week)
                .as("call list for the week %s..%s (to is included, so Sunday's doses must be listed)", MONDAY, SUNDAY)
                .anySatisfy(r -> {
                    assertThat(r.patientId()).isEqualTo(SANTORO_CORRADO);
                    assertThat(r.patientName()).isEqualTo("Santoro Corrado");
                    assertThat(r.fiscalCode()).isEqualTo("SNTCRD38B23H501T");
                    assertThat(r.phone()).isEqualTo("378 7824527");
                    assertThat(r.vaccineCode()).isEqualTo("HZV");
                    assertThat(r.doseNumber()).isEqualTo(2);
                    assertThat(r.dueOn()).isEqualTo(SUNDAY);
                });

        // A one-day period on that Sunday (from == to) must list it too.
        assertThat(due.due(SUNDAY, SUNDAY))
                .as("call list for the single day %s (from and to, both included)", SUNDAY)
                .anySatisfy(r -> {
                    assertThat(r.patientId()).isEqualTo(SANTORO_CORRADO);
                    assertThat(r.vaccineCode()).isEqualTo("HZV");
                    assertThat(r.doseNumber()).isEqualTo(2);
                    assertThat(r.dueOn()).isEqualTo(SUNDAY);
                });
    }
}
