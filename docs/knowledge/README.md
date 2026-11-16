# Knowledge base

Known problems of MediVax, their root cause and their fix, recorded when a Jira ticket is resolved. One file per component; inside each file, the newest entries come first under "Known issues". Search these files for the error text, the screen or its route before opening a new investigation.

## Components

| Component | Description |
|---|---|
| [Pazienti](pazienti.md) | Patient registry and search by surname or fiscal code (`/api/patients`, the "Pazienti" screen `/pazienti`) |
| [Scadenze](scadenze.md) | Next doses due and the weekly call list of the doses due Monday to Sunday (`/api/due`, the "Scadenze" screen `/scadenze`) |
| [Scheda e dosi](scheda-e-dosi.md) | Recording a dose (lot, age and interval checks) and the patient's vaccination card (`/pazienti/:id`) |
| [Shared (dates, labels, layout)](shared-dates-labels-layout.md) | Shared helpers: ages and Italian dates, API error responses, frontend date and label utils, layout |

## Documented tickets

| Ticket | Title | Component | Date |
|---|---|---|---|
| VAX-21 | Next dose due too early: counted from the first dose | [Scadenze](scadenze.md#vax-21-next-dose-due-too-early-counted-from-the-first-dose) (reference in [Scheda e dosi](scheda-e-dosi.md)) | 2026-11-16 |
| VAX-19 | Scadenze shows the following week on a Sunday | [Scadenze](scadenze.md#vax-19-scadenze-shows-the-following-week-on-a-sunday) (reference in [Shared](shared-dates-labels-layout.md)) | 2026-11-16 |
| VAX-17 | Doses due on Sunday missing from the Scadenze week again | [Scadenze](scadenze.md#vax-17-doses-due-on-sunday-missing-from-the-scadenze-week-again) | 2026-11-16 |
| VAX-16 | Dose refused for a patient exactly at the maximum age | [Scheda e dosi](scheda-e-dosi.md#vax-16-dose-refused-for-a-patient-exactly-at-the-maximum-age) | 2026-11-16 |
| VAX-13 | Doses due on Sunday missing from the Scadenze week | [Scadenze](scadenze.md#vax-13-doses-due-on-sunday-missing-from-the-scadenze-week) | 2026-11-13 |
| VAX-11 | Dose refused as over age before the patient's birthday | [Scheda e dosi](scheda-e-dosi.md#vax-11-dose-refused-as-over-age-before-the-patients-birthday) (reference in [Shared](shared-dates-labels-layout.md)) | 2026-11-13 |
| VAX-10 | Lower-case search ("rossi") does not find Rossi | [Pazienti](pazienti.md#vax-10-lower-case-search-rossi-does-not-find-rossi) | 2026-11-13 |
