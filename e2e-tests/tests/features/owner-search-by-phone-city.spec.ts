import * as path from 'path';

import { test, expect } from '@fixtures/base-test';

import { OwnerPage } from '@pages/owner-page';
import { createOwner } from '@utils/data-factory';

const PROOFS_DIR = path.resolve(
  __dirname,
  '../../../docs/specs/03-spec-owner-search-by-phone-city/03-proofs',
);

test.describe('Owner Search by Phone and City', () => {
  test('creates an owner then finds them by telephone', async ({ page }, testInfo) => {
    const ownerPage = new OwnerPage(page);
    const owner = createOwner({ city: 'PhoneSearchCity' });

    // Create owner
    await ownerPage.openFindOwners();
    await ownerPage.clickAddOwner();
    await ownerPage.fillOwnerForm(owner);
    await ownerPage.submitOwnerForm();
    await expect(page.getByRole('heading', { name: /Owner Information/i })).toBeVisible();

    // Search by telephone
    await ownerPage.openFindOwners();
    await ownerPage.searchByTelephone(owner.telephone);

    // Should redirect to owner detail (single result) or show in table
    const isDetail = await page.getByRole('heading', { name: /Owner Information/i }).isVisible();
    const isTable = await ownerPage.ownersTable().isVisible();
    expect(isDetail || isTable).toBe(true);

    if (isTable) {
      await expect(ownerPage.ownersTable()).toContainText(owner.telephone);
    }

    await page.screenshot({
      path: path.join(PROOFS_DIR, 'find-by-telephone-results.png'),
      fullPage: true,
    });

    // Store artifact for test report
    await testInfo.attach('find-by-telephone-results', {
      path: path.join(PROOFS_DIR, 'find-by-telephone-results.png'),
      contentType: 'image/png',
    });
  });

  test('creates an owner then finds them by city', async ({ page }, testInfo) => {
    const ownerPage = new OwnerPage(page);
    const uniqueCity = `CitySearch${Date.now()}`;
    const owner = createOwner({ city: uniqueCity });

    // Create owner
    await ownerPage.openFindOwners();
    await ownerPage.clickAddOwner();
    await ownerPage.fillOwnerForm(owner);
    await ownerPage.submitOwnerForm();
    await expect(page.getByRole('heading', { name: /Owner Information/i })).toBeVisible();

    // Search by city
    await ownerPage.openFindOwners();
    await ownerPage.searchByCity(uniqueCity);

    // Should find at least one result
    const isDetail = await page.getByRole('heading', { name: /Owner Information/i }).isVisible();
    const isTable = await ownerPage.ownersTable().isVisible();
    expect(isDetail || isTable).toBe(true);

    if (isTable) {
      await expect(ownerPage.ownersTable()).toContainText(uniqueCity);
    }

    await page.screenshot({
      path: path.join(PROOFS_DIR, 'find-by-city-results.png'),
      fullPage: true,
    });

    await testInfo.attach('find-by-city-results', {
      path: path.join(PROOFS_DIR, 'find-by-city-results.png'),
      contentType: 'image/png',
    });
  });

  test('shows validation error for invalid telephone on search form', async ({ page }, testInfo) => {
    const ownerPage = new OwnerPage(page);

    await ownerPage.openFindOwners();
    await ownerPage.fillSearchTelephone('123');
    await page.getByRole('button', { name: /Find Owner/i }).click();

    await expect(page.getByText(/Telephone must be a 10-digit number/i)).toBeVisible();

    await page.screenshot({
      path: path.join(PROOFS_DIR, 'telephone-validation-error.png'),
      fullPage: true,
    });

    await testInfo.attach('telephone-validation-error', {
      path: path.join(PROOFS_DIR, 'telephone-validation-error.png'),
      contentType: 'image/png',
    });
  });
});
