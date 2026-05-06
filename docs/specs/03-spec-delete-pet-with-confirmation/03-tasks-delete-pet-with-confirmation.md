# 03-tasks-delete-pet-with-confirmation.md

## Relevant Files

| File | Why It Is Relevant |
|---|---|
| `src/main/java/org/springframework/samples/petclinic/owner/PetController.java` | Add GET `/delete/confirm` and POST `/delete` endpoints here. |
| `src/main/java/org/springframework/samples/petclinic/owner/Owner.java` | May need a `removePet(Pet)` helper method for cleaner deletion logic. |
| `src/main/resources/templates/pets/confirmDeletePet.html` | New Thymeleaf template for the confirmation page (create this file). |
| `src/main/resources/templates/owners/ownerDetails.html` | Add "Delete Pet" link to each pet row in the pets-and-visits table. |
| `src/test/java/org/springframework/samples/petclinic/owner/PetControllerTests.java` | Add JUnit tests for the new confirm and delete endpoints (RED phase first). |
| `e2e-tests/tests/features/pet-management.spec.ts` | Add Playwright E2E test for the full delete flow. |
| `e2e-tests/tests/pages/owner-page.ts` | May add a helper for navigating to the delete confirmation page. |

### Notes

- Unit tests must be written **before** production code (TDD RED → GREEN → REFACTOR).
- Run Java tests with: `./mvnw test -Dtest=PetControllerTests`
- Run all Java tests with: `./mvnw test`
- Run E2E tests with: `npm test` inside `e2e-tests/`
- Follow existing `@WebMvcTest` + `@MockitoBean` patterns in `PetControllerTests.java`.
- Follow existing Thymeleaf layout fragment pattern: `th:replace="~{fragments/layout :: layout (~{::body},'owners')}"`.
- Use conventional commits: `feat:`, `test:`, `refactor:`.
- Pre-commit hook runs `./mvnw test` — all tests must pass before each commit.

## Tasks

### [ ] 1.0 Add Delete Confirmation Controller Endpoints (GET confirm + POST delete)

#### 1.0 Proof Artifact(s)

- Test: `PetControllerTests` — `testInitDeleteConfirmForm` passes, asserting GET
  `/owners/1/pets/1/delete/confirm` returns HTTP 200 and renders view
  `pets/confirmDeletePet` — demonstrates the confirmation endpoint exists and resolves
  correctly.
- Test: `PetControllerTests` — `testProcessDeleteFormSuccess` passes, asserting POST
  `/owners/1/pets/1/delete` returns a 3xx redirect to `/owners/{ownerId}` with a
  `message` flash attribute when the pet has no visits — demonstrates the happy-path
  deletion controller logic.
- Test: `PetControllerTests` — `testProcessDeleteFormBlockedByVisits` passes, asserting
  POST `/owners/1/pets/1/delete` returns a 3xx redirect with an `error` flash attribute
  and does NOT call `owners.save(...)` when the pet has visits — demonstrates the guard
  logic.
- CLI: `./mvnw test -Dtest=PetControllerTests` exits 0 with all tests green.

#### 1.0 Tasks

- [ ] 1.1 **RED**: In `PetControllerTests.java`, add a failing test
  `testInitDeleteConfirmForm` that performs a GET to
  `/owners/{ownerId}/pets/{petId}/delete/confirm`, expects HTTP 200, and expects the
  view name `pets/confirmDeletePet`. Run `./mvnw test -Dtest=PetControllerTests` and
  confirm it fails with a 404 or similar error.
- [ ] 1.2 **RED**: In `PetControllerTests.java`, add a failing test
  `testProcessDeleteFormSuccess` that:
  - Sets up a mock owner with a pet that has **no visits**.
  - Performs a POST to `/owners/{ownerId}/pets/{petId}/delete`.
  - Expects a 3xx redirect and view name `redirect:/owners/{ownerId}`.
  - Run `./mvnw test -Dtest=PetControllerTests` and confirm it fails.
- [ ] 1.3 **RED**: In `PetControllerTests.java`, add a failing test
  `testProcessDeleteFormBlockedByVisits` that:
  - Sets up a mock owner with a pet that has **one or more visits**.
  - Performs a POST to `/owners/{ownerId}/pets/{petId}/delete`.
  - Expects a 3xx redirect and view name `redirect:/owners/{ownerId}`.
  - Verifies `owners.save(...)` was **never** called (use
    `verify(owners, never()).save(any())`).
  - Run `./mvnw test -Dtest=PetControllerTests` and confirm it fails.
- [ ] 1.4 **GREEN**: In `PetController.java`, add a `@GetMapping` method
  `initDeleteConfirmForm` at `/pets/{petId}/delete/confirm` that returns the view name
  `"pets/confirmDeletePet"`. The `@ModelAttribute` methods already provide `owner` and
  `pet` to the model.
- [ ] 1.5 **GREEN**: In `PetController.java`, add a `@PostMapping` method
  `processDeleteForm` at `/pets/{petId}/delete` that:
  - Checks `pet.getVisits().isEmpty()`.
  - If empty: removes the pet from `owner.getPets()`, calls `owners.save(owner)`, adds
    flash attribute `message` = `"Pet has been deleted"`, and redirects to
    `redirect:/owners/{ownerId}`.
  - If not empty: adds flash attribute `error` =
    `"Cannot delete pet: visit history exists"` and redirects to
    `redirect:/owners/{ownerId}` without modifying data.
- [ ] 1.6 **REFACTOR**: Review both new methods for clarity and duplication. Extract a
  helper method `removePet(Owner owner, Pet pet)` in `Owner.java` if it improves
  readability. Ensure `./mvnw test -Dtest=PetControllerTests` still passes.

### [ ] 2.0 Add Confirmation Page Thymeleaf Template

#### 2.0 Proof Artifact(s)

- Screenshot: Browser at `/owners/{ownerId}/pets/{petId}/delete/confirm` showing the
  pet name, a "Confirm Delete" button (POST form), and a "Cancel" link — demonstrates
  the confirmation page renders with correct content and both actions are available.
- Screenshot: Owner details page at `/owners/{ownerId}` after clicking Cancel from the
  confirmation page, showing no changes — demonstrates the cancel path works.

#### 2.0 Tasks

- [ ] 2.1 Create the file
  `src/main/resources/templates/pets/confirmDeletePet.html`. Use the same Thymeleaf
  layout fragment as other pages:
  `th:replace="~{fragments/layout :: layout (~{::body},'owners')}"`.
- [ ] 2.2 In the template body, display the pet name using `${pet.name}` so the user
  knows which pet they are about to delete.
- [ ] 2.3 Add a POST form with `th:action="@{__${owner.id}__/pets/__${pet.id}__/delete}"` and `method="post"`. Inside the form, add a submit button labelled "Confirm Delete".
- [ ] 2.4 Add a "Cancel" anchor link with
  `th:href="@{/owners/__${owner.id}__}"` that returns the user to the owner details
  page.
- [ ] 2.5 Start the application locally with `./mvnw spring-boot:run`, navigate to an
  owner's confirmation URL, take a screenshot showing the pet name, confirm button, and
  cancel link. Save the screenshot as the proof artifact.

### [ ] 3.0 Add Delete Button to Owner Details Page

#### 3.0 Proof Artifact(s)

- Screenshot: Owner details page (`/owners/{ownerId}`) showing a "Delete Pet" link next
  to the "Edit Pet" and "Add Visit" links for each pet row — demonstrates the action is
  exposed in the UI.

#### 3.0 Tasks

- [ ] 3.1 Open `src/main/resources/templates/owners/ownerDetails.html`. Locate the
  `<tr>` inside the inner `<table>` that contains the "Edit Pet" and "Add Visit" links
  (the `<td>` at the bottom of each pet row).
- [ ] 3.2 Add a third `<td>` (or add to the existing action `<td>`) with an anchor link:
  ```html
  <a th:href="@{__${owner.id}__/pets/__${pet.id}__/delete/confirm}">Delete Pet</a>
  ```
  Place it alongside the existing "Edit Pet" and "Add Visit" links.
- [ ] 3.3 Verify the page renders correctly by running `./mvnw spring-boot:run`, opening
  an owner's detail page, and confirming the "Delete Pet" link appears for each pet.
  Take a screenshot as the proof artifact.

### [ ] 4.0 Add Blocked-Deletion Error Path (Pets With Visits)

#### 4.0 Proof Artifact(s)

- Test: `PetControllerTests` — `testProcessDeleteFormBlockedByVisits` passes (covered
  in Task 1.0; listed here for traceability to the error-path functional requirement).
- Screenshot: Owner details page showing the red `alert-danger` error message "Cannot
  delete pet: visit history exists" after a blocked deletion attempt — demonstrates the
  error surfaces in the UI via the existing flash-attribute mechanism.

#### 4.0 Tasks

- [ ] 4.1 Confirm that `ownerDetails.html` already contains the `th:if="${error}"` block
  rendering the `alert-danger` div. (It does — this is pre-existing; no template change
  needed for the error display itself.)
- [ ] 4.2 Verify end-to-end manually: using the running application, navigate to an
  owner that has a pet **with visits** (e.g., owner 1, pet "Leo" in sample data), click
  "Delete Pet", click "Confirm Delete" on the confirmation page, and verify the red
  error banner appears on the owner details page and the pet is still listed.
- [ ] 4.3 Take a screenshot of the owner details page showing the red error message as
  the proof artifact.
- [ ] 4.4 Run `./mvnw test -Dtest=PetControllerTests` and confirm
  `testProcessDeleteFormBlockedByVisits` is green.

### [ ] 5.0 Add Playwright E2E Test for Pet Deletion Flow

#### 5.0 Proof Artifact(s)

- Test: `e2e-tests/tests/features/pet-management.spec.ts` — `can delete a pet without
  visits and verify removal from owner details` passes in `npm test` — demonstrates the
  full user journey end-to-end from pet creation through deletion and UI verification.
- CLI: `npm test` in `e2e-tests/` exits 0 with the new test listed as passed.

#### 5.0 Tasks

- [ ] 5.1 Open `e2e-tests/tests/features/pet-management.spec.ts`. Add a new test inside
  the existing `test.describe('Pet Management', ...)` block named `'can delete a pet
  without visits and verify removal from owner details'`.
- [ ] 5.2 In the test:
  - Use `createPet()` from `@utils/pet-factory` to generate a unique pet name.
  - Navigate to a known owner (e.g., "Betty Davis") using `OwnerPage.openFindOwners()`
    and `openOwnerDetailsByName`.
  - Click "Add New Pet", fill in the pet form with the generated pet data, and submit.
  - Verify the pet name appears on the owner details page.
- [ ] 5.3 Continue the test: locate the "Delete Pet" link for the newly created pet row
  (use `page.locator('tr').filter({ has: page.locator('dd', { hasText: pet.name }) })` to scope to the pet row, then click the "Delete Pet" link within it).
- [ ] 5.4 On the confirmation page, assert the pet name is visible, then click "Confirm
  Delete".
- [ ] 5.5 Assert the redirect lands back on the owner details page
  (`/owners/{ownerId}`), assert the pet name is **no longer visible**, and assert the
  success flash message is visible (e.g., "Pet has been deleted").
- [ ] 5.6 Run `npm test` inside `e2e-tests/` and confirm the new test passes. Save
  the CLI output as the proof artifact.
