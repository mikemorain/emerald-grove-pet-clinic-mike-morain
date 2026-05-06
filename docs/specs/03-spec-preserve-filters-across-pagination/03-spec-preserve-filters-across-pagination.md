# 03-spec-preserve-filters-across-pagination.md

## Introduction/Overview

When a user searches the Owners list by last name and the results span multiple
pages, clicking a pagination link (first, previous, page number, next, last)
currently drops the active filter and reloads all owners. This spec covers
the changes required so that every pagination link carries the current search
parameters forward, keeping the filter active while the user pages through
results.

## Goals

- Pagination links on the Owners list always include the active `lastName`
  query parameter so the filter is not lost when the user navigates between
  pages.
- The controller exposes the current filter value to the view so the template
  can embed it in pagination URLs.
- `OwnerControllerTests` asserts the new model attribute is present and that
  a filtered paginated request returns the correct view.
- A Playwright E2E spec file documents the full user journey (apply filter →
  paginate → verify filter still active) for CI execution.
- No existing functionality is broken; all current tests continue to pass.

## User Stories

**As an owner search user**, I want pagination links to preserve my last-name
filter so that I can page through search results without losing the active
filter and having to re-enter it on every page.

**As a clinic receptionist**, I want the active search term to remain visible
and functional while I page through owners so that I always know which filter
is applied and can continue browsing the correct result set.

**As a developer**, I want the controller to pass the current filter value to
the view model so that the Thymeleaf template can build correct paginated URLs
without duplicating controller logic.

## Demoable Units of Work

### Unit 1: Controller exposes lastName filter in pagination model

**Purpose:** The `OwnerController.processFindForm` handler adds the active
`lastName` value to the model so the view layer can reference it when building
pagination links.

**Functional Requirements:**

- The system shall add a `lastName` model attribute containing the current
  search term to the model whenever the owners list view is rendered.
- The system shall add this attribute even when `lastName` is an empty string
  (the "show all" case).
- The system shall not alter any existing model attributes (`currentPage`,
  `totalPages`, `totalItems`, `listOwners`).

**Proof Artifacts:**

- Test: `OwnerControllerTests.testProcessFindFormWithFilterExposesPaginationLastName`
  passes — asserts `model().attribute("lastName", "Franklin")` when searching
  with `lastName=Franklin`.
- Test: `OwnerControllerTests.testProcessFindFormSuccess` still passes
  (regression guard — all-owners case).

### Unit 2: Thymeleaf template appends filter to pagination URLs

**Purpose:** Every pagination link in `ownersList.html` includes the active
`lastName` parameter so the filter is preserved across page navigation.

**Functional Requirements:**

- The system shall append `&lastName=${lastName}` (URL-encoded) to every
  `th:href` in the pagination control — page numbers, first, previous, next,
  and last links.
- The system shall produce correct links when `lastName` is an empty string
  (links degrade gracefully to `/owners?page=N`).
- The system shall not introduce duplicate `lastName` parameters or malformed
  URLs.

**Proof Artifacts:**

- Test: `OwnerControllerTests.testPaginationLinksIncludeLastNameFilter` passes
  — performs a filtered request with two result pages mocked, renders the
  response HTML, and asserts the page-2 link `href` contains `lastName=Franklin`.
- The rendered HTML of the owners list page contains pagination anchors whose
  `href` attributes include the active `lastName` value.

### Unit 3: Playwright E2E spec validates filter persistence end-to-end

**Purpose:** A browser-level test documents and guards the complete user
journey: search by last name → results span multiple pages → click next →
verify filter is still active (correct URL and results still filtered).

**Functional Requirements:**

- The E2E spec file shall be written to `e2e-tests/tests/features/pagination-filter.spec.ts`.
- The spec shall navigate to the owners search form, enter a last name that
  returns multiple pages of results, click a pagination link, and assert that
  the resulting URL still contains the `lastName` query parameter.
- The spec shall assert the owners table is visible after pagination.
- The spec shall NOT be executed during the agent run; CI is responsible for
  execution.

**Proof Artifacts:**

- File: `e2e-tests/tests/features/pagination-filter.spec.ts` exists and
  contains at least one `test(...)` block covering the filter-persistence
  journey, demonstrating the spec is written and ready for CI.

## Non-Goals (Out of Scope)

1. **Telephone and city filter parameters**: The current controller only
   accepts `lastName` as a search field. Preserving additional fields
   (telephone, city) is out of scope unless those fields already exist in the
   controller signature.
2. **Vet list pagination**: The Vets list does not have user-driven filtering;
   extending filter persistence there is out of scope for this spec.
3. **Client-side / JavaScript pagination**: No JavaScript changes are planned;
   this is a server-rendered Thymeleaf solution only.
4. **Persistent filter state (cookies / session)**: Filter parameters are
   carried only via query string; no server-side session storage is introduced.
5. **New search fields**: Adding telephone, city, or other filter fields to
   the owner search form is out of scope.

## Design Considerations

Pagination links currently use Thymeleaf literal substitution:

```html
th:href="@{'/owners?page=' + ${i}}"
```

The updated links append the active filter:

```html
th:href="@{'/owners?page=' + ${i} + '&lastName=' + ${lastName}}"
```

This pattern is consistent with the existing Thymeleaf URL construction style
in the template and requires no new JavaScript or CSS.

The `lastName` model attribute must be HTML-safe; Thymeleaf performs automatic
encoding in `th:href` attribute expressions when using `@{...}` syntax, so no
additional escaping is needed.

## Repository Standards

- **TDD**: Tests are written before production code. The RED → GREEN → REFACTOR
  cycle is mandatory for all Java changes.
- **Test layer**: `OwnerControllerTests` uses `@WebMvcTest` with `@MockitoBean`
  and `MockMvc`. New tests follow the same pattern, using AssertJ / Hamcrest
  fluent assertions.
- **Arrange-Act-Assert**: All test methods follow this structure.
- **Naming**: Test method names describe behavior in plain English
  (e.g., `testPaginationLinksIncludeLastNameFilter`).
- **Coverage**: New code must achieve ≥ 90% line coverage; critical branch
  logic must have 100% branch coverage.
- **Conventional commits**: Commit messages follow the
  `feat:` / `fix:` / `test:` / `chore:` prefix convention.
- **E2E structure**: Playwright specs live in
  `e2e-tests/tests/features/`, use TypeScript, and import from the
  shared `@pages`, `@utils`, and `@fixtures` aliases already configured in
  the project.

## Technical Considerations

- **Controller change** (`OwnerController.java`): In `addPaginationModel`,
  add `model.addAttribute("lastName", lastName)` so the view can reference it.
  The `lastName` local variable is already available in the calling method
  `processFindForm`.
- **Template change** (`ownersList.html`): Replace bare
  `'/owners?page=N'` href expressions with expressions that append
  `+ '&lastName=' + ${lastName}`. Apply to all six link/span pairs
  (page numbers loop, first, previous, next, last).
- **Test approach**: Use `MockMvc.perform(...).andReturn()` to obtain the
  rendered HTML via `MvcResult.getResponse().getContentAsString()` and assert
  that pagination `<a>` tags contain `lastName=Franklin`. Alternatively, assert
  the `lastName` model attribute with `model().attribute("lastName", ...)`.
- **Page size**: The controller uses a fixed page size of 5. Tests that need
  two pages must mock a `PageImpl` with `totalElements > 5`.
- **Thymeleaf encoding**: `@{...}` expressions URL-encode values automatically;
  no manual encoding is required in the template.
- No new dependencies are required.

## Security Considerations

- The `lastName` query parameter is reflected back into pagination URLs via
  Thymeleaf's `@{...}` URL builder, which performs automatic encoding. This
  prevents XSS via URL injection.
- No credentials, tokens, or sensitive data are involved.
- No proof artifacts contain sensitive information.

## Success Metrics

1. **All Java tests pass**: `./mvnw test` exits with code 0 after changes,
   including all new and existing `OwnerControllerTests` tests.
2. **Pagination URLs contain filter**: Every pagination link `href` in the
   rendered HTML includes the active `lastName` parameter when a filter is
   active.
3. **E2E spec file exists**: `e2e-tests/tests/features/pagination-filter.spec.ts`
   is committed and syntactically valid TypeScript matching the existing E2E
   project conventions.

## Open Questions

1. **Are telephone and city already search parameters in any wave-1 branch?**
   If those fields exist in `processFindForm`, they should also be forwarded
   through pagination links. This spec currently covers only `lastName` because
   only `lastName` appears in the current controller signature. If wave-1 adds
   additional fields, a follow-up spec or PR should extend this fix.
2. **Page-size configurability**: The hard-coded page size of 5 is not
   addressed here. If that becomes configurable, pagination URL construction
   may need updating.
