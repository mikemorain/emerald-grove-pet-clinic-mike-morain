# 03-tasks-prevent-duplicate-owner-creation.md

## Relevant Files

| File | Why It Is Relevant |
| --- | --- |
| `src/main/java/org/springframework/samples/petclinic/owner/OwnerRepository.java` | Add `findByFirstNameAndLastNameAndTelephone` derived query method. |
| `src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java` | Add duplicate guard in `processCreationForm` before calling `owners.save`. |
| `src/main/resources/templates/owners/createOrUpdateOwnerForm.html` | Add global-error display block so the duplicate error message surfaces in the UI. |
| `src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java` | Add `testProcessCreationFormDuplicateOwner` test; update `@BeforeEach` to stub the new repository method. |
| `e2e-tests/tests/features/owner-duplicate.spec.ts` | New Playwright E2E spec that creates an owner, re-submits identical data, and asserts the error message. |
| `e2e-tests/tests/pages/owner-page.ts` | May need a helper to read a global error message from the form page. |

### Notes

- All Java production code changes must be preceded by a failing test (RED phase) per AGENTS.md strict TDD policy.
- Run tests with `./mvnw test` from the project root.
- Run E2E tests from `e2e-tests/` with `npm test`.
- Pre-commit hook runs `./mvnw test` automatically — all Java tests must pass before each commit.
- Follow Arrange-Act-Assert for JUnit tests; use `@WebMvcTest` + `@MockitoBean` pattern matching `OwnerControllerTests`.
- Conventional commit style: `test:`, `feat:`, `refactor:`.

## Tasks

### [x] 1.0 Write failing JUnit MockMvc test for duplicate owner detection (RED phase)

#### 1.0 Proof Artifact(s)

- Test: `./mvnw test -Dtest=OwnerControllerTests#testProcessCreationFormDuplicateOwner` fails with a compilation error or assertion failure, demonstrating the RED phase is established before any production code is written.

#### 1.0 Tasks

- [x] 1.1 In `OwnerControllerTests.java`, add a stub in `@BeforeEach` for the new repository method `findByFirstNameAndLastNameAndTelephone` returning `Optional.empty()` (so existing tests continue to compile and pass once the method exists).
- [x] 1.2 Add test method `testProcessCreationFormDuplicateOwner` that stubs `findByFirstNameAndLastNameAndTelephone` to return `Optional.of(george())`, performs a POST to `/owners/new` with matching data, and asserts: HTTP 200, view name `owners/createOrUpdateOwnerForm`, and a global model error on `owner`.
- [x] 1.3 Verify the test fails (compilation error or assertion failure) because the repository method and controller guard do not exist yet. Confirm RED phase.

### [x] 2.0 Extend OwnerRepository with derived query method (GREEN phase — data layer)

#### 2.0 Proof Artifact(s)

- Test: `./mvnw test -Dtest=OwnerControllerTests` compiles successfully (no `NoSuchMethodError` or compilation failure for the repository stub), demonstrating the repository method is now present and the test can reach the assertion phase.

#### 2.0 Tasks

- [x] 2.1 Add `Optional<Owner> findByFirstNameAndLastNameAndTelephone(String firstName, String lastName, String telephone);` to `OwnerRepository.java` with a Javadoc comment explaining its purpose.
- [x] 2.2 Run `./mvnw test -Dtest=OwnerControllerTests` and confirm the new duplicate test still fails on the assertion (not compilation) — the stub compiles but the controller has not yet implemented the guard.

### [ ] 3.0 Implement duplicate guard in OwnerController (GREEN phase — controller layer)

#### 3.0 Proof Artifact(s)

- Test: `./mvnw test -Dtest=OwnerControllerTests` passes all tests including `testProcessCreationFormDuplicateOwner`, demonstrating the controller guard correctly rejects duplicates and existing tests remain green.

#### 3.0 Tasks

- [ ] 3.1 In `OwnerController.processCreationForm`, after the `result.hasErrors()` check, call `owners.findByFirstNameAndLastNameAndTelephone(owner.getFirstName(), owner.getLastName(), owner.getTelephone())`.
- [ ] 3.2 If a matching owner is found, call `result.reject("duplicate", "An owner with this name and telephone number already exists.")` and return `VIEWS_OWNER_CREATE_OR_UPDATE_FORM` without calling `owners.save`.
- [ ] 3.3 Run `./mvnw test -Dtest=OwnerControllerTests` and confirm all tests pass (GREEN phase achieved).

### [ ] 4.0 Display global error message in the create-owner form template

#### 4.0 Proof Artifact(s)

- Test: `./mvnw test` (full suite) passes, demonstrating no regressions from the template change.
- Screenshot: `e2e-tests/test-results/artifacts/owner-duplicate-error.png` shows the text "An owner with this name and telephone number already exists." displayed on the create-owner form.

#### 4.0 Tasks

- [ ] 4.1 In `createOrUpdateOwnerForm.html`, add a global-error display block (e.g., `<div th:if="${#fields.hasGlobalErrors()}">` ... `<p th:each="err : ${#fields.globalErrors()}" th:text="${err}">` ...) directly above the form fields so duplicate errors are visible to users.
- [ ] 4.2 Run `./mvnw test` (full suite) to confirm no regressions.

### [ ] 5.0 Write and pass Playwright E2E test for duplicate owner submission

#### 5.0 Proof Artifact(s)

- Test: `npm test -- --grep "duplicate"` (run from `e2e-tests/`) passes, demonstrating the full browser journey — create owner, attempt duplicate, error message visible — works end-to-end.
- Screenshot: captured by the test at `e2e-tests/test-results/artifacts/owner-duplicate-error.png` shows the error message text on screen.

#### 5.0 Tasks

- [ ] 5.1 Create `e2e-tests/tests/features/owner-duplicate.spec.ts` with a `test.describe('Owner Duplicate Prevention')` block.
- [ ] 5.2 In the test, use `createOwner()` from `@utils/data-factory` to generate a unique owner object, fill and submit the create-owner form via `OwnerPage`, and assert the owner detail page loads (confirming the first submission succeeded).
- [ ] 5.3 Navigate back to `/owners/new`, fill the form with the identical owner data, submit, and assert that the page still shows the create-owner form (no redirect) and contains the text `"An owner with this name and telephone number already exists."`.
- [ ] 5.4 Capture a screenshot to `testInfo.outputPath('owner-duplicate-error.png')` immediately after asserting the error message.
- [ ] 5.5 Run `npm test -- --grep "duplicate"` from `e2e-tests/` and confirm the test passes.
