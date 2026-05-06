# 03-tasks-preserve-filters-across-pagination.md

## Relevant Files

| File | Why It Is Relevant |
|---|---|
| `src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java` | `addPaginationModel` must expose the `lastName` attribute to the model. |
| `src/main/resources/templates/owners/ownersList.html` | All six `th:href` pagination expressions must append `&lastName=${lastName}`. |
| `src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java` | New tests asserting `lastName` model attribute and pagination link `href` content. |
| `e2e-tests/tests/features/pagination-filter.spec.ts` | New Playwright E2E spec file (written only; not run by agent). |
| `e2e-tests/tests/pages/owner-page.ts` | May need a helper method for navigating to a specific pagination page. |

### Notes

- Follow Strict TDD: write the failing test first (RED), then write the minimum
  production code to pass it (GREEN), then refactor.
- Run `./mvnw test -Dtest=OwnerControllerTests` to confirm each RED and GREEN
  phase quickly without running the full suite.
- Run `./mvnw test` for the final full-suite verification.
- Playwright specs are written only — do NOT run `npm test` or start Spring Boot.
- Use MockMvc `andReturn().getResponse().getContentAsString()` to assert
  `href` content in rendered HTML when Hamcrest model matchers are insufficient.
- Conventional commits: `test:`, `feat:`, `fix:`, `chore:` prefixes.
- The pre-commit hook runs `./mvnw test` automatically; all tests must pass
  before each commit.

## Tasks

### [ ] 1.0 Add lastName model attribute in OwnerController (TDD)

**Purpose:** Expose the active `lastName` search term to the view model so
pagination links can embed it, following the RED → GREEN → REFACTOR cycle.

#### 1.0 Proof Artifact(s)

- Test: `OwnerControllerTests.testProcessFindFormWithFilterExposesPaginationLastName`
  passes — asserts `model().attribute("lastName", "Franklin")` when searching
  with `lastName=Franklin`, demonstrates controller exposes filter value.
- Test: `OwnerControllerTests.testProcessFindFormSuccess` still passes —
  demonstrates `lastName` attribute present (as empty string) in the
  all-owners case (regression guard).
- CLI: `./mvnw test -Dtest=OwnerControllerTests` exits 0, demonstrates all
  controller tests green.

#### 1.0 Tasks

- [ ] 1.1 **RED — Write failing test for model attribute exposure.**
  In `OwnerControllerTests`, add a new test method
  `testProcessFindFormWithFilterExposesPaginationLastName`. Mock
  `findByLastNameStartingWith("Franklin", ...)` to return a `PageImpl` of two
  `Owner` objects (so the list view is rendered, not a redirect). Perform
  `get("/owners?page=1").param("lastName", "Franklin")` and assert
  `model().attribute("lastName", "Franklin")`. Run
  `./mvnw test -Dtest=OwnerControllerTests` and confirm the test fails
  because `lastName` is not yet in the model.

- [ ] 1.2 **GREEN — Add `lastName` to the model in `addPaginationModel`.**
  In `OwnerController.addPaginationModel`, add
  `model.addAttribute("lastName", lastName)` before the `return` statement.
  The `lastName` variable is already passed as a parameter to this private
  method — update its signature from `(int page, Model model, Page<Owner>)` to
  also accept `String lastName`, then update the single call site in
  `processFindForm` to pass `lastName`. Run
  `./mvnw test -Dtest=OwnerControllerTests` and confirm the new test passes.

- [ ] 1.3 **Regression check — verify existing multi-owner test still passes.**
  `testProcessFindFormSuccess` calls `GET /owners?page=1` without a
  `lastName` param. Confirm it still passes and that the model contains
  `lastName` equal to an empty string (the default). If the test does not
  already assert this, add an assertion
  `model().attribute("lastName", "")`.

- [ ] 1.4 **REFACTOR — review for clarity.**
  Ensure `addPaginationModel` signature is clean, javadoc comments are
  accurate, and there is no duplication. All tests must stay green.

---

### [ ] 2.0 Update ownersList.html pagination links to carry lastName forward

**Purpose:** Every pagination anchor (`th:href`) in the owners list template
appends the active `lastName` parameter so the filter survives page navigation.

#### 2.0 Proof Artifact(s)

- Test: `OwnerControllerTests.testPaginationLinksIncludeLastNameFilter` passes —
  performs a filtered, two-page paginated request via MockMvc, asserts the
  rendered HTML `href` attributes contain `lastName=Franklin`, demonstrates
  template carries the filter.
- Test: `OwnerControllerTests.testPaginationLinksWithEmptyLastNameHaveValidUrls`
  passes — asserts that when `lastName` is empty, pagination links render valid
  URLs (contain `page=` and do not contain a bare `&lastName=` with no value
  that could break layout), demonstrates graceful degradation.
- CLI: `./mvnw test -Dtest=OwnerControllerTests` exits 0, demonstrates all
  tests green after template change.

#### 2.0 Tasks

- [ ] 2.1 **RED — Write failing test for pagination link href content.**
  In `OwnerControllerTests`, add
  `testPaginationLinksIncludeLastNameFilter`. Mock the owners repository to
  return a `PageImpl` with at least 6 `Owner` objects (so `totalPages > 1`
  with the default page size of 5) when called with `"Franklin"`. Perform
  `get("/owners?page=1").param("lastName", "Franklin")` and use
  `andReturn().getResponse().getContentAsString()` to obtain the rendered HTML.
  Assert that the HTML string contains `href` with both `page=2` and
  `lastName=Franklin`. Run `./mvnw test -Dtest=OwnerControllerTests` and
  confirm this test fails because the links do not yet carry `lastName`.

- [ ] 2.2 **RED — Write graceful-degradation test.**
  Add `testPaginationLinksWithEmptyLastNameHaveValidUrls`. Mock the repository
  to return 6 owners for `""` (all-owners case). Perform
  `get("/owners?page=1")` (no `lastName` param) and assert the rendered
  HTML contains `page=2` in an href and does NOT contain `&&` or
  `lastName=&` (malformed URL fragments). Confirm this test also fails.

- [ ] 2.3 **GREEN — Update `ownersList.html` pagination `th:href` expressions.**
  In `ownersList.html`, update each of the six link/span pairs:
  - **Page number loop** (line ~35):
    `th:href="@{'/owners?page=' + ${i} + '&lastName=' + ${lastName}}"`.
  - **First page** (line ~40):
    `th:href="@{'/owners?page=1' + '&lastName=' + ${lastName}}"`.
  - **Previous page** (line ~44):
    `th:href="@{'/owners?page=__${currentPage - 1}__' + '&lastName=' + ${lastName}}"`.
  - **Next page** (line ~49):
    `th:href="@{'/owners?page=__${currentPage + 1}__' + '&lastName=' + ${lastName}}"`.
  - **Last page** (line ~54):
    `th:href="@{'/owners?page=__${totalPages}__' + '&lastName=' + ${lastName}}"`.

  Run `./mvnw test -Dtest=OwnerControllerTests` and confirm both new tests pass.

- [ ] 2.4 **REFACTOR — review template for readability.**
  Verify no duplicated `&&`, no trailing `&`, and no broken Thymeleaf
  expressions. Run the full controller test class to confirm all tests pass.

---

### [ ] 3.0 Write Playwright E2E spec for filter persistence (file-only, no run)

**Purpose:** Document the browser-level user journey (search → paginate →
verify filter active) as a CI-executable Playwright spec, following the
project's existing E2E conventions.

#### 3.0 Proof Artifact(s)

- File: `e2e-tests/tests/features/pagination-filter.spec.ts` exists and
  contains at least one `test(...)` block covering the filter-persistence
  journey, demonstrates the spec is written and CI-ready.
- Lint: TypeScript file has no syntax errors (verified by a quick
  `cd e2e-tests && npx tsc --noEmit 2>&1 | head -20`), demonstrates
  no type-level breakage at write-time.

#### 3.0 Tasks

- [ ] 3.1 **Create the E2E spec file.**
  Create `e2e-tests/tests/features/pagination-filter.spec.ts`. Use the
  existing `@fixtures/base-test` import pattern (see `owner-management.spec.ts`
  for reference). Write a `test.describe('Pagination Filter Persistence')` block
  containing at least this test:

  ```typescript
  test('preserves lastName filter when navigating to next page', async ({ page }) => {
    // 1. Navigate to Find Owners form
    // 2. Search by a lastName that produces multiple pages
    //    (use a last name like '' or 'D' to get many results)
    // 3. Confirm owners table is visible
    // 4. Click the page-2 pagination link
    // 5. Assert the current URL contains 'lastName='
    // 6. Assert the owners table is still visible
  });
  ```

  Follow the page-object pattern: use `OwnerPage` methods where they exist,
  and interact directly via `page.locator(...)` for pagination links which
  do not yet have a page-object method.

- [ ] 3.2 **(Optional) Add a page-object helper for pagination.**
  If pagination link navigation is complex, add a
  `clickPageLink(pageNum: number): Promise<void>` method to
  `e2e-tests/tests/pages/owner-page.ts` that clicks the link whose text
  matches the given page number in the `.liatrio-pagination` container.

- [ ] 3.3 **Verify TypeScript syntax only (do NOT run tests).**
  Run `cd e2e-tests && npx tsc --noEmit 2>&1 | head -20`. Confirm the output
  shows no errors related to `pagination-filter.spec.ts`. Fix any type
  import issues found. Do NOT run `npm test` or start the Spring Boot server.

---

### [ ] 4.0 Full suite regression verification and clean commit

**Purpose:** Confirm all Java tests pass with the complete set of changes and
produce well-formed commits following the project's conventional-commit standard.

#### 4.0 Proof Artifact(s)

- CLI: `./mvnw test` exits 0 — full Java test suite green, demonstrates no
  regressions from controller or template changes.
- Git: `git log --oneline -5` shows conventional-commit messages
  (e.g., `test: add failing test for lastName in pagination model`,
  `feat: expose lastName in pagination model`,
  `feat: carry lastName param in ownersList pagination links`,
  `test: write Playwright E2E spec for pagination filter persistence`),
  demonstrates commit hygiene.

#### 4.0 Tasks

- [ ] 4.1 **Run the full Java test suite.**
  From the project root, run `./mvnw test`. Confirm exit code 0 and that all
  existing tests plus the new `OwnerControllerTests` additions pass.

- [ ] 4.2 **Review git log for commit hygiene.**
  Run `git log --oneline -10` and confirm each logical change has its own
  conventional-commit message. If any commits are missing or have incorrect
  prefixes, create corrective commits (do not amend existing commits; create
  new ones).

- [ ] 4.3 **Confirm spec directory is committed.**
  Verify that `docs/specs/03-spec-preserve-filters-across-pagination/` files
  (spec, tasks, audit) are tracked by git and committed.
