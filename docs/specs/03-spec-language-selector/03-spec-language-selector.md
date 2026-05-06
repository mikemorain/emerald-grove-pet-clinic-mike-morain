# 03-spec-language-selector.md

## Introduction/Overview

This feature adds a visible language selector control to the global site header, allowing users to switch the application's UI language on any page. The application already supports multiple locales via Spring's `SessionLocaleResolver` and `LocaleChangeInterceptor` (using the `?lang=xx` query parameter), but there is currently no UI control that exposes this capability to users. This spec defines the UI addition and the supporting i18n keys, tests, and validation artifacts.

## Goals

- Expose the existing locale-switching capability (`?lang=xx`) through a visible control in the global navigation header.
- Support all eight languages already configured in the application: English (`en`), German (`de`), Spanish (`es`), Persian (`fa`), Korean (`ko`), Portuguese (`pt`), Russian (`ru`), and Turkish (`tr`).
- Persist the selected language across page navigation within the same browser session (already handled by `SessionLocaleResolver`).
- Add i18n message keys for the selector itself so its label is translated in all supported languages.
- Provide a JUnit integration test verifying locale-switching behavior and a Playwright E2E test demonstrating the UI selector changes visible text.

## User Stories

- **As a clinic user**, I want to see a language selector in the site header so that I can switch the UI to my preferred language without manually editing the URL.
- **As a clinic user**, I want the language I selected to stay active as I navigate between pages so that I do not have to re-select my language on every page.
- **As a non-English speaker**, I want the navigation labels and page headings to appear in my language after I select it so that I can use the application comfortably.

## Demoable Units of Work

### Unit 1: Language Selector in Global Header

**Purpose:** Make the language selector visible and functional in the navigation bar on every page of the application.

**Functional Requirements:**
- The system shall render a language selector control inside the `<nav>` element of `src/main/resources/templates/fragments/layout.html` on every page.
- The selector shall list all eight supported locales with their native or English display names: English, Deutsch, Español, فارسی, 한국어, Português, Русский, Türkçe.
- Each language option shall produce a link (or form submission) that appends `?lang=<code>` to the current page URL, triggering `LocaleChangeInterceptor`.
- The selector shall use Thymeleaf i18n (`#{...}`) for its accessible label so it is translated.
- A new message key `language.select` (accessible label for the selector) shall be added to `messages.properties` and all seven translated property files, maintaining the invariant enforced by `I18nPropertiesSyncTest`.
- The selector control shall be implemented as an accessible `<select>` or a set of `<a>` links within a dropdown, following Bootstrap 5 patterns already used in the project.

**Proof Artifacts:**
- Screenshot: Home page (`/`) shown with the language selector visible in the header in the default English locale.
- Screenshot: Same page after switching to German (`?lang=de`), showing navigation labels and heading text in German.

### Unit 2: Session Persistence and i18n Sync

**Purpose:** Confirm the selected language persists across page navigations and that all translation files remain in sync.

**Functional Requirements:**
- The system shall retain the selected locale across navigation requests within the same browser session (fulfilled by `SessionLocaleResolver`; this unit verifies it end-to-end).
- After a user switches locale on one page, navigating to a different page shall display content in the same selected locale.
- All new message keys introduced by this feature shall be present in `messages.properties` and all seven translated property files (`messages_de.properties`, `messages_es.properties`, `messages_fa.properties`, `messages_ko.properties`, `messages_pt.properties`, `messages_ru.properties`, `messages_tr.properties`).
- The existing `I18nPropertiesSyncTest` shall continue to pass without modification.

**Proof Artifacts:**
- JUnit test result: `WebConfigurationLocaleTest` (new) passes, demonstrating `LocaleChangeInterceptor` and `SessionLocaleResolver` beans are correctly configured and that switching locale via `?lang=de` resolves German messages.
- Playwright E2E test result: `language-selector.spec.ts` (new) passes, demonstrating: (a) language selector is present on home page, (b) switching to German changes visible nav text to German equivalents, (c) navigating to `/owners/find` while in German session still shows German text.

## Non-Goals (Out of Scope)

1. **Adding new languages**: This feature will not add new locale files beyond the eight already present.
2. **Right-to-left (RTL) layout support**: Persian (`fa`) is already in the language list but RTL CSS layout changes are not in scope.
3. **User preference persistence beyond the session**: Storing the language preference in a database or cookie that outlasts the browser session is not in scope.
4. **Auto-detecting browser language**: The application will not automatically set the locale based on the browser's `Accept-Language` header.
5. **Translation completeness improvements**: This spec does not add or fix any existing translated strings beyond the new `language.select` key.

## Design Considerations

The language selector should be added to the right-hand side of the navigation bar, after the existing nav links, using Bootstrap 5 patterns already in use. Two acceptable implementations are:

- **Option A (Dropdown):** A Bootstrap `dropdown` nav item with a globe icon (`fa-globe`) and the current language label, expanding to show all language options as links.
- **Option B (Select element):** A `<select>` styled with Bootstrap classes, where each `<option>` value is the `?lang=<code>` URL and selecting triggers navigation via a small inline `onchange` handler or a form submit.

Option A (dropdown) is preferred because it does not require JavaScript for navigation and aligns with the existing nav-link pattern. The selector label (`language.select`) must use `#{language.select}` for i18n compliance, which is enforced by `I18nPropertiesSyncTest`.

## Repository Standards

- **Thymeleaf templates**: All visible text must use `#{...}` i18n message keys. No hardcoded strings in HTML (enforced by `I18nPropertiesSyncTest.checkNonInternationalizedStrings`).
- **i18n sync**: Any new message key added to `messages.properties` must also be added to all seven translated property files (enforced by `I18nPropertiesSyncTest.checkI18nPropertyFilesAreInSync`).
- **Bootstrap 5**: Use existing Bootstrap 5 classes and patterns. The layout already uses `navbar`, `navbar-nav`, `nav-item`, `nav-link`, `dropdown`.
- **TDD**: Tests must be written before production code (RED → GREEN → REFACTOR). Minimum 90% line coverage for new code.
- **Conventional commits**: Use `feat:` prefix for the feature commit.
- **Spring MVC conventions**: No new controllers are needed; locale switching is handled by the existing `LocaleChangeInterceptor`. Configuration changes belong in `WebConfiguration.java` or its test counterpart.
- **Layered architecture**: The selector is a pure presentation-layer change (Thymeleaf template + message properties). No service or repository layer changes are needed.

## Technical Considerations

- The `LocaleChangeInterceptor` in `WebConfiguration` already intercepts `?lang=xx` on every request and delegates to `SessionLocaleResolver` to store the locale in the HTTP session. No new Spring configuration is required.
- The dropdown links should use `th:href="@{__${#httpServletRequest.requestURI}__}(lang=__${langCode}__)"` or a simpler static `?lang=xx` form to trigger the interceptor. Using a relative URL with the current path ensures the user stays on the same page after switching language.
- The JUnit test should use `@WebMvcTest` with `MockMvc` to send a GET request with `?lang=de`, verify the session locale is set to German, and optionally verify a translated message key resolves correctly. Alternatively, a Spring context test against `WebConfiguration` can verify the beans are properly configured.
- The Playwright E2E test should use the existing page-object pattern under `e2e-tests/tests/pages/` and `e2e-tests/tests/features/`.
- The `I18nPropertiesSyncTest` will automatically catch any missing translation key; ensure `language.select` translations are added before the test runs.

## Security Considerations

- The `lang` parameter is handled entirely by `LocaleChangeInterceptor`, which only sets a `Locale` in the session. There is no user-supplied data rendered unsanitized.
- No authentication or authorization requirements are introduced.
- No API keys, tokens, or credentials are involved.
- No sensitive data is stored or exposed by this feature.

## Success Metrics

1. **Selector visibility**: The language selector is present in the `<nav>` element on every page (home, owners, vets, error) as verified by the Playwright E2E test.
2. **Locale switching works**: Selecting a language from the selector changes visible UI text (navigation labels and/or page headings) to the selected language, demonstrated by screenshots and the E2E test.
3. **Session persistence**: The selected language persists when navigating from one page to another within the same browser session, verified by the E2E test.
4. **All tests pass**: `./mvnw test` passes including `I18nPropertiesSyncTest`, the new `WebConfigurationLocaleTest`, and the existing Playwright suite after adding `language-selector.spec.ts`.
5. **Coverage**: New Java code (if any) achieves at least 90% line coverage.

## Open Questions

No open questions at this time. The existing locale infrastructure is fully in place; this feature is a pure UI exposure of that infrastructure.
