import { test, expect } from '@fixtures/base-test';

test.describe('Language Selector', () => {
  test('is visible in the navbar on the home page', async ({ page }) => {
    // Arrange + Act
    await page.goto('/');

    // Assert – the dropdown toggle with data-testid is visible in the navbar
    const languageSelector = page.locator('nav.navbar').getByTestId('language-selector');
    await expect(languageSelector).toBeVisible();
  });

  test('switching to German updates visible nav text', async ({ page }) => {
    // Arrange + Act – navigate with lang param to switch locale
    await page.goto('/?lang=de');

    // Assert – Home nav link shows German text
    const homeLink = page.locator('nav.navbar').getByRole('link', { name: 'Startseite' });
    await expect(homeLink).toBeVisible();
  });

  test('selected language persists when navigating to another page', async ({ page }) => {
    // Arrange – set locale to German
    await page.goto('/?lang=de');

    // Act – navigate to find owners page without lang param
    await page.goto('/owners/find');

    // Assert – the Find Owners heading is in German
    await expect(page.getByRole('heading', { name: /Besitzer suchen/i })).toBeVisible();
  });
});
