import { test, expect } from '@fixtures/base-test';

import { OwnerPage } from '@pages/owner-page';
import { createOwner } from '@utils/data-factory';

test.describe('Owner Duplicate Prevention', () => {
  test('shows error message when creating an owner with the same name and telephone', async ({
    page
  }, testInfo) => {
    const ownerPage = new OwnerPage(page);
    const owner = createOwner();

    // First submission: create the owner successfully
    await ownerPage.openFindOwners();
    await ownerPage.clickAddOwner();
    await ownerPage.fillOwnerForm(owner);
    await ownerPage.submitOwnerForm();

    // Confirm the owner was created (redirected to owner detail page)
    await expect(page.getByRole('heading', { name: /Owner Information/i })).toBeVisible();

    // Second submission: attempt to create the exact same owner
    await page.goto('/owners/new');
    await ownerPage.fillOwnerForm(owner);
    await ownerPage.submitOwnerForm();

    // Assert: form is still visible (no redirect) and the duplicate error message appears
    await expect(
      page.getByText('An owner with this name and telephone number already exists.')
    ).toBeVisible();

    await page.screenshot({ path: testInfo.outputPath('owner-duplicate-error.png'), fullPage: true });
  });
});
