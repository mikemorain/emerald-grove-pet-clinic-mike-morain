import { test, expect } from '@fixtures/base-test';
import { VetPage } from '@pages/vet-page';

/**
 * E2E tests for the Vet Directory specialty filter feature.
 *
 * Seed data (H2 default):
 *   - Total vets: 6
 *   - radiology: Helen Leary, Henry Stevens (2 vets)
 *   - surgery:   Linda Douglas, Rafael Ortega (2 vets)
 *   - dentistry: Linda Douglas (1 vet)
 *   - no specialty: James Carter, Sharon Jenkins (2 vets)
 */
test.describe('Vet Specialty Filter', () => {
  test('shows only matching vets when filtering by specialty', async ({ page }, testInfo) => {
    const vetPage = new VetPage(page);
    await vetPage.open();

    // Filter by radiology
    await vetPage.filterBySpecialty('radiology');

    // Filter control should still be visible and show radiology selected
    await expect(vetPage.specialtyFilterSelect()).toBeVisible();
    await expect(vetPage.specialtyFilterSelect()).toHaveValue('radiology');

    // Table rows should only contain radiology vets
    const rows = vetPage.vetsTable().locator('tbody tr');
    const rowCount = await rows.count();
    expect(rowCount, 'Expected 2 radiology vets from seed data').toBe(2);

    // Every specialty cell should mention radiology
    for (let i = 0; i < rowCount; i++) {
      const specialtyCell = rows.nth(i).locator('td').nth(1);
      await expect(specialtyCell).toContainText(/radiology/i);
    }

    await page.screenshot({
      path: testInfo.outputPath('after-radiology-filter.png'),
      fullPage: true,
    });
  });

  test('shows only vets with no specialty when filtering by None', async ({ page }) => {
    const vetPage = new VetPage(page);
    await vetPage.open();

    await vetPage.filterBySpecialty('none');

    await expect(vetPage.specialtyFilterSelect()).toHaveValue('none');

    const rows = vetPage.vetsTable().locator('tbody tr');
    const rowCount = await rows.count();
    expect(rowCount, 'Expected 2 vets with no specialty from seed data').toBe(2);

    // Every specialty cell should show "none"
    for (let i = 0; i < rowCount; i++) {
      const specialtyCell = rows.nth(i).locator('td').nth(1);
      await expect(specialtyCell).toContainText(/none/i);
    }
  });

  test('shows all vets when selecting All after a specialty filter', async ({ page }) => {
    const vetPage = new VetPage(page);
    await vetPage.open();

    // First apply a specialty filter
    await vetPage.filterBySpecialty('radiology');
    const filteredRows = vetPage.vetsTable().locator('tbody tr');
    expect(await filteredRows.count()).toBe(2);

    // Then reset to All
    await vetPage.filterBySpecialty('all');

    await expect(vetPage.specialtyFilterSelect()).toHaveValue('all');

    // All 6 seeded vets should be visible (page size is 5, so first page shows 5)
    const allRows = vetPage.vetsTable().locator('tbody tr');
    const allCount = await allRows.count();
    expect(allCount, 'Expected at least 5 vets on first page when showing all').toBeGreaterThanOrEqual(5);
  });
});
