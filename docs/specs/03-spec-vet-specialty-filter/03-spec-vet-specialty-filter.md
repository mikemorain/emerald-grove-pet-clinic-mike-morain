# 03-spec-vet-specialty-filter

## Introduction/Overview

This feature adds a specialty filter control to the Vet Directory page so users can narrow the displayed veterinarian list to only vets with a given specialty. The filter is implemented as a query parameter (`specialty`) on the existing `/vets.html` endpoint, making filtered URLs bookmarkable and shareable. An "All" option restores the full list, and vets with no specialty are surfaced through a "None" filter option.

## Goals

- Allow users to filter the veterinarian list by specialty using a dropdown or link-based control on the Vet Directory page.
- Support an "All" option that shows every vet regardless of specialty.
- Support a "None" option that shows only vets with no assigned specialties.
- Implement filtering via a `specialty` query parameter so filtered URLs can be bookmarked and shared.
- Maintain backward compatibility: the page with no `specialty` parameter continues to show all vets as before.

## User Stories

- **As a pet owner**, I want to filter veterinarians by specialty so that I can quickly find a vet who covers my pet's medical needs.
- **As a clinic staff member**, I want to share a filtered vet list URL with a colleague so that they can see the same subset without reconfiguring the filter.
- **As a pet owner**, I want to see vets with no assigned specialty listed under a "None" filter option so that I am not confused about why some vets disappear when filtering.

## Demoable Units of Work

### Unit 1: Repository and Controller Filtering Logic

**Purpose:** Expose specialty-based query capability in the data and web layers so the Vet Directory can serve filtered results.

**Functional Requirements:**

- The system shall provide a `VetRepository` method that retrieves a paginated list of vets whose specialties include a given specialty name.
- The system shall provide a `VetRepository` method that retrieves a paginated list of vets who have no specialties.
- The `VetController.showVetList` method shall accept an optional `specialty` query parameter.
- When `specialty` is absent or equals `"all"`, the system shall return all vets (existing behavior).
- When `specialty` equals `"none"`, the system shall return only vets with no specialties.
- When `specialty` is any other non-blank value, the system shall return only vets whose specialties contain that name (case-insensitive match).
- The system shall add the current `specialty` filter value and the list of all available specialties to the model so the view can render the filter control.

**Proof Artifacts:**

- JUnit `VetControllerTests`: test for `GET /vets.html` with no `specialty` param returns all vets demonstrates backward compatibility.
- JUnit `VetControllerTests`: test for `GET /vets.html?specialty=radiology` returns only vets with radiology demonstrates named-specialty filtering.
- JUnit `VetControllerTests`: test for `GET /vets.html?specialty=none` returns only vets with no specialties demonstrates "None" filter.
- JUnit `VetControllerTests`: test for `GET /vets.html?specialty=all` returns all vets demonstrates "All" filter.
- JUnit `VetRepositoryTests` (or `ClinicServiceTests`): test for repository method filtering by specialty name demonstrates data-layer correctness.

### Unit 2: Vet Directory Filter UI and E2E Validation

**Purpose:** Surface the specialty filter as a visible, interactive control on the Vet Directory page and confirm end-to-end behavior through a Playwright test.

**Functional Requirements:**

- The Vet Directory Thymeleaf template shall render a filter control (dropdown or set of links) listing "All", "None", and each available specialty name.
- The filter control shall highlight the currently active filter option.
- Selecting a specialty option shall navigate to `/vets.html?specialty=<name>` (or `?specialty=none` / `?specialty=all`).
- The pagination controls shall preserve the active `specialty` query parameter across page navigation links.
- The system shall display a sensible empty-state message when no vets match the selected filter.

**Proof Artifacts:**

- Screenshot: Vet Directory page with a specialty filter control visible and one specialty selected, showing only matching vets demonstrates the UI filter is rendered and functional.
- Playwright E2E test (`vet-specialty-filter.spec.ts`): navigates to Vet Directory, selects a specialty, and asserts that only vets matching that specialty appear in the table demonstrates end-to-end filter behavior.
- Playwright E2E test: selects "None" and asserts that only vets with no specialty appear demonstrates "None" filter end-to-end.
- Playwright E2E test: selects "All" and asserts all vets reappear demonstrates "All" / reset behavior end-to-end.

## Non-Goals (Out of Scope)

1. **Multi-specialty filtering**: Selecting more than one specialty at a time is out of scope for this iteration.
2. **Full-text search**: Free-text search across vet name or specialty is not part of this feature.
3. **Client-side filtering**: Filtering is performed server-side; no JavaScript filtering of an already-loaded list is required.
4. **Persistent user preferences**: The selected filter is not stored in a cookie, session, or user profile.
5. **REST API filtering**: The `/vets` JSON endpoint is not changed to support specialty filtering in this iteration.
6. **Adding or editing specialties**: This feature is read-only with respect to specialty data.

## Design Considerations

The filter control should follow the existing Bootstrap 5 styling used throughout the application. A `<select>` dropdown or a set of anchor links (styled as buttons) are both acceptable; prefer the pattern that is simplest to render with Thymeleaf and requires no JavaScript. The active filter option should be visually distinguished (e.g., `active` CSS class or `selected` attribute). The existing pagination area at the bottom of `vetList.html` must continue to work and carry the `specialty` parameter forward.

## Repository Standards

- **Controller pattern**: Add `@RequestParam(defaultValue = "all") String specialty` to `VetController.showVetList`; follow the same style as existing `@RequestParam int page`.
- **Repository pattern**: Extend `VetRepository` with new `@Query`-annotated methods following the Spring Data JPA naming and annotation conventions already used in `OwnerRepository`.
- **Template pattern**: Modify `src/main/resources/templates/vets/vetList.html` using Thymeleaf; follow the existing `th:each`, `th:if`, `th:href`, and Bootstrap table patterns in that file.
- **Test pattern**: Add tests to `VetControllerTests` using `@WebMvcTest`, `MockMvc`, and `@MockitoBean` in the same style as existing tests; add repository tests to `ClinicServiceTests` or a new `VetRepositoryTests` class using `@DataJpaTest`.
- **E2E test pattern**: Add a new `vet-specialty-filter.spec.ts` in `e2e-tests/tests/` following the Playwright TypeScript patterns established in that directory.
- **TDD**: Write failing tests before production code for every change (RED → GREEN → REFACTOR).
- **Commit conventions**: Use conventional commits (`feat:`, `test:`, `refactor:`).
- **Coverage**: Achieve ≥ 90% line coverage for all new or modified production code.

## Technical Considerations

- **Spring Data JPA query**: Use `@Query` with JPQL to join `Vet.specialties` for named-specialty filtering. Example: `SELECT DISTINCT v FROM Vet v JOIN v.specialties s WHERE LOWER(s.name) = LOWER(:specialtyName)`. For the "none" case: `SELECT v FROM Vet v WHERE v.specialties IS EMPTY`. Both methods should accept `Pageable` for consistency with the existing `findAll(Pageable)`.
- **Caching**: The existing `@Cacheable("vets")` annotation on `VetRepository.findAll` must not be applied to the new filtered methods, because the cache key would need to include the specialty parameter. Omit `@Cacheable` from the new methods or use a keyed variant.
- **Specialty list for filter UI**: The controller must load all distinct specialties to populate the filter control. The simplest approach is to call `vetRepository.findAll()` and extract distinct specialties in memory, since specialty data is small and already cached.
- **Pagination + filter**: When rendering pagination links, the Thymeleaf template must append `&specialty=<current>` to each page link so the filter state is not lost on page changes.
- **Spring Boot version**: The project uses Spring Boot 4.0.0 with `@WebMvcTest` importing `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` (as seen in existing tests) — use the same import.
- **No extra JavaScript required**: The filter control can be a plain HTML `<form>` with a `<select>` and a submit button, or simple anchor links, both compatible with Thymeleaf server-side rendering.

## Security Considerations

- The `specialty` query parameter is a user-supplied string. It must be passed to the repository only as a bind parameter (never interpolated into raw SQL) to prevent SQL injection. Spring Data JPA `@Query` with named parameters satisfies this requirement.
- Output encoding: Thymeleaf's default output encoding prevents XSS when rendering the specialty name back into the page.
- No authentication or authorization changes are required for this feature.

## Success Metrics

1. **All JUnit tests pass**: `./mvnw test` exits 0 with new controller and repository tests covering the filter logic.
2. **Playwright E2E tests pass**: The new `vet-specialty-filter.spec.ts` suite passes against the running application.
3. **Coverage threshold met**: JaCoCo reports ≥ 90% line coverage for `VetController` and the new/modified repository methods.
4. **Backward compatibility preserved**: Visiting `/vets.html` without a `specialty` parameter continues to display all vets as before.
5. **Filtered URL is shareable**: Navigating directly to `/vets.html?specialty=radiology` (or any valid specialty) returns the correct filtered list without requiring any prior interaction.

## Open Questions

No open questions at this time. All material requirements are grounded in the issue description, the repository codebase, and established Spring Boot MVC patterns.
