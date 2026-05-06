# 03-tasks-owner-search-by-phone-city.md

## Relevant Files

| File | Why It Is Relevant |
| --- | --- |
| `src/main/java/org/springframework/samples/petclinic/owner/OwnerRepository.java` | Add multi-field query method `findByFilters(lastName, telephone, city, pageable)` |
| `src/test/java/org/springframework/samples/petclinic/service/ClinicServiceTests.java` | Add `@DataJpaTest` tests for the new repository method (RED phase first) |
| `src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java` | Update `processFindForm` and helper to pass telephone + city to the new query |
| `src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java` | Add `@WebMvcTest` tests for telephone/city controller paths (RED phase first) |
| `src/main/resources/templates/owners/findOwners.html` | Add telephone and city input fields to the search form |
| `src/main/resources/messages/messages.properties` | Add `home.findOwners.help` update and `telephone.search.invalid` key if needed |
| `e2e-tests/tests/features/owner-search-by-phone-city.spec.ts` | New Playwright E2E test: create owner then find by telephone / city |
| `e2e-tests/tests/pages/owner-page.ts` | Add `searchByTelephone`, `searchByCity`, and `fillSearchTelephone` helpers |
| `docs/specs/03-spec-owner-search-by-phone-city/03-proofs/` | Directory for screenshot proof artifacts |

### Notes

- All production-code tasks require a failing test written first (TDD RED phase).
- Run tests with `./mvnw test` from the repository root.
- E2E tests run with `cd e2e-tests && npm test` (requires the Spring Boot app running on port 8080).
- Commits must pass the `maven-test-check` pre-commit hook; every commit needs all JUnit tests green.
- Follow conventional commit style: `test:`, `feat:`, `refactor:`.
- The `Owner` entity already has `telephone` and `city` fields — no entity changes are needed.
- Telephone search uses **exact match** (per Open Question resolution); city uses **prefix match**.
- Multiple non-empty filters use **AND logic** (per Open Question resolution).

## Tasks

### [ ] 1.0 Repository: Multi-field Owner Query (TDD)

#### 1.0 Proof Artifact(s)

- Test: `ClinicServiceTests` — new test methods `shouldFindOwnersByTelephone`,
  `shouldFindOwnersByCity`, `shouldFindOwnersByLastNameAndCity`, and
  `shouldReturnAllOwnersWhenAllFiltersEmpty` pass with `./mvnw test -Dtest=ClinicServiceTests`
  demonstrates correct multi-field database filtering.
- CLI: `./mvnw test -Dtest=ClinicServiceTests` exits 0 demonstrates repository layer is correct.

#### 1.0 Tasks

- [ ] 1.1 **RED** — In `ClinicServiceTests`, write a failing test `shouldFindOwnersByTelephone`
  that calls a not-yet-existing `owners.findByFilters("", "6085551023", "", pageable)` and
  asserts at least one owner is returned whose telephone equals `"6085551023"`.
- [ ] 1.2 **RED** — Write a failing test `shouldFindOwnersByCity` that calls
  `owners.findByFilters("", "", "Madison", pageable)` and asserts owners from Madison are
  returned.
- [ ] 1.3 **RED** — Write a failing test `shouldFindOwnersByLastNameAndCity` that calls
  `owners.findByFilters("Franklin", "", "Madison", pageable)` and asserts exactly one owner
  is returned.
- [ ] 1.4 **RED** — Write a failing test `shouldReturnAllOwnersWhenAllFiltersEmpty` that calls
  `owners.findByFilters("", "", "", pageable)` and asserts it returns all owners (count ≥ 1).
- [ ] 1.5 **GREEN** — Add `Page<Owner> findByFilters(String lastName, String telephone,
  String city, Pageable pageable)` to `OwnerRepository` with a `@Query` JPQL annotation
  using optional AND conditions (`(:lastName = '' OR LOWER(o.lastName) LIKE ...)`-style).
  Use exact match for telephone: `(:telephone = '' OR o.telephone = :telephone)`.
  Use prefix match for city: `(:city = '' OR LOWER(o.city) LIKE LOWER(CONCAT(:city,'%')))`.
- [ ] 1.6 **REFACTOR** — Verify all four new tests pass; clean up JPQL for readability;
  add JavaDoc to the new repository method.
- [ ] 1.7 Commit with message `test: add repository tests for multi-field owner search` then
  `feat: add findByFilters query to OwnerRepository`.

---

### [ ] 2.0 Controller: Wire Multi-field Search + Telephone Validation (TDD)

#### 2.0 Proof Artifact(s)

- Test: `OwnerControllerTests` — new test methods `testProcessFindFormByTelephone`,
  `testProcessFindFormByCity`, `testProcessFindFormInvalidTelephone`, and
  `testProcessFindFormNoOwnersFoundByTelephone` pass with
  `./mvnw test -Dtest=OwnerControllerTests`
  demonstrates controller routing and validation logic.
- CLI: `./mvnw test -Dtest=OwnerControllerTests` exits 0.

#### 2.0 Tasks

- [ ] 2.1 **RED** — In `OwnerControllerTests.setup()`, add mock stub:
  `given(owners.findByFilters(eq(""), eq("6085551023"), eq(""), any(Pageable.class)))`
  returning a page with `george()`.
- [ ] 2.2 **RED** — Write failing test `testProcessFindFormByTelephone`: GET `/owners?page=1`
  with param `telephone=6085551023` expects redirect to `/owners/1`.
- [ ] 2.3 **RED** — Add stub for city search and write failing test `testProcessFindFormByCity`:
  GET `/owners?page=1` with param `city=Madison` expects `ownersList` view (multiple results).
- [ ] 2.4 **RED** — Write failing test `testProcessFindFormInvalidTelephone`: GET `/owners?page=1`
  with param `telephone=123` (not 10 digits) expects status 200, view `owners/findOwners`, and
  a field error on `telephone`.
- [ ] 2.5 **RED** — Write failing test `testProcessFindFormNoOwnersFoundByTelephone`: GET
  `/owners?page=1` with param `telephone=0000000000` (no match) expects view `owners/findOwners`
  and a field error.
- [ ] 2.6 **GREEN** — Update `OwnerController.processFindForm`:
  - Read `owner.getTelephone()` and `owner.getCity()` from the model-bound object.
  - Add a private helper `isValidSearchTelephone(String tel)` that returns true when tel is
    blank OR matches `\d{10}`.
  - When telephone is non-blank and fails the helper, call `result.rejectValue("telephone",
    "invalid", "Telephone must be a 10-digit number")` and return `owners/findOwners`.
  - Replace the call to `findPaginatedForOwnersLastName` with a new private method
    `findPaginatedForOwners(page, lastName, telephone, city)` that delegates to
    `owners.findByFilters(...)`.
- [ ] 2.7 **REFACTOR** — Rename `findPaginatedForOwnersLastName` to `findPaginatedForOwners`
  (or add the new overload); ensure clean code; add JavaDoc to the new helper.
- [ ] 2.8 Commit: `test: add controller tests for telephone and city search params` then
  `feat: wire telephone and city filters in OwnerController`.

---

### [ ] 3.0 UI: Update Find Owners Form (Thymeleaf)

#### 3.0 Proof Artifact(s)

- Screenshot: `docs/specs/03-spec-owner-search-by-phone-city/03-proofs/find-owners-form.png`
  showing the form with Last Name, Telephone, and City input fields demonstrates UI change.
- Test: existing `testInitFindForm` in `OwnerControllerTests` continues to pass
  (no regression) demonstrates backward compatibility.

#### 3.0 Tasks

- [ ] 3.1 Open `src/main/resources/templates/owners/findOwners.html`. After the existing
  Last Name `div.control-group`, add a new `div.form-group > div.control-group` for
  Telephone:
  - Label: `th:text="#{telephone}"`, `for="telephone"`
  - Input: `th:field="*{telephone}"`, `size="20"`, `maxlength="10"`, `id="telephone"`
  - Error display block: `<div th:if="${#fields.hasErrors('telephone')}">` with
    `<p th:each="err : ${#fields.errors('telephone')}" th:text="${err}">`.
- [ ] 3.2 After the Telephone group, add a City `div.control-group`:
  - Label: `th:text="#{city}"`, `for="city"`
  - Input: `th:field="*{city}"`, `size="30"`, `maxlength="80"`, `id="city"`
- [ ] 3.3 Update the helper text paragraph `th:text="#{home.findOwners.help}"` in
  `messages.properties` to read:
  `home.findOwners.help=Search by last name, telephone, and/or city to locate an owner record.`
- [ ] 3.4 Run the application locally with `./mvnw spring-boot:run`, navigate to
  `http://localhost:8080/owners/find`, and take a screenshot saved to
  `docs/specs/03-spec-owner-search-by-phone-city/03-proofs/find-owners-form.png`.
- [ ] 3.5 Update pagination links in `ownersList.html` to preserve `telephone` and `city`
  query parameters. Change `@{'/owners?page=' + ${i}}` style hrefs to include the current
  filter params (e.g., via Thymeleaf `@{/owners(page=${i},lastName=${param.lastName},
  telephone=${param.telephone},city=${param.city})}`). Add a controller test
  `testProcessFindFormPaginationPreservesFilters` verifying page-2 requests with telephone
  and city params still call `findByFilters` with those values.
- [ ] 3.6 Commit: `feat: add telephone and city fields to Find Owners form`.

---

### [ ] 4.0 Playwright E2E: Create Owner and Find by Telephone / City

#### 4.0 Proof Artifact(s)

- Test: `e2e-tests/tests/features/owner-search-by-phone-city.spec.ts` passes (all scenarios
  green) with `cd e2e-tests && npm test -- --grep "Owner Search by Phone and City"`
  demonstrates the complete create-then-find E2E flow.
- Screenshot: `docs/specs/03-spec-owner-search-by-phone-city/03-proofs/find-by-telephone-results.png`
  from the Playwright run demonstrates search results filtered by telephone.
- Screenshot: `docs/specs/03-spec-owner-search-by-phone-city/03-proofs/find-by-city-results.png`
  demonstrates search results filtered by city.
- Screenshot: `docs/specs/03-spec-owner-search-by-phone-city/03-proofs/telephone-validation-error.png`
  demonstrates the inline validation error on the search form.

#### 4.0 Tasks

- [ ] 4.1 Add helpers to `e2e-tests/tests/pages/owner-page.ts`:
  - `async searchByTelephone(telephone: string)`: fills `input#telephone` and clicks
    "Find Owner".
  - `async searchByCity(city: string)`: fills `input#city` and clicks "Find Owner".
  - `async fillSearchTelephone(telephone: string)`: fills only `input#telephone` (for
    invalid-input test without clicking submit).
- [ ] 4.2 Create `e2e-tests/tests/features/owner-search-by-phone-city.spec.ts` with these
  scenarios (initially failing — RED):
  - `creates an owner then finds them by telephone`: create owner with a known unique
    telephone, search by telephone, assert owner appears in results table.
  - `creates an owner then finds them by city`: create owner with a distinct city, search
    by that city, assert owner appears.
  - `shows validation error for invalid telephone on search form`: enter `123` in the
    telephone search field, submit, assert validation message is visible.
- [ ] 4.3 Run `cd e2e-tests && npm test -- --grep "Owner Search by Phone and City"` to
  confirm tests fail (RED phase confirmed).
- [ ] 4.4 Verify the tests now pass (GREEN) after Tasks 1–3 are complete. Capture screenshots
  using `testInfo.outputPath(...)` or `page.screenshot(...)` pointing to the `03-proofs/`
  directory.
- [ ] 4.5 Commit: `test: add Playwright E2E tests for owner search by telephone and city`.

---

### [ ] 5.0 Full Test-Suite Verification and Proof Artifact Collection

#### 5.0 Proof Artifact(s)

- CLI: `./mvnw test` exits 0 (all JUnit tests green) demonstrates no regressions.
- CLI: `./mvnw test jacoco:report` generates coverage report; line coverage for
  `OwnerController` and `OwnerRepository` ≥ 90% demonstrates coverage standard met.
- File: `target/site/jacoco/index.html` (generated locally) confirms coverage.

#### 5.0 Tasks

- [ ] 5.1 Run `./mvnw test` and confirm all tests pass.
- [ ] 5.2 Run `./mvnw test jacoco:report` and open `target/site/jacoco/index.html` to verify
  ≥ 90% line coverage on `OwnerController` and `OwnerRepository`.
- [ ] 5.3 If coverage is below 90%, add additional unit tests to close the gap (follow
  RED→GREEN for each).
- [ ] 5.4 Confirm all proof screenshots exist in
  `docs/specs/03-spec-owner-search-by-phone-city/03-proofs/`.
- [ ] 5.5 Create a final commit: `chore: collect proof artifacts for spec-03 owner search`.
