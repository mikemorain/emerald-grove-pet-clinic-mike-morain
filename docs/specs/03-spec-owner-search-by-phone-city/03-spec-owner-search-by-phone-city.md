# 03-spec-owner-search-by-phone-city.md

## Introduction/Overview

This feature extends the existing "Find Owners" page to allow clinic staff to optionally
filter owner search results by telephone number and/or city, in addition to the existing
last-name filter. Currently the form only accepts a last name; adding telephone and city
fields makes it faster to locate owners when the last name is unknown or shared by multiple
records.

## Goals

- Add optional telephone and city input fields to the Find Owners search form.
- Update the owner search query to filter by any combination of last name, telephone, and city.
- Reject malformed telephone input with a clear, user-visible validation message.
- Maintain backward compatibility — existing last-name-only searches continue to work.
- Achieve ≥ 90% line coverage and 100% branch coverage on all new production code.

## User Stories

**As a clinic receptionist**, I want to search for owners by telephone number so that I can
quickly find a caller's record without knowing their last name.

**As a clinic receptionist**, I want to filter the owner list by city so that I can
distinguish between owners who share the same last name but live in different cities.

**As a clinic receptionist**, I want the system to tell me immediately if the telephone I
typed is invalid so that I do not waste time waiting for a result that can never match.

**As a clinic administrator**, I want all search fields to remain optional so that staff are
not forced to know every field value just to run a search.

## Demoable Units of Work

### Unit 1: Updated Find Owners Form

**Purpose:** Show that the form UI has been extended and the new fields are wired correctly.

**Functional Requirements:**

- The system shall render the Find Owners page with an optional "Telephone" input field.
- The system shall render the Find Owners page with an optional "City" input field.
- The system shall keep the existing "Last Name" input field unchanged.
- The user shall be able to submit the form with any combination of the three fields
  (including all empty, which returns all owners).
- The system shall display a validation error message when the telephone field contains a
  value that is not exactly 10 digits.

**Proof Artifacts:**

- Screenshot: `find-owners-form-with-phone-city.png` — captures the updated form with all
  three input fields visible, demonstrating the UI change.

### Unit 2: Multi-field Owner Search (Repository + Controller)

**Purpose:** Verify that submitted filter criteria are passed through the controller to the
repository and that results are correctly filtered.

**Functional Requirements:**

- The system shall return only owners whose telephone starts with the supplied telephone
  value when a telephone filter is provided (case-insensitive prefix match consistent with
  the existing last-name strategy, or exact match — see Open Questions).
- The system shall return only owners whose city starts with the supplied city value when a
  city filter is provided (prefix match, case-insensitive).
- The system shall apply all non-empty filters simultaneously (AND logic).
- The system shall return all owners when all filter fields are empty.
- The system shall show the "not found" error on the form when no owners match the supplied
  criteria.
- The system shall redirect directly to the owner detail page when exactly one owner matches.

**Proof Artifacts:**

- JUnit test: `OwnerControllerTests` — new test methods for telephone/city filter
  parameters demonstrate controller routing logic.
- JUnit test: `ClinicServiceTests` (or equivalent repository test) — new test methods for
  multi-field queries demonstrate correct database filtering.

### Unit 3: Playwright E2E — Create and Find by Telephone / City

**Purpose:** Demonstrate the end-to-end flow: create an owner, then successfully locate them
using telephone and/or city as the sole search criterion.

**Functional Requirements:**

- The user shall be able to create a new owner with a unique telephone number and city.
- The user shall be able to navigate to Find Owners, enter only the telephone number, and
  see the new owner in the results.
- The user shall be able to navigate to Find Owners, enter only the city, and see the new
  owner in the results.
- The system shall show an inline validation message on the Find Owners form when an
  invalid telephone value is submitted.

**Proof Artifacts:**

- Playwright test: `owner-search-by-phone-city.spec.ts` passes — demonstrates the
  complete create-then-find flow.
- Screenshot: `find-by-telephone-results.png` — shows search results filtered by telephone.
- Screenshot: `find-by-city-results.png` — shows search results filtered by city.

## Non-Goals (Out of Scope)

1. **Address-field search**: Filtering by street address is not included; only city and
   telephone are added in this iteration.
2. **Full-text or fuzzy search**: All filters use prefix-match (starts-with) semantics,
   consistent with the existing last-name search. Full-text or fuzzy matching is out of
   scope.
3. **Saved/recent searches**: No search history or saved filter presets are included.
4. **REST API changes**: The JSON/REST endpoints (if any) are not extended; only the
   Thymeleaf web form and its backing controller/repository are changed.
5. **Pagination changes**: The existing five-per-page pagination logic is unchanged.

## Design Considerations

The Find Owners form (`src/main/resources/templates/owners/findOwners.html`) currently
contains a single "Last Name" input inside a Bootstrap form. The two new fields should
follow the same `div.form-group > div.control-group` pattern already used, placed directly
below the Last Name group and above the submit button row. Labels should use the
existing `th:text="#{ }"` i18n pattern; new message keys (`telephone` and `city`) already
exist in `messages.properties` because they are used on the owner create/edit form.

Validation error display should follow the existing pattern in `findOwners.html`:
render errors inside a `<div th:if="${#fields.hasAnyErrors()}">` block beneath the
telephone input.

## Repository Standards

- **Spring Data JPA query methods**: follow the existing `findByLastNameStartingWith`
  naming convention; use a `@Query` annotation with JPQL if derived-method naming becomes
  unwieldy for three combined optional filters.
- **Controller pattern**: `OwnerController.processFindForm` currently reads
  `owner.getLastName()` from the model-bound `Owner` object. The new fields (`telephone`,
  `city`) are already present on the `Owner` entity and will bind automatically via the
  same `@ModelAttribute` mechanism — no new DTO is required.
- **Validation**: The `Owner` entity already has `@Pattern(regexp = "\\d{10}")` on
  `telephone` for the create/edit form. For the search form, an empty telephone is valid
  (optional filter), but a non-empty telephone that does not match `\\d{10}` should be
  rejected. Use a separate search-scoped validator or a conditional Bean Validation group
  rather than altering the entity constraint.
- **Testing**: `@WebMvcTest(OwnerController.class)` + `@MockitoBean` for controller tests;
  `@DataJpaTest` for repository tests; Playwright + TypeScript for E2E.
- **Commit style**: conventional commits (`feat:`, `test:`, `refactor:`).
- **TDD**: write failing tests first (RED), then minimal production code (GREEN), then
  refactor.

## Technical Considerations

- **Multi-field JPQL query**: Spring Data derived method names become hard to read with
  three optional parameters (`findByLastNameStartingWithAndTelephoneStartingWithAndCity...`).
  A `@Query` annotation with JPQL and `LOWER(o.lastName) LIKE LOWER(CONCAT(:lastName,'%'))`
  style conditions is cleaner and more maintainable. Use `:param = ''` OR clauses to make
  each filter optional (e.g., `(:lastName = '' OR LOWER(o.lastName) LIKE ...)`).
- **Telephone validation on the search form**: The `Owner` entity's `@Pattern` constraint
  fires on ALL form submissions including create/edit. For the search path, validation must
  only reject non-empty, non-numeric telephone values. Options: (a) use a `@Valid`
  group-based approach with a dedicated `SearchCriteria` record, or (b) validate manually
  in the controller before calling the repository. Option (b) is simpler given the existing
  controller structure and matches how the current controller handles empty last name.
  Recommended: add a small private helper `isValidTelephone(String)` in the controller.
- **Existing `Owner` model binding**: Because the controller already uses `Owner` as the
  search form backing object, Spring will automatically bind `telephone` and `city` from
  request parameters — no model changes are required.
- **Pagination**: The existing `findPaginatedForOwnersLastName` private method should be
  renamed and extended (or a new method added) to pass all three filter values to the
  repository.
- **i18n message keys**: Add `telephone.search.invalid` (or reuse the existing
  `{telephone.invalid}` message) to `messages.properties` and any locale variants.
- **H2 JPQL compatibility**: H2 supports standard JPQL; `LOWER(...)` and `LIKE` are safe.

## Security Considerations

- **SQL injection**: Use JPQL named parameters (`:param`) — never concatenate raw input
  into query strings.
- **Input length**: The form inputs should include `maxlength` HTML attributes (telephone:
  10, city: 80) consistent with other owner form fields to prevent oversized requests.
- No authentication or authorisation changes are required for this feature.
- No sensitive data is introduced; telephone numbers are already stored and displayed on
  owner detail pages.

## Success Metrics

1. **All new JUnit tests pass** with ≥ 90% line coverage on changed/added production classes.
2. **Playwright E2E test passes** end-to-end: create owner → find by telephone → find by city.
3. **Existing test suite stays green** — zero regressions in `OwnerControllerTests`,
   `ClinicServiceTests`, or any other existing test class.
4. **Telephone validation message is visible** on the Find Owners form when an invalid
   telephone value is submitted (verified by Playwright and JUnit).

## Open Questions

1. **Telephone match strategy**: Should the telephone search use exact match or prefix
   (starts-with) match? Exact match is more intuitive for telephone numbers (users typically
   type the full number); prefix match is consistent with the last-name strategy but unusual
   for phone numbers. The recommended default is exact match.
2. **AND vs OR filter logic**: Should multiple non-empty filters use AND (owner must match
   all) or OR (owner must match at least one)? AND is recommended as it narrows the result
   set and is the most common expectation.
3. **Empty search behaviour**: When all fields are empty and the user clicks "Find Owner",
   should the app return all owners (current last-name behaviour) or show a prompt? Current
   behaviour (return all) is retained.
