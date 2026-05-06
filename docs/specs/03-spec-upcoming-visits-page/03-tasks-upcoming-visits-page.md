# 03-tasks-upcoming-visits-page.md

## Relevant Files

| File | Why It Is Relevant |
| --- | --- |
| `src/main/java/org/springframework/samples/petclinic/owner/VisitRepository.java` | New interface — Spring Data JPA repository for `Visit` with JPQL date-range query. |
| `src/main/java/org/springframework/samples/petclinic/owner/UpcomingVisitDto.java` | New DTO record — carries Date, petName, ownerName, description for controller→template transfer. |
| `src/main/java/org/springframework/samples/petclinic/owner/UpcomingVisitController.java` | New controller — handles `GET /visits/upcoming` with optional `days` param. |
| `src/main/resources/templates/visits/upcomingVisits.html` | New Thymeleaf template — renders upcoming visits table. |
| `src/main/resources/templates/fragments/layout.html` | Modified — adds "Upcoming Visits" nav link. |
| `src/main/resources/messages/messages.properties` | Modified — adds i18n keys for the new page (nav label, page heading, subtitle, empty state). |
| `src/test/java/org/springframework/samples/petclinic/owner/UpcomingVisitRepositoryTests.java` | New `@DataJpaTest` — verifies JPQL date-range query correctness against H2. |
| `src/test/java/org/springframework/samples/petclinic/owner/UpcomingVisitControllerTests.java` | New `@WebMvcTest` — verifies HTTP 200, correct view, model attributes, clamping. |
| `e2e-tests/tests/features/upcoming-visits.spec.ts` | New Playwright spec — verifies nav link, page load, table headers, empty-state (CI-only). |

### Notes

- Unit tests are placed in the same package as the code they test, following project convention.
- Run tests with `./mvnw test` or target specific classes with `-Dtest=ClassName`.
- All production code must be written **after** the failing test (RED → GREEN → REFACTOR).
- Pre-commit hook runs `./mvnw test`; all tests must pass before each commit.
- Use `@MockitoBean` (not `@MockBean`) for controller slice tests — Spring Boot 4 convention.
- Use `@DataJpaTest` with `@AutoConfigureTestDatabase(replace = Replace.NONE)` for repository tests.
- Follow LF line endings; no trailing whitespace.

## Tasks

### [~] 1.0 Create VisitRepository and UpcomingVisitDto with JPQL Date-Range Query

#### 1.0 Proof Artifact(s)

- Test: `./mvnw test -Dtest=UpcomingVisitRepositoryTests` exits `BUILD SUCCESS` with all tests green, demonstrating JPQL query returns visits inside the date window and excludes visits outside it.

#### 1.0 Tasks

- [~] 1.1 Write failing `@DataJpaTest` class `UpcomingVisitRepositoryTests` in `src/test/java/.../owner/` that calls `VisitRepository.findUpcomingVisits(LocalDate start, LocalDate end)` — test fails because neither `VisitRepository` nor the method exists yet (RED phase).
- [ ] 1.2 Create `UpcomingVisitDto` record in the `owner` package with fields: `LocalDate date`, `String petName`, `String ownerFirstName`, `String ownerLastName`, `String description`.
- [ ] 1.3 Create `VisitRepository` interface in the `owner` package extending `JpaRepository<Visit, Integer>`, with a `@Query`-annotated method `findUpcomingVisits` accepting `LocalDate start` and `LocalDate end` and returning `List<UpcomingVisitDto>` using a JPQL constructor expression that joins `Visit → Pet → Owner` and filters by date range, ordered by `visit_date` ascending.
- [ ] 1.4 Run `./mvnw test -Dtest=UpcomingVisitRepositoryTests` to confirm tests pass (GREEN phase).
- [ ] 1.5 Refactor the JPQL or DTO if needed while keeping tests green (REFACTOR phase).

### [ ] 2.0 Create UpcomingVisitController

#### 2.0 Proof Artifact(s)

- Test: `./mvnw test -Dtest=UpcomingVisitControllerTests` exits `BUILD SUCCESS` with assertions confirming: HTTP 200 status, view name `visits/upcomingVisits`, `upcomingVisits` model attribute present, default `days=7` window used when no param supplied, `days=200` clamped to 90, `days=0` clamped to 1.

#### 2.0 Tasks

- [ ] 2.1 Write failing `@WebMvcTest` class `UpcomingVisitControllerTests` in `src/test/java/.../owner/` annotated with `@DisabledInNativeImage` and `@DisabledInAotMode`; mock `VisitRepository` with `@MockitoBean`; assert GET `/visits/upcoming` returns HTTP 200 and view `visits/upcomingVisits` — test fails because the controller does not exist yet (RED phase).
- [ ] 2.2 Add assertions to `UpcomingVisitControllerTests` for: `upcomingVisits` model attribute, `days` model attribute equals 7 by default, clamping behavior (days > 90 → 90, days < 1 → 1).
- [ ] 2.3 Create `UpcomingVisitController` class (package-private, `@Controller`) in the `owner` package; inject `VisitRepository` via constructor; implement `@GetMapping("/visits/upcoming")` with `@RequestParam(defaultValue = "7") int days`; clamp days with `Math.min(90, Math.max(1, days))`; populate model with `upcomingVisits` list and `days` value; return view name `visits/upcomingVisits`.
- [ ] 2.4 Run `./mvnw test -Dtest=UpcomingVisitControllerTests` to confirm all controller tests pass (GREEN phase).
- [ ] 2.5 Refactor the controller for clarity if needed while keeping tests green (REFACTOR phase).

### [ ] 3.0 Create Thymeleaf Template `visits/upcomingVisits.html`

#### 3.0 Proof Artifact(s)

- Test: `./mvnw test` exits `BUILD SUCCESS` after template is added, confirming the template renders without errors in the full test suite (no additional template-specific unit test is required since the controller MockMvc tests verify the view name; the template is exercised by integration tests).
- File: `src/main/resources/templates/visits/upcomingVisits.html` exists and uses `th:replace="~{fragments/layout :: layout (~{::body},'upcoming')}"`.

#### 3.0 Tasks

- [ ] 3.1 Create directory `src/main/resources/templates/visits/`.
- [ ] 3.2 Create `upcomingVisits.html` inheriting the shared layout fragment with menu key `'upcoming'`, following the CSS class conventions of `vetList.html` (`liatrio-section`, `liatrio-table-card`, `liatrio-card-header`, `liatrio-table`).
- [ ] 3.3 Add a summary paragraph showing the day window using the `days` model attribute (e.g., "Showing visits for the next 7 days").
- [ ] 3.4 Add the visits table with columns **Date**, **Pet Name**, **Owner Name**, **Description** using `th:each` over `upcomingVisits`; display `ownerFirstName + ' ' + ownerLastName` in the Owner Name column.
- [ ] 3.5 Add an empty-state message paragraph (e.g., "No upcoming visits in the next [[${days}]] days") shown when `upcomingVisits` is empty using `th:if`.
- [ ] 3.6 Run `./mvnw test` to confirm the full test suite passes with the new template in place.

### [ ] 4.0 Add Navigation Link and i18n Messages

#### 4.0 Proof Artifact(s)

- Test: `./mvnw test` exits `BUILD SUCCESS` after the nav link and i18n changes are committed, demonstrating no regressions.
- File diff: `src/main/resources/templates/fragments/layout.html` contains a new `th:replace="~{::menuItem ('/visits/upcoming','upcoming','upcoming visits','calendar',#{upcomingVisits})}"` entry.
- File diff: `src/main/resources/messages/messages.properties` contains keys `upcomingVisits`, `upcomingVisits.subtitle`, and `upcomingVisits.emptyState`.

#### 4.0 Tasks

- [ ] 4.1 Add i18n keys to `src/main/resources/messages/messages.properties`: `upcomingVisits=Upcoming Visits`, `upcomingVisits.subtitle=Pet visits scheduled in the coming days.`, `upcomingVisits.emptyState=No upcoming visits found.`
- [ ] 4.2 Add a new `<li th:replace="~{::menuItem ('/visits/upcoming','upcoming','upcoming visits','calendar',#{upcomingVisits})}">` entry in `src/main/resources/templates/fragments/layout.html`, placed after the Veterinarians nav entry, following the existing `th:replace` menuItem pattern.
- [ ] 4.3 Update `upcomingVisits.html` to use `#{upcomingVisits}` and `#{upcomingVisits.subtitle}` for the page heading and subtitle, consistent with how `vetList.html` uses `#{vets}` and `#{vets.subtitle}`.
- [ ] 4.4 Run `./mvnw test` to confirm the full test suite passes with no regressions.

### [ ] 5.0 Write Playwright E2E Spec File (CI-only; do not execute locally)

#### 5.0 Proof Artifact(s)

- File: `e2e-tests/tests/features/upcoming-visits.spec.ts` exists and is committed to the repository with assertions covering: nav link presence, page load at `/visits/upcoming`, table column headers (Date, Pet Name, Owner Name, Description), and empty-state message.

#### 5.0 Tasks

- [ ] 5.1 Create `e2e-tests/tests/features/upcoming-visits.spec.ts` following the style of `vet-directory.spec.ts` or `visit-scheduling.spec.ts` already in the repo.
- [ ] 5.2 Add a test that navigates to the home page and clicks the "Upcoming Visits" nav link, asserting the resulting URL includes `/visits/upcoming` and the page heading is visible.
- [ ] 5.3 Add a test that navigates directly to `/visits/upcoming` and asserts the table headers "Date", "Pet Name", "Owner Name", and "Description" are visible.
- [ ] 5.4 Add a test that navigates to `/visits/upcoming?days=30` and asserts the day-window summary text contains "30".
- [ ] 5.5 Do NOT run `npm test` or start the Spring Boot server — the spec file is written only; CI validates it.
- [ ] 5.6 Verify the spec file compiles without TypeScript errors by running `npx tsc --noEmit` from `e2e-tests/` (this does not launch a browser).
