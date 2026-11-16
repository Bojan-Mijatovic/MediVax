# Scheda e dosi

Code: `backend/src/main/java/com/medivax/dose`

Records the doses given at the vaccination centre and builds the patient's vaccination card. Before saving a dose, `DoseService.record` checks what a nurse would check: the lot belongs to that vaccine, hasn't expired on the day and still has doses left; the patient is within the vaccine's age range on the day of the dose; and the dose isn't earlier than its interval (and isn't added after a series that is complete and has no booster). A failed check becomes a `409 CONFLICT` whose message the "Scheda paziente" screen (`/pazienti/:id`) shows above the "Registra una dose" form.

**Key files**:
- `backend/src/main/java/com/medivax/dose/DoseService.java`: the dose checks (lot, age, interval) and the patient card
- `backend/src/main/java/com/medivax/dose/DoseController.java`: `POST /api/doses` (record a dose), `GET /api/patients/{id}/card`
- `backend/src/main/java/com/medivax/common/Ages.java`: the age in months and years used by the age checks (shared helper, see [Shared (dates, labels, layout)](shared-dates-labels-layout.md))
- `frontend/src/app/features/patients/patient-card.component.ts`: the "Scheda paziente" screen with the "Registra una dose" form and the `REGISTRA` button
- `backend/src/test/java/com/medivax/dose/DoseServiceTest.java`: tests of the dose checks

**People who know it**: Federica Gallo (VAX-5, VAX-11: dose checks and `Ages`), Tommaso Bruno (VAX-6: the Scheda paziente screen and its e2e test)

## Known issues

### VAX-21: Next dose due too early: counted from the first dose
On the "Scheda paziente" screen, the next dose under "Prossime dosi" was due too early and wrongly shown as "in ritardo", and "Registra una dose" accepted a dose before its interval. The cause was `Schedule.next` (Scadenze component). The full entry is in [Scadenze](scadenze.md#vax-21-next-dose-due-too-early-counted-from-the-first-dose).

### VAX-11: Dose refused as over age before the patient's birthday
- **Type**: bug
- **Resolved**: 2026-11-13 (Jira, Done). The fix is by Federica Gallo, commit `dbf745e` of 2026-10-19
- **Symptom**: In production, on the "Scheda paziente" screen (`/pazienti/:id`), "Registra una dose" refused a dose for a patient who was still within the vaccine's maximum age. The ticket's case was a second HPV dose (HPV is given up to 26 years) for a 26-year-old some months before the next birthday. `POST /api/doses` answered `409 CONFLICT` with `age: HPV is given up to 26 years, the patient is <N>`, where `<N>` was one year more than the patient's real age. This happened only between 1 January and the day before the patient's birthday. The ticket quotes the shown age as "26". With the check `years > maxAgeYears`, a refusal needs a computed 27, so we **assume** the quoted figure is approximate; the ticket title ("a 26-year-old is refused") matches the code.
- **Search terms**: `is given up to 26 years, the patient is`, `age: HPV is given up to`, `409 CONFLICT`, `Registra una dose`, `REGISTRA`, `Scheda paziente`, `/pazienti/:id`, `POST /api/doses`, `Registrazione dose`, `HPV`, `Papillomavirus`, `Ages.years`, `dose rifiutata per età`, `paziente fuori età`, `età sbagliata`, `l'età aumenta il primo gennaio`, `rifiutata prima del compleanno`, `dose refused age limit`, `patient too old`, `wrong age before birthday`, `age off by one year`
- **Root cause**: `Ages.years` (`backend/src/main/java/com/medivax/common/Ages.java`) subtracted only the years (`on.getYear() - birthDate.getYear()`). The age therefore went up on 1 January instead of on the birthday, so from 1 January until the birthday every patient counted as one year older. `DoseService.record`'s maximum-age check (`years > vaccine.getMaxAgeYears()`) then refused patients who were still within the limit. The code came in with `Ages.java` in VAX-5 (`f9b1125`). The minimum-age check uses `Ages.months`, which already used `Period.between`, so it was not affected. (**confirmed**: commit `dbf745e` and the comment by Federica Gallo on the ticket, 2026-11-13. That `Ages.years` has no other caller comes from reading the code: `DoseService.java` is its only caller.)
- **Fix**: `dbf745e`: `Ages.years` now returns `Period.between(birthDate, on).getYears()`, so the age goes up on the birthday. Files: `backend/src/main/java/com/medivax/common/Ages.java`, `backend/src/test/java/com/medivax/common/AgesTest.java`.
- **How to verify**: `cd backend && mvn test -Dtest=AgesTest` passes. In the app, open `/pazienti/:id` for a 26-year-old patient whose birthday is later in the year. Record an HPV dose dated before the birthday: it is accepted ("Dose … di HPV registrata il …"). The same dose dated on or after the 27th birthday is refused with `age: HPV is given up to 26 years, the patient is 27`.
- **Test**: `backend/src/test/java/com/medivax/common/AgesTest.java` (`theAgeGoesUpOnTheBirthday`)
- **Prevent recurrence**: the ticket and the commit mention no follow-up. **Assumed** (from reading the tests): `DoseServiceTest.aPatientOverTheAgeLimitIsRefused` uses a test adult whose birthday is 1 January. For that birthday, subtracting the years gives the right age, so the test could not catch this bug. A dose-level test on the day before and on the day of a birthday that isn't 1 January would cover the age-limit edge.
- **Related**: VAX-5 (Registrazione dose: lot, age and interval checks; introduced `Ages.years`, `f9b1125`)
