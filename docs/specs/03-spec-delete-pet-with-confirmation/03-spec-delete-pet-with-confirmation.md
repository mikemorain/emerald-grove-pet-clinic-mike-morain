# 03-spec-delete-pet-with-confirmation.md

## Introduction/Overview

This feature adds the ability for a clinic user to delete a pet from an owner's record.
Deletion requires an explicit confirmation step to prevent accidental data loss.
If the pet has any visit history, deletion is blocked and a clear error message is shown
instead; this is the safest approach and avoids complex cascade decisions.

## Goals

- Provide a "Delete Pet" action link for every pet listed on the owner details page.
- Require the user to confirm the deletion before any data is removed.
- Block deletion when the pet has one or more recorded visits and display an informative
  error message.
- After a successful deletion, redirect the user to the owner details page where the
  deleted pet no longer appears.
- Cover the delete controller flow with JUnit tests and verify the full user journey
  with a Playwright end-to-end test.

## User Stories

**As a clinic staff member**, I want to delete a pet from an owner's record so that
outdated or incorrectly entered pets can be removed from the system.

**As a clinic staff member**, I want to see a confirmation page before a pet is deleted
so that I do not accidentally remove a pet I intended to keep.

**As a clinic staff member**, I want to be prevented from deleting a pet that has visit
history, with a clear error message explaining why, so that clinical records are never
silently lost.

## Demoable Units of Work

### Unit 1: Delete Button and Confirmation Page

**Purpose:** Surfaces the delete action on the owner details page and presents a
confirmation page before any data is changed.

**Functional Requirements:**

- The system shall display a "Delete Pet" link next to each pet entry on the owner
  details page (`/owners/{ownerId}`).
- The system shall provide a GET endpoint at
  `/owners/{ownerId}/pets/{petId}/delete/confirm` that renders a confirmation page
  showing the pet's name and asking the user to confirm or cancel the deletion.
- The confirmation page shall include a "Confirm Delete" button (POST to
  `/owners/{ownerId}/pets/{petId}/delete`) and a "Cancel" link that returns the user to
  the owner details page.
- The user shall be redirected to `/owners/{ownerId}` after clicking "Cancel".

**Proof Artifacts:**

- Screenshot: Owner details page showing the "Delete Pet" link alongside the existing
  "Edit Pet" and "Add Visit" links for each pet — demonstrates the delete action is
  exposed in the UI.
- Screenshot: Confirmation page at
  `/owners/{ownerId}/pets/{petId}/delete/confirm` showing the pet name and both
  action buttons — demonstrates the confirmation step exists.

### Unit 2: Successful Deletion

**Purpose:** Removes the pet from the owner's record and redirects the user back to the
updated owner details page.

**Functional Requirements:**

- The system shall provide a POST endpoint at
  `/owners/{ownerId}/pets/{petId}/delete` that deletes the specified pet when it has no
  visits.
- After a successful deletion, the system shall redirect the user to
  `/owners/{ownerId}` with a flash message (e.g., "Pet has been deleted").
- The deleted pet shall no longer appear in the pets list on the owner details page
  after the redirect.

**Proof Artifacts:**

- JUnit test: `PetControllerTests` — `testProcessDeleteFormSuccess` passes,
  verifying the POST endpoint returns a 3xx redirect to `/owners/{ownerId}` when the
  pet has no visits — demonstrates correct controller behavior.
- Playwright E2E test: Creates a new pet for an existing owner, navigates to the delete
  confirmation page, confirms deletion, and asserts the pet name is no longer visible
  on the owner details page — demonstrates the full user journey end-to-end.

### Unit 3: Blocked Deletion When Visits Exist

**Purpose:** Protects visit history by preventing deletion when a pet has one or more
recorded visits, and communicates the reason clearly to the user.

**Functional Requirements:**

- The system shall block deletion and NOT remove the pet when the pet has one or more
  visits.
- When deletion is blocked, the system shall redirect to `/owners/{ownerId}` and display
  a flash error message (e.g., "Cannot delete pet: visit history exists").
- The error message shall be displayed in the existing `alert-danger` error message
  area already present on the owner details page.
- The pet shall still appear on the owner details page after a blocked deletion attempt.

**Proof Artifacts:**

- JUnit test: `PetControllerTests` — `testProcessDeleteFormBlockedByVisits` passes,
  verifying the POST endpoint redirects without removing the pet when visits exist and
  sets the expected flash error attribute — demonstrates the guard logic.
- Screenshot: Owner details page showing the `alert-danger` error message after a
  blocked deletion attempt — demonstrates the error is surfaced in the UI.

## Non-Goals (Out of Scope)

1. **Cascade deletion of visits**: The feature will not automatically delete associated
   visits when a pet is deleted. Deletion is blocked instead.
2. **Soft delete / archive**: Pets will be hard-deleted from the database; no archived
   or inactive state is introduced.
3. **Bulk delete**: Only individual pet deletion is supported; no multi-select or
   bulk-remove capability.
4. **JavaScript modal confirmation**: The confirmation step uses a dedicated server-side
   page, not a browser-side modal or dialog.
5. **Role-based access control**: All existing authenticated (or unauthenticated, as the
   app currently runs) users may perform deletions; no new authorization layer is added.

## Design Considerations

- The "Delete Pet" link on the owner details page should sit alongside the existing
  "Edit Pet" and "Add Visit" links within each pet row's action cell — follow the
  existing link styling (plain anchor tags, no special button styling).
- The confirmation page should follow the existing Thymeleaf layout fragment
  (`fragments/layout :: layout`) used by all other pages.
- The confirmation page should clearly state the pet name so the user knows what they
  are about to delete.
- Error and success flash messages use the existing `${message}` (success) and `${error}`
  (danger) model attributes already wired into `ownerDetails.html`.

## Repository Standards

- **Controller pattern**: Follow the existing `PetController` pattern — Spring MVC
  `@Controller`, `@RequestMapping("/owners/{ownerId}")`, `@ModelAttribute` for owner
  and pet resolution, `RedirectAttributes` for flash messages.
- **Repository pattern**: Use `OwnerRepository` (JPA) for all persistence operations;
  remove the pet from the owner's `pets` collection and call `owners.save(owner)` (or
  use a dedicated `PetRepository` if one is introduced, following the same Spring Data
  JPA interface pattern).
- **View naming**: Thymeleaf template placed at
  `src/main/resources/templates/pets/confirmDeletePet.html`.
- **Test pattern**: `@WebMvcTest(PetController.class)` with `@MockitoBean` for
  repositories; use `given(...).willReturn(...)` BDD-style stubs; assert with
  `.andExpect(status().is3xxRedirection())` and `.andExpect(view().name(...))`.
- **E2E test pattern**: Playwright TypeScript test in
  `e2e-tests/tests/features/pet-management.spec.ts`; reuse existing helpers from
  `@utils/pet-factory` and `@pages/owner-page`.
- **Commit convention**: Conventional commits (`feat:`, `test:`, `refactor:`).
- **TDD**: All production code must be preceded by a failing test (Red → Green →
  Refactor).

## Technical Considerations

- **Pet removal from Owner**: `Owner` uses `CascadeType.ALL` on its `pets`
  collection. Removing a `Pet` from `owner.getPets()` and calling `owners.save(owner)`
  will instruct JPA/Hibernate to issue the DELETE for the pet row. Because `Pet` also
  declares `CascadeType.ALL` on `visits`, Hibernate will cascade-delete the visit rows
  at the database level. However, since the controller logic explicitly blocks deletion
  when visits exist, the cascade will never be triggered for pets with visits; no
  database-level constraint change is needed.
- **Visit check**: Call `pet.getVisits().isEmpty()` before removing the pet from the
  owner. Because visits are fetched `EAGER` on `Pet`, no extra query is needed.
- **Flash attributes**: Use `RedirectAttributes.addFlashAttribute("message", "...")` for
  success and `RedirectAttributes.addFlashAttribute("error", "...")` for the blocked
  case; these map directly to the existing `${message}` / `${error}` Thymeleaf
  expressions in `ownerDetails.html`.
- **HTTP method**: The confirmation GET and the delete POST follow the existing
  create/edit pattern in `PetController` (GET to show form, POST to process action).
- **Spring Boot version**: The project uses Spring Boot 4.x with `@WebMvcTest` from
  `org.springframework.boot.webmvc.test.autoconfigure`; imports must match existing
  test files.
- **No latest-standards research needed**: The implementation uses only established
  Spring MVC, Spring Data JPA, Thymeleaf, and Playwright patterns already in use in
  this repository.

## Security Considerations

- **No sensitive data in artifacts**: Pet names and owner IDs are not sensitive in this
  demo application; screenshots of the confirmation page and owner details page are safe
  proof artifacts.
- **POST for state-changing action**: The actual deletion uses HTTP POST (not GET) to
  prevent accidental deletion via link prefetching or bookmarking — this follows
  standard web security practice and matches the existing edit/create flows.
- **Owner boundary**: The controller resolves the owner by `ownerId` from the path and
  the pet by `petId` scoped to that owner (`owner.getPet(petId)`). This prevents
  cross-owner pet deletion.
- No API keys, tokens, or external credentials are involved.

## Success Metrics

1. **All existing tests continue to pass** — `./mvnw test` exits 0 with no regressions.
2. **New JUnit tests pass** — `testProcessDeleteFormSuccess` and
   `testProcessDeleteFormBlockedByVisits` are green.
3. **Playwright E2E test passes** — the delete-pet scenario in
   `pet-management.spec.ts` completes without assertion failures.
4. **Coverage** — new controller methods are covered at ≥ 90% line coverage as
   measured by JaCoCo.

## Open Questions

1. **PetRepository vs Owner cascade**: Should a dedicated `PetRepository` be introduced
   for the delete operation, or should the existing pattern of removing the pet from
   `owner.getPets()` and calling `owners.save(owner)` be used? The existing cascade
   approach is simpler and consistent with the codebase; a `PetRepository` would be
   needed only if direct deletion proves problematic with the JPA mapping. Recommend
   starting with the owner-cascade approach and introducing `PetRepository` only if
   integration tests reveal issues.
