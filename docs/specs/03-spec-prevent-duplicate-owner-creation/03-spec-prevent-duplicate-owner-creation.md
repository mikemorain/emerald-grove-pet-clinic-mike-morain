# 03-spec-prevent-duplicate-owner-creation.md

## Introduction/Overview

When a clinic staff member submits the "Add Owner" form with the same first name, last name, and telephone number as an owner who already exists in the database, the application currently creates a second duplicate record. This feature closes that gap by adding a duplicate-detection check in the owner creation flow that rejects the submission and shows a clear, actionable error message on the form.

## Goals

- Prevent duplicate owner records from being created when first name + last name + telephone number all match an existing owner.
- Return the user to the create-owner form with a descriptive error message when a duplicate is detected.
- Ensure no second record is persisted to the database on a duplicate submission.
- Cover the duplicate-detection path with a JUnit MockMvc controller test (RED → GREEN → REFACTOR).
- Cover the full user journey with a Playwright E2E test that verifies the error message appears in the browser.

## User Stories

**As a clinic staff member**, I want the system to reject an owner submission when the same first name, last name, and telephone number already exist so that I do not accidentally create duplicate patient records.

**As a clinic staff member**, I want to see a clear error message on the form telling me the owner already exists so that I know exactly why my submission was rejected and can take corrective action.

## Demoable Units of Work

### Unit 1: Duplicate Detection — Repository Query

**Purpose:** Extend the data layer to support looking up an owner by first name, last name, and telephone number so the controller can check for duplicates before saving.

**Functional Requirements:**

- The system shall add a method `findByFirstNameAndLastNameAndTelephone(String firstName, String lastName, String telephone)` to `OwnerRepository` that returns an `Optional<Owner>`.
- The system shall use Spring Data JPA derived query naming so no custom JPQL or SQL is required.

**Proof Artifacts:**

- Test: `OwnerControllerTests` mock setup uses `given(owners.findByFirstNameAndLastNameAndTelephone(...)).willReturn(...)` without compilation errors, demonstrating the method exists on the repository interface.

### Unit 2: Duplicate Detection — Controller Guard

**Purpose:** Add a guard in `OwnerController.processCreationForm` that queries the repository for a matching owner and rejects the submission with a form-level error when one is found.

**Functional Requirements:**

- The system shall, after bean validation passes, call `owners.findByFirstNameAndLastNameAndTelephone` with the submitted first name, last name, and telephone.
- The system shall reject the submission and return the create-owner form view when a matching owner is found, without calling `owners.save`.
- The system shall add a global form error with the message `"An owner with this name and telephone number already exists."` when rejecting a duplicate.
- The user shall see the create-owner form re-rendered with the error message visible when a duplicate submission is attempted.
- The system shall allow submission and persist the record normally when no matching owner exists.

**Proof Artifacts:**

- Test: `OwnerControllerTests.testProcessCreationFormDuplicateOwner` passes — MockMvc POST to `/owners/new` with a stubbed duplicate returns HTTP 200, the `createOrUpdateOwnerForm` view, and a global error on the `owner` model attribute.
- Test: Existing `OwnerControllerTests.testProcessCreationFormSuccess` continues to pass — non-duplicate submission still redirects.

### Unit 3: End-to-End Browser Verification

**Purpose:** Validate the full user journey in a real browser — create an owner, attempt to create the exact same owner again, and assert the error message is visible on screen.

**Functional Requirements:**

- The system shall display the text `"An owner with this name and telephone number already exists."` on the create-owner form after a duplicate is submitted.
- The system shall not navigate away from the form or create a new owner record when the duplicate is rejected.

**Proof Artifacts:**

- Playwright test: `owner-duplicate.spec.ts` passes — test creates an owner, navigates back to `/owners/new`, re-submits identical data, and asserts the error message text appears in the page.

## Non-Goals (Out of Scope)

1. **Case-insensitive or fuzzy matching**: Duplicate detection is an exact, case-sensitive match on all three fields. Normalizing casing or trimming whitespace is not included in this spec.
2. **Edit/update duplicate detection**: The guard applies only to the create (`POST /owners/new`) flow; the update flow is not changed.
3. **Soft-delete or merge**: When a duplicate is detected, the system only rejects the submission. No merging, deduplication of existing data, or soft-delete logic is added.
4. **Admin override**: No mechanism for staff to bypass the duplicate check and force-create an owner with matching fields.
5. **Internationalization of error message**: The error message is provided in English only.

## Design Considerations

The error message must appear in a visible location on the create-owner form. The existing Thymeleaf template `createOrUpdateOwnerForm.html` already renders global object errors via a `th:if="${#fields.hasGlobalErrors()}"` block (or equivalent error-display partial). The implementation should use `BindingResult.reject(...)` so the error surfaces through the standard form-error mechanism already present in the template. No new HTML or CSS changes are expected unless the template lacks a global-error display area — in that case, a minimal Thymeleaf fragment must be added.

## Repository Standards

- **TDD mandatory**: All production code changes must be preceded by a failing test (RED phase). Tests are committed before implementation code.
- **Package placement**: New or modified files go in `org.springframework.samples.petclinic.owner` (main and test packages).
- **Controller test pattern**: Use `@WebMvcTest(OwnerController.class)` with `@MockitoBean OwnerRepository` and `MockMvc`, matching the style in `OwnerControllerTests.java`.
- **Repository pattern**: Extend `OwnerRepository` (a `JpaRepository`) using Spring Data derived query method naming — no custom JPQL annotation required.
- **Arrange-Act-Assert**: All test methods follow the AAA pattern with descriptive names (`testProcessCreationFormDuplicateOwner`).
- **E2E test placement**: New Playwright spec file in `e2e-tests/tests/features/`, following the naming convention of existing feature specs (e.g., `owner-management.spec.ts`).
- **Commit convention**: Conventional commits (`feat:`, `test:`, `refactor:`).
- **Coverage gate**: New code must achieve ≥ 90% line coverage; the duplicate-detection branch must be covered at 100%.

## Technical Considerations

- **Spring Data derived query**: Adding `Optional<Owner> findByFirstNameAndLastNameAndTelephone(String, String, String)` to `OwnerRepository` is sufficient — Spring Data JPA generates the SQL at startup with no additional configuration.
- **BindingResult usage**: Call `result.reject("duplicate", "An owner with this name and telephone number already exists.")` before returning the form view. Do NOT call `owners.save` when a duplicate is found.
- **Test mock setup**: In `OwnerControllerTests`, stub the new repository method with `given(owners.findByFirstNameAndLastNameAndTelephone(...)).willReturn(Optional.of(existingOwner))` for the duplicate test case, and `Optional.empty()` for the success test case (or ensure existing tests are updated to add the empty-result stub so they continue to pass).
- **Playwright test isolation**: The E2E test creates a fresh owner with a unique name per test run (or uses a fixed name and relies on the app's H2 in-memory DB being reset between runs). The test navigates to `/owners/new`, fills in and submits the form, confirms the owner was created (redirect to owner detail page), then navigates back to `/owners/new` and submits identical data, asserting the error text appears.
- **No transaction concerns**: The duplicate check and the (conditional) save both happen within a single HTTP request handled by the controller; no distributed transaction handling is needed.
- **Spring Boot version**: The project uses Spring Boot 4.0.0 with Jakarta EE. Imports use `jakarta.validation` (not `javax.validation`).

## Security Considerations

No specific security considerations identified. The duplicate check operates on non-sensitive fields (name and telephone). No credentials, tokens, or PII beyond what already flows through the form are introduced. The guard does not expose any information that was not already visible to an authenticated staff user.

## Success Metrics

1. **Zero duplicate records**: Submitting the same first name + last name + telephone twice results in exactly one owner record in the database.
2. **Test suite green**: `./mvnw test` passes with all existing and new JUnit tests passing.
3. **Error message visible**: The Playwright E2E test confirms the text `"An owner with this name and telephone number already exists."` appears on screen after a duplicate submission.
4. **Coverage maintained**: JaCoCo line coverage for the `owner` package remains ≥ 90% after changes.
5. **No regression**: All pre-existing `OwnerControllerTests` continue to pass without modification (other than adding the `Optional.empty()` stub to the `@BeforeEach` setup for the new repository method).

## Open Questions

No open questions at this time.
