# 03-tasks-disallow-past-visit-dates

## Relevant Files

| File | Why It Is Relevant |
| --- | --- |
| `src/main/java/org/springframework/samples/petclinic/owner/VisitValidator.java` | **New file** — the `Validator` implementation enforcing the date >= today rule |
| `src/main/java/org/springframework/samples/petclinic/owner/VisitController.java` | Registers `VisitValidator` via `@InitBinder` and passes `BindingResult` to the form handler |
| `src/test/java/org/springframework/samples/petclinic/owner/VisitValidatorTests.java` | **New file** — JUnit 5 unit tests for `VisitValidator` (RED phase first) |
| `src/test/java/org/springframework/samples/petclinic/owner/VisitControllerTests.java` | Extended with MockMvc tests for past-date POST rejection and today/future POST success |
| `e2e-tests/tests/features/visit-scheduling.spec.ts` | Extended with the new Playwright test case for past-date validation error flow |

### Notes

- Run Java tests with `./mvnw test` (full suite) or `./mvnw test -Dtest=VisitValidatorTests` (targeted).
- Run E2E tests from the `e2e-tests/` directory with `npm test` (requires app running on port 8080).
- Follow the `PetValidator` / `PetValidatorTests` pattern exactly for the new validator and its tests.
- Pre-commit hook runs `./mvnw test` automatically — all Java tests must pass before any commit.
- Follow TDD discipline: commit the failing test file before writing any production code.

## Tasks

### [x] 1.0 Write Failing JUnit Tests for VisitValidator (RED Phase)

**Purpose:** Establish the test contract for `VisitValidator` before any implementation exists.
This is the TDD RED phase — tests must fail first.

#### 1.0 Proof Artifact(s)

- CLI: `./mvnw test -Dtest=VisitValidatorTests` output shows compilation error or test failure
  (before implementation) demonstrates RED phase is properly established
- Test: `VisitValidatorTests.java` with tests for past-date rejection, today acceptance,
  future-date acceptance, and null-date rejection demonstrates full requirement coverage of
  the validation rule

#### 1.0 Tasks

- [x] 1.1 Create `src/test/java/org/springframework/samples/petclinic/owner/VisitValidatorTests.java`
      using `@ExtendWith(MockitoExtension.class)` and `@DisabledInNativeImage`, following the
      `PetValidatorTests` class structure.
- [x] 1.2 Add a test `shouldRejectPastDate` that creates a `Visit` with `LocalDate.now().minusDays(1)`,
      runs the (not-yet-existing) `VisitValidator`, and asserts `errors.hasFieldErrors("date")` is true.
- [x] 1.3 Add a test `shouldAcceptToday` that creates a `Visit` with `LocalDate.now()` and asserts no
      field errors on `date`.
- [x] 1.4 Add a test `shouldAcceptFutureDate` that creates a `Visit` with `LocalDate.now().plusDays(1)`
      and asserts no field errors on `date`.
- [x] 1.5 Add a test `shouldRejectNullDate` that creates a `Visit` with `date = null` and asserts
      `errors.hasFieldErrors("date")` is true.
- [x] 1.6 Verify the test file compiles and all four tests fail (because `VisitValidator` does not
      yet exist); capture the failure output to confirm RED phase.

---

### [x] 2.0 Implement VisitValidator and Wire Into VisitController (GREEN Phase)

**Purpose:** Create the `VisitValidator` class with the date constraint and register it in
`VisitController` via `@InitBinder`, making all JUnit tests pass.

#### 2.0 Proof Artifact(s)

- CLI: `./mvnw test -Dtest=VisitValidatorTests` exits 0 with all tests passing demonstrates
  the validator logic is correct
- CLI: `./mvnw test -Dtest=VisitControllerTests` exits 0 with all tests passing (including
  new past-date controller tests) demonstrates the validator is wired correctly into the
  controller

#### 2.0 Tasks

- [x] 2.1 Create `src/main/java/org/springframework/samples/petclinic/owner/VisitValidator.java`
      implementing `org.springframework.validation.Validator`. Use the `PetValidator` structure as
      a direct template (class comment, `supports()` method, `validate()` method).
- [x] 2.2 In `VisitValidator.validate()`, reject the `date` field with error code `"pastDate"` and
      message `"must be today or in the future"` when `date` is `null` or `date.isBefore(LocalDate.now())`.
- [x] 2.3 In `VisitController`, add a new `@InitBinder("visit")` method that registers a
      `new VisitValidator()` scoped to the visit model attribute only.
- [x] 2.4 Run `./mvnw test -Dtest=VisitValidatorTests` and confirm all four validator unit tests now
      pass (GREEN phase for the validator).
- [x] 2.5 In `VisitControllerTests`, add a test `testProcessNewVisitFormRejectsPastDate` that POSTs
      with a past date (e.g., `date = "2000-01-01"`) and asserts `model().attributeHasFieldErrors("visit", "date")`
      and `status().isOk()` and `view().name("pets/createOrUpdateVisitForm")`.
- [x] 2.6 In `VisitControllerTests`, add a test `testProcessNewVisitFormAcceptsToday` that POSTs
      with `date = LocalDate.now().toString()` and asserts `status().is3xxRedirection()`.
- [x] 2.7 Run `./mvnw test -Dtest=VisitControllerTests` and confirm all controller tests (existing
      + new) pass.

---

### [ ] 3.0 Add Playwright E2E Test for Past-Date Rejection

**Purpose:** Verify that the validation error is visible to a real browser user when a past
date is submitted through the visit scheduling form.

#### 3.0 Proof Artifact(s)

- Test: new `'past date is rejected with a validation error'` test case in
  `e2e-tests/tests/features/visit-scheduling.spec.ts` passes demonstrates end-to-end
  browser validation of the error message
- Screenshot: Playwright captures `visit-past-date-error.png` showing the validation error
  message on the form page demonstrates the error is visible to users

#### 3.0 Tasks

- [ ] 3.1 In `e2e-tests/tests/features/visit-scheduling.spec.ts`, add a new test case
      `'past date is rejected with a validation error'` inside the `Visit Scheduling` describe block.
- [ ] 3.2 In the new test: navigate to `/owners/1`, click the first "Add Visit" link, compute
      yesterday's date dynamically using JavaScript `Date` arithmetic (format as `YYYY-MM-DD`), fill
      the date field with yesterday's date, fill a valid description, then click "Add Visit".
- [ ] 3.3 Assert that the page does NOT redirect (still on the visit form URL) and that a visible
      error message containing the text "must be today or in the future" (or equivalent) appears.
- [ ] 3.4 Use `testInfo.outputPath('visit-past-date-error.png')` to capture a screenshot of the form
      showing the validation error and include it as a Playwright test artifact.
- [ ] 3.5 Update the existing `'can schedule a visit for an existing pet'` test in
      `visit-scheduling.spec.ts`: replace the hard-coded past date `'2024-02-02'` with a
      dynamically computed future date (e.g., tomorrow formatted as `YYYY-MM-DD`). This prevents
      the existing test from failing after the validator is active.
- [ ] 3.6 Run the E2E test suite (requires app running): `cd e2e-tests && npm test -- --grep "Visit Scheduling"`
      and confirm all visit scheduling tests (existing + new) pass.

---

### [ ] 4.0 Full Test Suite Passes and All Changes Committed

**Purpose:** Confirm that all existing and new tests pass together, coverage requirements
are met, and the feature is committed following repository standards.

#### 4.0 Proof Artifact(s)

- CLI: `./mvnw test` (full suite, no filter) exits 0 demonstrates no regressions introduced
- CLI: `./mvnw test jacoco:report` JaCoCo report shows `VisitValidator` at 90%+ line
  coverage demonstrates coverage standard is met
- Git: commit history shows TDD commit sequence (test commit before implementation commit)
  demonstrates Red-Green-Refactor discipline

#### 4.0 Tasks

- [ ] 4.1 Run `./mvnw test` (full Java test suite, no filter) and confirm all tests pass including
      all pre-existing tests to verify no regressions.
- [ ] 4.2 Run `./mvnw test jacoco:report` and open `target/site/jacoco/index.html` to confirm
      `VisitValidator` shows ≥ 90% line coverage and 100% branch coverage.
- [ ] 4.3 Review git log to confirm commit order follows TDD discipline: the failing test commit
      appears before the implementation commit.
- [ ] 4.4 Confirm all pre-commit hooks pass (trailing whitespace, end-of-file fixer, markdownlint,
      maven-test-check) by running `pre-commit run --all-files` or by verifying the commit completes
      without hook failures.
