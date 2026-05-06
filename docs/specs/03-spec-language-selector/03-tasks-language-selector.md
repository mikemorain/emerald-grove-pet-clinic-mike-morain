# 03-tasks-language-selector.md

## Relevant Files

| File | Why It Is Relevant |
| --- | --- |
| `src/main/resources/messages/messages.properties` | Base i18n properties file; new `language.select` key must be added here. |
| `src/main/resources/messages/messages_de.properties` | German translation; must receive `language.select` translation. |
| `src/main/resources/messages/messages_es.properties` | Spanish translation; must receive `language.select` translation. |
| `src/main/resources/messages/messages_fa.properties` | Persian translation; must receive `language.select` translation. |
| `src/main/resources/messages/messages_ko.properties` | Korean translation; must receive `language.select` translation. |
| `src/main/resources/messages/messages_pt.properties` | Portuguese translation; must receive `language.select` translation. |
| `src/main/resources/messages/messages_ru.properties` | Russian translation; must receive `language.select` translation. |
| `src/main/resources/messages/messages_tr.properties` | Turkish translation; must receive `language.select` translation. |
| `src/main/resources/templates/fragments/layout.html` | Global Thymeleaf layout containing the `<nav>` element; language selector dropdown added here. |
| `src/main/java/org/springframework/samples/petclinic/system/WebConfiguration.java` | Existing locale config (SessionLocaleResolver + LocaleChangeInterceptor); no changes needed but tested. |
| `src/test/java/org/springframework/samples/petclinic/system/WebConfigurationLocaleTest.java` | New JUnit test (to be created) for locale-switching beans and `?lang=de` behavior. |
| `src/test/java/org/springframework/samples/petclinic/system/I18nPropertiesSyncTest.java` | Existing sync test; must continue to pass after new keys are added. |
| `e2e-tests/tests/features/language-selector.spec.ts` | New Playwright E2E spec (to be created) for language selector visibility and locale switching. |
| `e2e-tests/tests/pages/base-page.ts` | Base page object; may need a `languageSelector()` helper method added. |
| `docs/specs/03-spec-language-selector/proofs/` | Directory for screenshot proof artifacts (English and German views). |

### Notes

- Unit tests are placed in the same package as the class under test (e.g., `system` package).
- Run Java tests with `./mvnw test` or a targeted `./mvnw test -Dtest=WebConfigurationLocaleTest`.
- Run Playwright tests from the `e2e-tests/` directory with `npm test`.
- Follow Arrange-Act-Assert pattern for all JUnit tests.
- All visible text in Thymeleaf templates must use `#{...}` i18n keys (enforced by `I18nPropertiesSyncTest`).
- The pre-commit hook runs `./mvnw test` — all Java tests must pass before any commit.

## Tasks

### [ ] 1.0 Add i18n message keys for the language selector to all property files

#### 1.0 Proof Artifact(s)

- Test: `./mvnw test -Dtest=I18nPropertiesSyncTest` passes (GREEN) — demonstrates all property files remain in sync with the new `language.select` key present in every language file.
- CLI: `grep "language.select" src/main/resources/messages/messages*.properties` returns a match in all 8 files — demonstrates the key is present in every translation file.

#### 1.0 Tasks

- [ ] 1.1 Add `language.select=Select language` to `src/main/resources/messages/messages.properties`.
- [ ] 1.2 Add `language.select=Sprache auswählen` to `src/main/resources/messages/messages_de.properties`.
- [ ] 1.3 Add `language.select=Seleccionar idioma` to `src/main/resources/messages/messages_es.properties`.
- [ ] 1.4 Add `language.select=انتخاب زبان` to `src/main/resources/messages/messages_fa.properties`.
- [ ] 1.5 Add `language.select=언어 선택` to `src/main/resources/messages/messages_ko.properties`.
- [ ] 1.6 Add `language.select=Selecionar idioma` to `src/main/resources/messages/messages_pt.properties`.
- [ ] 1.7 Add `language.select=Выбрать язык` to `src/main/resources/messages/messages_ru.properties`.
- [ ] 1.8 Add `language.select=Dil seç` to `src/main/resources/messages/messages_tr.properties`.
- [ ] 1.9 Run `./mvnw test -Dtest=I18nPropertiesSyncTest` and confirm the test passes (GREEN).

### [ ] 2.0 Add language selector dropdown to the global navigation header (Thymeleaf template)

#### 2.0 Proof Artifact(s)

- Screenshot: `docs/specs/03-spec-language-selector/proofs/screenshot-header-en.png` — home page (`/`) in English showing the language selector visible in the navbar — demonstrates the selector is present in the header on all pages.
- Screenshot: `docs/specs/03-spec-language-selector/proofs/screenshot-header-de.png` — home page after switching to German (`?lang=de`) showing navigation labels and heading in German — demonstrates the selector triggers locale change and visible text updates.

#### 2.0 Tasks

- [ ] 2.1 Open `src/main/resources/templates/fragments/layout.html` and locate the `<ul class="nav navbar-nav ms-auto">` block that contains the existing nav items (Home, Find Owners, Veterinarians, Error).
- [ ] 2.2 After the last existing `<li>` item in that `<ul>`, add a new `<li class="nav-item dropdown">` element that contains a Bootstrap 5 dropdown toggle (using `data-bs-toggle="dropdown"`) with a globe icon (`fa fa-globe`) and the label `th:text="#{language.select}"`.
- [ ] 2.3 Inside the dropdown, add a `<ul class="dropdown-menu dropdown-menu-end">` containing one `<li>` per language: English (`en`), Deutsch (`de`), Español (`es`), فارسی (`fa`), 한국어 (`ko`), Português (`pt`), Русский (`ru`), Türkçe (`tr`). Each item is an `<a class="dropdown-item" th:href="@{/(lang=__${langCode}__)}"` element (use a `th:each` loop over a list of lang codes, or list all eight items explicitly for clarity).
- [ ] 2.4 Ensure no hardcoded visible text appears in the dropdown items themselves — use either i18n keys (e.g., `#{language.en}`) or native/display names via `th:text` with a Thymeleaf inline expression. If native names are used as literals (not inside `>...<` text nodes), they are safe from the `I18nPropertiesSyncTest` regex. Confirm with the test.
- [ ] 2.5 Run `./mvnw test -Dtest=I18nPropertiesSyncTest` to verify the new template does not introduce hardcoded string violations.
- [ ] 2.6 Start the application (`./mvnw spring-boot:run`) and manually capture screenshots of the English and German views. Save them to `docs/specs/03-spec-language-selector/proofs/screenshot-header-en.png` and `docs/specs/03-spec-language-selector/proofs/screenshot-header-de.png`.

### [ ] 3.0 Write JUnit integration test for locale-switching configuration

#### 3.0 Proof Artifact(s)

- Test: `./mvnw test -Dtest=WebConfigurationLocaleTest` passes (GREEN) — demonstrates `LocaleChangeInterceptor` and `SessionLocaleResolver` are configured correctly and that a `?lang=de` request resolves to a German locale.
- CLI: `./mvnw test` exits 0 with no failures — demonstrates the new test integrates cleanly with the full test suite.

#### 3.0 Tasks

- [ ] 3.1 **RED phase**: Create `src/test/java/org/springframework/samples/petclinic/system/WebConfigurationLocaleTest.java`. Write a `@SpringBootTest` (or `@WebMvcTest`-based) test class with the following failing test methods:
  - `localeResolverBeanIsSessionBased()` — asserts the `localeResolver` bean is an instance of `SessionLocaleResolver`.
  - `localeChangeInterceptorUsesLangParam()` — asserts the `localeChangeInterceptor` bean uses param name `"lang"`.
  - `requestWithLangParamSetsGermanLocale()` — uses `MockMvc` to GET `/?lang=de`, then verifies the session locale is `Locale.GERMAN`.
  - `selectedLocalePersistsToNextRequest()` — uses `MockMvc` with a shared session: first GET `/?lang=de` to set locale, then GET `/` without the param and verify the response is still in German (e.g., the title or a translated string resolves in German).
  - Run `./mvnw test -Dtest=WebConfigurationLocaleTest` and confirm RED (compile error or test failure because classes don't exist yet — expected).
- [ ] 3.2 **GREEN phase**: Add any minimal supporting configuration needed to make the test compile and pass. `WebConfiguration` already provides all required beans, so no production code changes should be needed; only the test class setup. If `@WebMvcTest` is used, include `WebConfiguration.class` in the `@Import` annotation. Run `./mvnw test -Dtest=WebConfigurationLocaleTest` and confirm GREEN.
- [ ] 3.3 **REFACTOR phase**: Review the test for clarity, add `@DisplayName` annotations, and ensure Arrange-Act-Assert structure is explicit. Run `./mvnw test -Dtest=WebConfigurationLocaleTest` again to confirm still GREEN.
- [ ] 3.4 Run `./mvnw test` (full suite) to confirm no regressions. Confirm exit code 0.

### [ ] 4.0 Write Playwright E2E test verifying language selector switches locale and persists across navigation

#### 4.0 Proof Artifact(s)

- Test: `cd e2e-tests && npm test -- --grep "Language Selector"` passes — demonstrates the selector is visible on the home page, switching to German changes visible nav text to German equivalents, and navigating to `/owners/find` while in German session still shows German text.
- CLI: `cd e2e-tests && npm test` exits 0 (all tests pass) — demonstrates the new spec integrates without breaking the existing Playwright suite.

#### 4.0 Tasks

- [ ] 4.1 **RED phase**: Create `e2e-tests/tests/features/language-selector.spec.ts`. Write the following failing test cases (the selector does not exist yet in the UI):
  - `"Language Selector - is visible in the navbar on the home page"` — navigates to `/`, asserts an element matching `nav.navbar [data-testid="language-selector"]` (or `role="combobox"` / dropdown toggle) is visible.
  - `"Language Selector - switching to German updates visible nav text"` — navigates to `/?lang=de`, asserts the Home nav link text is `"Startseite"` (German for "Home").
  - `"Language Selector - selected language persists when navigating to another page"` — navigates to `/?lang=de`, then navigates to `/owners/find`, asserts the Find Owners heading contains the German text `"Besitzer suchen"`.
  - Run `cd e2e-tests && npm test -- --grep "Language Selector"` and confirm RED (tests fail because selector does not exist yet).
- [ ] 4.2 Add a `languageSelector()` locator method to `e2e-tests/tests/pages/base-page.ts` that returns `this.page.locator('nav.navbar').getByTestId('language-selector')` (or a suitable selector matching the markup added in task 2.0).
- [ ] 4.3 Add a `data-testid="language-selector"` attribute to the dropdown toggle element in `src/main/resources/templates/fragments/layout.html` (added in task 2.0) to make the Playwright selector stable and unambiguous.
- [ ] 4.4 **GREEN phase**: With the Thymeleaf template changes from task 2.0 in place, run `cd e2e-tests && npm test -- --grep "Language Selector"` against a running application and confirm GREEN.
- [ ] 4.5 **REFACTOR phase**: Review the E2E test for clarity and resilience (avoid flaky timing issues; use `await expect(...).toBeVisible()` patterns consistent with existing specs). Run `cd e2e-tests && npm test` (full suite) and confirm exit code 0.
