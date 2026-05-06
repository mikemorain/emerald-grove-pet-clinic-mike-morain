# 03-spec-upcoming-visits-page.md

## Introduction/Overview

This feature adds a read-only "Upcoming Visits" page at `/visits/upcoming` to the Emerald Grove
Veterinary Clinic application. The page lets clinic staff quickly see all pet visits scheduled
within the next N days, sorted chronologically, without navigating into individual owner records.
The primary goal is to give staff a single, scannable view of near-future appointments.

## Goals

- Provide a dedicated route (`/visits/upcoming`) that returns all visits within a configurable
  day window.
- Accept an optional `days` query parameter (default `7`, max `90`) so staff can broaden or
  narrow the window without code changes.
- Display Date, Pet Name, Owner Name, and Description for each upcoming visit in a table sorted
  by date ascending.
- Keep the page strictly read-only — no create, edit, or delete actions from this view.
- Integrate the page into the existing navigation bar so it is discoverable from every page.

## User Stories

**As a clinic receptionist**, I want to see all upcoming pet visits for the next 7 days so that
I can prepare examination rooms and notify owners without opening each record individually.

**As a clinic manager**, I want to widen the view to up to 90 days by passing `?days=30` (or
any value up to 90) so that I can plan staffing for longer time horizons.

**As a clinic staff member**, I want to navigate to the upcoming visits page from the top nav bar
so that I can reach it from any screen in the application.

## Demoable Units of Work

### Unit 1: Repository Query — Fetch Visits by Date Range

**Purpose:** Establish the data foundation by adding a JPQL query method to fetch visits whose
date falls between today and today + N days. This slice proves that the database layer correctly
filters and returns the right visit rows before any UI work begins.

**Functional Requirements:**

- The system shall expose a new method on a `VisitRepository` interface (or equivalent repository)
  that accepts a `LocalDate startDate` and `LocalDate endDate` and returns all `Visit` entities
  whose `visit_date` is between those two dates inclusive, joined to their owning `Pet` and that
  pet's owning `Owner`.
- The system shall implement the method using a JPQL `@Query` annotation so no native SQL is
  required and the query works across H2, MySQL, and PostgreSQL.
- The system shall return results ordered by `visit_date` ascending within the JPQL query.
- The system shall return an empty list when no visits fall within the requested range.

**Proof Artifacts:**

- JUnit `@DataJpaTest` test class `UpcomingVisitRepositoryTests` passes with green assertions
  confirming that visits inside the date window are returned and visits outside the window are
  excluded.
- Maven test output (`./mvnw test -Dtest=UpcomingVisitRepositoryTests`) exits with `BUILD SUCCESS`.

### Unit 2: Controller and Template — Render the Upcoming Visits Page

**Purpose:** Wire the repository query into an HTTP endpoint and display the results in a
Thymeleaf table, proving the full request-response cycle works end to end.

**Functional Requirements:**

- The system shall expose a new `@Controller` (or add a `@GetMapping` to an existing controller)
  at `GET /visits/upcoming` that accepts an optional `days` integer request parameter with default
  value `7`.
- The system shall clamp the `days` parameter so that values less than `1` are treated as `1` and
  values greater than `90` are treated as `90`.
- The system shall populate a model attribute (e.g., `upcomingVisits`) with a list of result
  objects containing: visit date, pet name, owner first name, owner last name, and visit
  description.
- The system shall render the `visits/upcomingVisits` Thymeleaf template, which displays the
  results in an HTML table with columns: **Date**, **Pet Name**, **Owner Name**, **Description**.
- The user shall see an empty-state message (e.g., "No upcoming visits in the next N days") when
  the result list is empty.
- The system shall display the active day window value on the page (e.g., "Showing visits for the
  next 7 days").

**Proof Artifacts:**

- MockMvc test class `UpcomingVisitControllerTests` passes, asserting: HTTP 200, correct view name
  (`visits/upcomingVisits`), model attribute present, default `days=7` behavior, and clamping
  behavior (e.g., `days=200` is treated as `90`).
- Maven test output (`./mvnw test -Dtest=UpcomingVisitControllerTests`) exits with `BUILD SUCCESS`.

### Unit 3: Navigation Link — Add Nav Entry to Header Layout

**Purpose:** Make the Upcoming Visits page discoverable by adding a nav link to the shared header
layout, proving that the feature is accessible from any page in the application.

**Functional Requirements:**

- The system shall add a nav menu item labeled "Upcoming Visits" (or the equivalent i18n message
  key) to `src/main/resources/templates/fragments/layout.html`, following the existing
  `th:replace="~{::menuItem ...}"` pattern.
- The nav item shall link to `/visits/upcoming` and use an appropriate Font Awesome icon (e.g.,
  `fa-calendar`).
- The nav item shall become visually active when the current page is `upcoming` (matching the
  `menu` variable convention already used in the layout).

**Proof Artifacts:**

- Full Maven test suite (`./mvnw test`) exits with `BUILD SUCCESS` after the nav link is added.
- Playwright E2E spec file `e2e-tests/tests/features/upcoming-visits.spec.ts` is written and
  committed (not executed locally — CI runs Playwright); the spec includes assertions for: nav
  link presence, page load at `/visits/upcoming`, table column headers, and empty-state text.

## Non-Goals (Out of Scope)

1. **Editing or deleting visits from this page**: The upcoming visits page is strictly read-only.
   All scheduling and editing remains on the existing pet visit forms.
2. **Pagination**: The result set is expected to be small (at most 90 days of visits). Pagination
   is not implemented in this slice.
3. **Filtering by veterinarian or pet type**: The page shows all upcoming visits regardless of
   assigned vet or pet type. Filtering is a future enhancement.
4. **Past visits**: The query window starts at today. Historical visits are not displayed on this
   page.
5. **Real-time auto-refresh**: The page is a standard server-rendered request/response page with
   no WebSocket or polling behavior.
6. **Authentication/authorization**: The application currently has no authentication layer. This
   page follows the same open-access convention as all other pages.

## Design Considerations

The page should follow the existing Thymeleaf template conventions established in `vetList.html`
and `ownersList.html`:

- Use `th:replace="~{fragments/layout :: layout (~{::body},'upcoming')}"` to inherit the shared
  layout and activate the nav link.
- Use the `liatrio-section`, `liatrio-table-card`, `liatrio-card-header`, and
  `liatrio-table` CSS classes to match the visual style of other listing pages.
- Display a `<p>` tag with the day-window summary (e.g., "Showing visits for the next 7 days")
  above the table.
- When the visit list is empty, replace the table body with a single centered row or `<p>` tag
  saying "No upcoming visits in the next N days."

## Repository Standards

- **Package placement**: New production classes belong in `org.springframework.samples.petclinic.owner`
  (the existing home of `Visit`, `Pet`, `Owner`, and `VisitController`).
- **Test placement**: New test classes belong in
  `src/test/java/org/springframework/samples/petclinic/owner/` (matching existing controller tests)
  and `src/test/java/org/springframework/samples/petclinic/service/` (matching `ClinicServiceTests`
  for repository-level `@DataJpaTest` tests).
- **Controller pattern**: Use package-private `class` with `@Controller`, injecting repositories
  via constructor, matching the style of `VisitController` and `OwnerController`.
- **Repository pattern**: Extend `JpaRepository` with a custom `@Query` annotation, matching
  `OwnerRepository`.
- **Template pattern**: Follow the `th:replace` layout fragment and CSS class conventions seen
  in `vetList.html`.
- **TDD**: All production code changes must be preceded by a failing test (RED → GREEN → REFACTOR).
- **Commit messages**: Use conventional commits (`feat:`, `test:`, `chore:`).
- **Coverage**: New code must achieve at least 90% line coverage.

## Technical Considerations

- **JPQL join traversal**: The `Visit` entity has no direct reference to `Pet` or `Owner`.
  Visits are accessed via `Pet.visits` (a `@OneToMany` on `Pet`, joined by `pet_id`). The new
  JPQL query must traverse: `SELECT v FROM Visit v JOIN Pet p ON v.id MEMBER OF p.visits JOIN
  Owner o ON p MEMBER OF o.pets WHERE v.date >= :start AND v.date <= :end ORDER BY v.date ASC`.
  Alternatively, a simpler native-style JPQL can join using the foreign key column. Either
  approach must return enough data to populate the DTO/projection without N+1 queries. A
  lightweight record or inner class (e.g., `UpcomingVisitDto`) can carry the four fields (date,
  petName, ownerName, description) rather than returning raw entity graphs.
- **VisitRepository creation**: There is currently no standalone `VisitRepository`. A new
  `interface VisitRepository extends JpaRepository<Visit, Integer>` must be created in the
  `owner` package, following the same pattern as `OwnerRepository`.
- **Parameter clamping**: Implement clamping in the controller method (`Math.min(90,
  Math.max(1, days))`). Do not validate via Bean Validation since the clamping is a silent
  business rule, not a user error.
- **Database compatibility**: The JPQL query must be validated against H2 (the default test
  database). MySQL and PostgreSQL use the same query through JPA, so no profile-specific SQL
  is needed.
- **Spring Boot version**: The project uses Spring Boot 4.0.0, which uses `@MockitoBean` (not
  the deprecated `@MockBean`) for controller slice tests, matching the pattern in
  `VisitControllerTests`.
- **i18n**: Add message keys for the new nav label and page heading in
  `src/main/resources/messages/messages.properties` (and any other locale files present),
  following the existing pattern for keys like `#{vets}` and `#{findOwners}`.

## Security Considerations

No specific security considerations identified. The application has no authentication or
authorization layer. The new page is read-only and displays no sensitive credentials. JPQL
parameterized queries prevent SQL injection. Thymeleaf's default output encoding prevents XSS.

## Success Metrics

1. **All Java tests pass**: `./mvnw test` exits with `BUILD SUCCESS` after implementation.
2. **Coverage threshold met**: New production classes (`VisitRepository`, controller handler,
   template) achieve at least 90% line coverage as measured by JaCoCo.
3. **Correct query behavior**: The repository test confirms visits within the window are returned
   and visits outside the window (including past visits) are excluded.
4. **Page renders at correct URL**: MockMvc test confirms `GET /visits/upcoming` returns HTTP 200
   with view name `visits/upcomingVisits`.
5. **Playwright E2E spec file committed**: `e2e-tests/tests/features/upcoming-visits.spec.ts`
   exists in the repository with assertions covering the nav link, page load, table headers, and
   empty-state message.

## Open Questions

No open questions at this time.
