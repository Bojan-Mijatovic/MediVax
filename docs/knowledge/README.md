# Knowledge base

Known problems in MediVax, with their root cause and fix, one file per component. Each entry records a resolved Jira ticket: what users saw, the words to search for, why it happened, which commit fixed it, and the test that guards it. Look here first when a new ticket comes in. Search the error text, the screen route or the field label.

## Components

| Component | What it covers |
|---|---|
| [Scheda e dosi](scheda-e-dosi.md) | Recording a dose (lot, age and interval checks) and the patient's vaccination card (`/pazienti/:id`) |
| [Shared (dates, labels, layout)](shared-dates-labels-layout.md) | Shared helpers: ages and Italian dates, API error responses, frontend date and label utils, layout |

## Documented tickets

| Ticket | Title | Component | Date |
|---|---|---|---|
| VAX-11 | Dose refused as over age before the patient's birthday | [Scheda e dosi](scheda-e-dosi.md#vax-11-dose-refused-as-over-age-before-the-patients-birthday) (reference in [Shared](shared-dates-labels-layout.md)) | 2026-11-13 |
