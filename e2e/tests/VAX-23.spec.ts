import { expect, test } from '@playwright/test';
import { evidence } from '../support/evidence';
import { mockApi } from '../support/mock-api';
import { openCard } from '../support/vax';

// VAX-23: on the Scheda paziente, the next-doses table must label the yearly influenza booster "Richiamo"
// (as Scadenze does), not "Dose 2", which makes nurses think a second dose of the series is missing.
// Ferrara Iolanda (id 27) completed the single-dose influenza series on 15/11/2025, so her next INFL dose
// is the yearly booster, due 15/11/2026. She also has a real second dose of the HZV series due, which must
// keep its "Dose 2" label.
test('VAX-23: the influenza booster in the next doses of the card is labelled "Richiamo", a dose of the series "Dose N"', async ({ page }) => {
  const api = await mockApi(page);

  await openCard(page, 27);
  await expect(page.locator('#patient-name')).toHaveText('Ferrara Iolanda');
  await expect(page.locator('#next-table')).toBeVisible();

  const influenza = page.locator('#next-table tr[data-vaccine="INFL"]');
  const zoster = page.locator('#next-table tr[data-vaccine="HZV"]');
  await expect(influenza).toContainText('Antinfluenzale stagionale');
  await expect(influenza).toContainText('15/11/2026');
  await expect(zoster).toBeVisible();

  await evidence(page, 'VAX-23', api);

  // The dose column (2nd cell) of the influenza booster.
  await expect(influenza.locator('td').nth(1)).toHaveText('Richiamo');
  // A dose of an unfinished series still shows its number.
  await expect(zoster.locator('td').nth(1)).toHaveText('Dose 2');
});
