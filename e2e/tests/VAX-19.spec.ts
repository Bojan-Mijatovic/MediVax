import { expect, test } from '@playwright/test';
import { evidence } from '../support/evidence';
import { mockApi } from '../support/mock-api';
import { dueWeekOf } from '../support/vax';

// VAX-19: in Scadenze, a Sunday must show the week that ends on that Sunday (Monday to Sunday),
// not the following week. Ferrara Iolanda (id 27) had the influenza dose on 15/11/2025, so her
// yearly booster is due on Sunday 15/11/2026 and must be in that week's call list.
test('VAX-19: on a Sunday Scadenze shows the week ending that Sunday, with the doses due on it', async ({ page }) => {
  const api = await mockApi(page);
  let dueAnswered = 0;
  page.on('requestfinished', (r) => {
    if (/\/api\/due(\?|$)/.test(r.url())) dueAnswered++;
  });

  await dueWeekOf(page, '2026-11-15'); // Sunday

  // The page loads today's week first, then the week of the chosen day: wait for that second list.
  await expect.poll(() => dueAnswered).toBeGreaterThanOrEqual(2);
  await expect(page.locator('#due-table, #no-due')).toBeVisible();

  await evidence(page, 'VAX-19', api);

  await expect(page.locator('#due-range')).toHaveText('Dal 09/11/2026 al 15/11/2026');
  expect(api.dueRequests.at(-1)).toEqual({ from: '2026-11-09', to: '2026-11-15' });
  const ferrara = page.locator('#due-table tr[data-patient-id="27"]');
  await expect(ferrara).toContainText('Ferrara Iolanda');
  await expect(ferrara).toContainText('15/11/2026');
  await expect(ferrara).toContainText('Antinfluenzale stagionale');
  await expect(ferrara).toContainText('Richiamo');
});
