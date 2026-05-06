# 03-spec-disallow-past-visit-dates

## Introduction/Overview

This feature adds server-side validation to the visit scheduling form that prevents clinic
staff and pet owners from booking visits in the past. When a submitted date is earlier than
today, the form rejects the submission and shows a clear inline error message. Today and any
future date continue to work as before.

## Goals

- Prevent visits from being saved with a date earlier than the current date.
- Display a human-readable validation error on the visit form when a past date is submitted.
- Keep the happy path (today and future dates) fully functional with no regressions.
- Implement the validation rule in a dedicated, testable `VisitValidator` class following
  the existing `PetValidator` pattern.
- Provide both a JUnit unit test for the validator and a Playwright E2E test for the form
  error flow.

## User Stories

**As a clinic receptionist**, I want the visit form to reject past dates so that the
appointment calendar never contains historically incorrect entries.

**As a pet owner**, I want a clear error message when I accidentally type a past date so
that I know exactly what to fix before the visit can be booked.

**As a developer**, I want the date constraint enforced by a Spring `Validator` class so
that the rule is testable in isolation and consistent with the project's existing validation
pattern.

## Demoable Units of Work

### Unit 1: Server-Side Visit Date Validation

**Purpose:** Reject visit form submissions where the date is before today and return the
form with a field-level validation error, keeping the form fully functional for today and
future dates.

**Functional Requirements:**

- The system shall reject a submitted visit with a `date` field value earlier than
  `LocalDate.now()` and return the visit form view with a validation error on the `date`
  field.
- The system shall display the error message "must be today or in the future" (or an
  equivalent clear message) adjacent to the date field when validation fails.
- The system shall accept a submitted visit whose `date` field equals `LocalDate.now()` and
  save it successfully.
- The system shall accept a submitted visit whose `date` field is any date after
  `LocalDate.now()` and save it successfully.
- The system shall enforce the rule in a new `VisitValidator` class (mirroring the
  `PetValidator` pattern) registered via `@InitBinder` in `VisitController`.

**Proof Artifacts:**

- JUnit test: `VisitValidatorTests` passes with coverage of past-date rejection, today
  acceptance, and future-date acceptance, demonstrating the validation rule is correct and
  isolated.
- MockMvc test in `VisitControllerTests`: a POST with a past date returns the form view
  with a `date` field error; a POST with today or a future date redirects successfully,
  demonstrating the controller wires the validator correctly.

### Unit 2: Playwright E2E Validation Error Flow

**Purpose:** Verify that the validation error is visible to a real browser user when a past
date is submitted through the visit scheduling form.

**Functional Requirements:**

- The system shall display a visible error message on the visit form page when a user
  submits a past date without leaving the page.
- The user shall remain on the visit form after submitting a past date (no redirect to
  owner details).
- The system shall allow a visit to be booked when the user corrects the date to today or a
  future date and resubmits.

**Proof Artifacts:**

- Playwright test: `past date is rejected with a validation error` in
  `e2e-tests/tests/features/visit-scheduling.spec.ts` passes, confirming the error text is
  visible in the browser after submitting a past date.
- Screenshot artifact: Playwright captures a screenshot of the form showing the validation
  error message, stored under the test output directory.

## Non-Goals (Out of Scope)

1. **Client-side date validation**: No JavaScript or HTML `min` attribute enforcement —
   validation is server-side only.
2. **Time-zone awareness**: The rule uses the server's default `LocalDate.now()` without
   considering the user's time zone.
3. **Editing or cancelling existing past visits**: No changes to visits already persisted
   with past dates.
4. **Custom validation annotation**: A plain `Validator` class is sufficient; no
   `@Constraint` annotation is needed.
5. **Internationalization of the error message**: The error message string is English only
   for this iteration.

## Design Considerations

The error message should appear inline next to the Date field, consistent with how the
existing `@NotBlank` error on the description field is rendered by Thymeleaf's
`inputField` fragment. No changes to the visual design or layout are required beyond what
the existing error-display mechanism already provides.

## Repository Standards

- **Validation pattern**: Follow `PetValidator` — implement `org.springframework.validation.Validator`,
  register via `@InitBinder` in the controller, and invoke via `@Valid` / `BindingResult`.
- **Test pattern for validators**: Follow `PetValidatorTests` — use
  `MapBindingResult`, `@ExtendWith(MockitoExtension.class)`, `@Nested` for error groups,
  and AssertJ / JUnit 5 assertions.
- **Test pattern for controllers**: Follow `VisitControllerTests` — use `@WebMvcTest`,
  `@MockitoBean`, and `MockMvc` for web-layer tests.
- **E2E test pattern**: Follow `visit-scheduling.spec.ts` — use `VisitPage` page object,
  navigate to `/owners/1`, interact via role/label selectors.
- **TDD cycle**: Write the failing test first (RED), then implement the minimum code to
  make it pass (GREEN), then refactor.
- **Commit conventions**: Conventional commits (`feat:`, `test:`, etc.).
- **Coverage requirement**: New code must have at least 90% line coverage.

## Technical Considerations

- Create `VisitValidator` in `src/main/java/org/springframework/samples/petclinic/owner/`
  alongside `PetValidator`.
- Register it in `VisitController.setAllowedFields` or a new `@InitBinder` method.
- The validator's `validate` method must reject `visit.getDate()` when it is `null` or
  `isBefore(LocalDate.now())` by calling `errors.rejectValue("date", "pastDate",
  "must be today or in the future")`.
- The `VisitController.processNewVisitForm` already checks `result.hasErrors()` and returns
  the form view — no changes to that control flow are required.
- The Playwright test must use a dynamically computed past date (e.g.,
  `LocalDate.now().minusDays(1)` expressed in the test as `new Date()` arithmetic) rather
  than a hard-coded date, so the test does not become stale over time.
- No new Maven dependencies are required.

## Security Considerations

No specific security considerations identified. The validation is purely a business-rule
constraint with no credential or sensitive-data involvement.

## Success Metrics

1. **All existing tests continue to pass**: `./mvnw test` exits 0 after the change.
2. **New JUnit tests pass**: `VisitValidatorTests` and updated `VisitControllerTests`
   all green with at least 90% line coverage for the new `VisitValidator` class.
3. **Playwright E2E test passes**: The new past-date test case in
   `visit-scheduling.spec.ts` passes with a screenshot artifact showing the error.
4. **No past-date visit can be saved**: Manual spot-check confirms submitting yesterday's
   date on the live form shows the error and does not redirect to owner details.

## Open Questions

1. Should the error message be stored in a Spring `messages.properties` file for potential
   future i18n, or is a hard-coded string in the validator acceptable for now? (Recommended:
   hard-coded string for simplicity, consistent with how the project currently handles
   custom validator messages.)
2. Should `null` date be handled by `VisitValidator` or left to a `@NotNull` Bean
   Validation annotation? (Recommended: handle `null` inside `VisitValidator` to keep all
   visit-date rules in one place.)
