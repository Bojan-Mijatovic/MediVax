import { expect, test } from '@playwright/test';
import { evidence } from '../support/evidence';
import { mockApi } from '../support/mock-api';
import { patientRow, searchPatient } from '../support/vax';

// VAX-31: the header line of the Scheda paziente must show the sex as a word ("Femmina" / "Maschio"),
// as the search list does, not the raw code "F" / "M". De Luca Laura (id 8, DLCLRA26D68F205F) is female.
test('VAX-31: the Scheda paziente header shows "Femmina" for a female patient, as the search list does', async ({ page }) => {
  const api = await mockApi(page);

  // Pazienti: the search list shows the sex as a word.
  await searchPatient(page, 'De Luca');
  const row = patientRow(page, 8);
  await expect(row).toContainText('De Luca Laura');
  await expect(row).toContainText('Femmina');

  // Open her card from the list.
  await row.getByRole('link', { name: 'De Luca Laura' }).click();
  await expect(page).toHaveURL(/\/pazienti\/8$/);
  await expect(page.locator('#patient-name')).toHaveText('De Luca Laura');
  const details = page.locator('#patient-details');
  await expect(details).toContainText('nato/a il 28/04/2026');

  await evidence(page, 'VAX-31', api);

  await expect(details).toContainText('DLCLRA26D68F205F · Femmina · nato/a il 28/04/2026');
});
