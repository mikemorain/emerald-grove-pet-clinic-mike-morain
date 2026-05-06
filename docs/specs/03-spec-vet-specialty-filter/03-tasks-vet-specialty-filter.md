# 03-tasks-vet-specialty-filter

## Relevant Files

| File | Why It Is Relevant |
| --- | --- |
| `src/main/java/org/springframework/samples/petclinic/vet/VetRepository.java` | Add new JPQL `@Query` methods for filtering by specialty name and for vets with no specialties. |
| `src/main/java/org/springframework/samples/petclinic/vet/VetController.java` | Add `specialty` query param to `showVetList`; load specialty list for filter UI; route to correct repository method. |
| `src/main/resources/templates/vets/vetList.html` | Add specialty filter control (dropdown or links); preserve `specialty` param in pagination links; add empty-state message. |
| `src/test/java/org/springframework/samples/petclinic/vet/VetControllerTests.java` | Add MockMvc tests for each filter scenario (all, none, named specialty, absent param). |
| `src/test/java/org/springframework/samples/petclinic/vet/VetRepositoryTests.java` | New `@DataJpaTest` class testing the two new repository query methods against H2 seed data. |
| `e2e-tests/tests/features/vet-specialty-filter.spec.ts` | New Playwright spec: filter by specialty, filter by None, reset to All. |
| `e2e-tests/tests/pages/vet-page.ts` | Extend page object with filter control locators and `filterBySpecialty()` helper. |

### Notes

- Java tests run with `./mvnw test` from the project root.
- E2E tests run with `npm test` from `e2e-tests/` (requires running app on port 8080).
- Follow strict TDD: write the failing test first, then the minimum production code to pass it, then refactor.
- The pre-commit hook runs `./mvnw test`; all Java tests must pass before each commit.
- Use conventional commits (`feat:`, `test:`, `refactor:`).

## Tasks

### [ ] 1.0 Add Specialty Filter to VetRepository (TDD — RED→GREEN→REFACTOR)

**Purpose:** Provide data-layer methods that return paginated vets filtered by a specialty name or by having no specialties, so the controller can delegate to them.

#### 1.0 Proof Artifact(s)

- Test: `VetRepositoryTests` passes with `./mvnw test -Dtest=VetRepositoryTests` demonstrating both new query methods return correct results against H2 seed data (e.g., `findBySpecialtyName("radiology", pageable)` returns 2 vets; `findWithNoSpecialties(pageable)` returns 1 vet based on seed data).

#### 1.0 Tasks

- [ ] 1.1 Write failing `@DataJpaTest` class `VetRepositoryTests` with test `shouldFindVetsBySpecialtyName` that calls a not-yet-existing method `findBySpecialtyName(String, Pageable)` and asserts the correct seeded vets are returned (RED).
- [ ] 1.2 Write failing test `shouldFindVetsWithNoSpecialties` in `VetRepositoryTests` that calls a not-yet-existing method `findWithNoSpecialties(Pageable)` and asserts only vets with empty specialty sets are returned (RED).
- [ ] 1.3 Add `findBySpecialtyName(String specialtyName, Pageable pageable)` with a JPQL `@Query` to `VetRepository` using a JOIN on `specialties` with a case-insensitive name match — make both tests in 1.1 and 1.2 pass (GREEN).
- [ ] 1.4 Add `findWithNoSpecialties(Pageable pageable)` with a JPQL `@Query` selecting vets where `specialties IS EMPTY` to `VetRepository` (GREEN).
- [ ] 1.5 Refactor query methods for clarity (rename variables, add Javadoc), re-run tests to confirm they remain green (REFACTOR).

---

### [ ] 2.0 Update VetController to Accept and Route Specialty Filter (TDD — RED→GREEN→REFACTOR)

**Purpose:** Make the `/vets.html` endpoint accept a `specialty` query parameter and return the appropriate filtered vet list, while also exposing all available specialties to the view model.

#### 2.0 Proof Artifact(s)

- Test: `VetControllerTests` passes with `./mvnw test -Dtest=VetControllerTests` demonstrating:
  - `GET /vets.html` (no param) → all vets returned (backward compatibility).
  - `GET /vets.html?specialty=all` → all vets returned.
  - `GET /vets.html?specialty=radiology` → only radiology vets returned.
  - `GET /vets.html?specialty=none` → only vets with no specialties returned.
  - Model contains `specialtyFilter` and `allSpecialties` attributes in all cases.

#### 2.0 Tasks

- [ ] 2.1 Write failing MockMvc test `testShowVetListNoFilter` in `VetControllerTests` asserting `GET /vets.html` with no `specialty` param returns HTTP 200, `listVets` model attribute contains all vets, and the existing mock setup remains valid (RED — confirms backward compatibility test exists before code change).
- [ ] 2.2 Write failing test `testShowVetListFilterBySpecialty` asserting `GET /vets.html?specialty=radiology` returns only radiology vets — this test will fail because `showVetList` does not yet accept the param (RED).
- [ ] 2.3 Write failing test `testShowVetListFilterByNone` asserting `GET /vets.html?specialty=none` returns only vets with no specialties (RED).
- [ ] 2.4 Write failing test `testShowVetListFilterByAll` asserting `GET /vets.html?specialty=all` returns all vets (RED).
- [ ] 2.5 Write failing test `testModelContainsSpecialtyFilterAttributes` asserting model has `specialtyFilter` (current filter value) and `allSpecialties` (list of specialty names) for any request (RED).
- [ ] 2.6 Add `@RequestParam(defaultValue = "all") String specialty` to `showVetList` in `VetController`; update `findPaginated` to branch on the `specialty` value and call the appropriate repository method; add `specialtyFilter` and `allSpecialties` to the model — make all new controller tests pass (GREEN).
- [ ] 2.7 Update `VetControllerTests` mock setup to stub the two new repository methods using `@MockitoBean` and `given(...)` so all tests compile and pass.
- [ ] 2.8 Refactor controller: extract a private `loadSpecialties()` helper; ensure no duplication; re-run tests (REFACTOR).

---

### [ ] 3.0 Add Specialty Filter Control to vetList.html Template

**Purpose:** Render a visible filter control on the Vet Directory page so users can select a specialty, navigate to a filtered view, and see pagination links that preserve the active filter.

#### 3.0 Proof Artifact(s)

- Screenshot: `test-results/artifacts/vet-specialty-filter/filtered-radiology.png` showing the Vet Directory with the specialty filter control visible, "radiology" selected/active, and only radiology vets in the table demonstrates the UI filter is rendered and functional.

#### 3.0 Tasks

- [ ] 3.1 Add a filter control section above the vet table in `vetList.html`: a `<form>` with a `<select>` listing "All", "None", and each specialty from `${allSpecialties}`, with the currently active option pre-selected using `th:selected`; a submit button navigates to `?specialty=<value>`.
- [ ] 3.2 Add `th:classappend` or `th:selected` to highlight the active filter option (matches `${specialtyFilter}`).
- [ ] 3.3 Update each pagination link in `vetList.html` to append `&specialty=${specialtyFilter}` so the filter is preserved when paging through results.
- [ ] 3.4 Add an empty-state row `<tr><td colspan="2">No veterinarians found for the selected specialty.</td></tr>` shown when `${listVets}` is empty using `th:if`.
- [ ] 3.5 Start the app locally (`./mvnw spring-boot:run`) and take a screenshot of `/vets.html?specialty=radiology` confirming only the two radiology vets appear and the filter control shows "radiology" as active; save screenshot to `test-results/artifacts/vet-specialty-filter/filtered-radiology.png`.

---

### [ ] 4.0 Add Playwright E2E Tests for Specialty Filter (TDD — RED→GREEN→REFACTOR)

**Purpose:** Verify end-to-end filter behavior through a real browser, covering all three filter modes (named specialty, None, All), and provide the required E2E proof artifact for the spec.

#### 4.0 Proof Artifact(s)

- Test: `npm test -- --grep "Vet Specialty Filter"` from `e2e-tests/` passes with all three filter scenarios green, demonstrating end-to-end filter behavior against the running app.
- Screenshot: `test-results/artifacts/vet-specialty-filter-e2e/after-radiology-filter.png` captured inside the test demonstrates the filtered UI state is observable.

#### 4.0 Tasks

- [ ] 4.1 Extend `VetPage` in `e2e-tests/tests/pages/vet-page.ts` with locators for the filter control (`specialtyFilter()` → `<select>` or equivalent) and a `filterBySpecialty(specialty: string)` method that selects the option and submits.
- [ ] 4.2 Write failing Playwright spec `e2e-tests/tests/features/vet-specialty-filter.spec.ts` with test `'shows only matching vets when filtering by specialty'` that opens the Vet Directory, calls `filterBySpecialty('radiology')`, and asserts all displayed rows contain "radiology" in the specialty cell — run the spec and confirm it fails with "element not found" or similar (RED).
- [ ] 4.3 Write failing test `'shows only vets with no specialty when filtering by None'` that calls `filterBySpecialty('none')` and asserts all displayed rows show "none" in the specialty cell (RED).
- [ ] 4.4 Write failing test `'shows all vets when selecting All after a specialty filter'` that applies a specialty filter, then selects "all", and asserts the row count equals the total seeded vet count (RED).
- [ ] 4.5 Verify the app is running and the template changes from Task 3 are in place; run `npm test -- --grep "Vet Specialty Filter"` and confirm all three E2E tests now pass (GREEN) — capture screenshot inside the radiology filter test with `page.screenshot({ path: testInfo.outputPath('after-radiology-filter.png') })`.
- [ ] 4.6 Refactor page object helpers for clarity; re-run full E2E suite with `npm test` to confirm no regressions (REFACTOR).
