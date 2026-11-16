# Shared (dates, labels, layout)

Code: `backend/src/main/java/com/medivax/common`

Helpers that the screens and services share. On the backend, `Ages` computes a patient's age in whole months and whole years on a given day and writes dates the Italian way (`dd/MM/yyyy`) in messages. The exception classes and `GlobalExceptionHandler` turn failed checks into `ApiError` responses (`400 VALIDATION_ERROR`, `404 NOT_FOUND`, `409 CONFLICT`). On the frontend, `shared/utils` formats calendar days in the local time zone and turns backend values into Italian labels, and `core/layout` holds the header and side navigation.

**Key files**:
- `backend/src/main/java/com/medivax/common/Ages.java`: age in months (`months`) and years (`years`) on a given day, and Italian date format (`italian`)
- `backend/src/main/java/com/medivax/common/GlobalExceptionHandler.java`: maps the exceptions to `ApiError` responses
- `frontend/src/app/shared/utils/dates.ts`: local calendar days (`today`, `formatDate`, `addDays`) and the Monday-to-Sunday week of a day (`weekOf`, used by Scadenze)
- `frontend/src/app/shared/utils/labels.ts`: Italian labels (sex, ages, age ranges, intervals)
- `frontend/src/app/core/layout/header.component.ts`, `frontend/src/app/core/layout/sidenav.component.ts`: page layout
- `backend/src/test/java/com/medivax/common/AgesTest.java`: tests of `Ages`

**People who know it**: Federica Gallo (VAX-5, VAX-11: `Ages`), Tommaso Bruno (VAX-3, VAX-7, VAX-9: frontend `shared/utils`), Bojan Mijatović (VAX-1: skeleton, error handling)

## Known issues

### VAX-19: Scadenze shows the following week on a Sunday
`weekOf()` in `frontend/src/app/shared/utils/dates.ts` used `getDay() - 1` (VAX-18, `ad0251f`), which is -1 on Sunday and jumped to the next week (fixed in `57411f4`). The full entry is in [scadenze.md](scadenze.md#vax-19-scadenze-shows-the-following-week-on-a-sunday).

### VAX-11: Dose refused as over age before the patient's birthday
`Ages.years` counted the age up on 1 January instead of on the birthday (fixed in `dbf745e`). The full entry is in [scheda-e-dosi.md](scheda-e-dosi.md#vax-11-dose-refused-as-over-age-before-the-patients-birthday).
