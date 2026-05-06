import type { Locator, Page } from '@playwright/test';

import { BasePage } from './base-page';

export class VetPage extends BasePage {
  constructor(page: Page) {
    super(page);
  }

  heading(): Locator {
    return this.page.getByRole('heading', { name: /Veterinarians/i });
  }

  vetsTable(): Locator {
    return this.page.locator('table#vets');
  }

  /** The specialty filter <select> element. */
  specialtyFilterSelect(): Locator {
    return this.page.locator('select#specialtySelect');
  }

  /**
   * Selects the given specialty value in the filter dropdown and submits the form.
   * @param specialty "all", "none", or a specialty name such as "radiology"
   */
  async filterBySpecialty(specialty: string): Promise<void> {
    await this.specialtyFilterSelect().selectOption({ value: specialty });
    await this.page.getByRole('button', { name: /apply/i }).click();
    await this.page.waitForLoadState('domcontentloaded');
  }

  async open(): Promise<void> {
    await this.goto('/vets.html');
    await this.heading().waitFor();
  }
}
