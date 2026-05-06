# 03-spec-friendly-404-not-found.md

## Introduction/Overview

When a user navigates to a URL for an owner or pet that does not exist (e.g., `/owners/9999`),
the application currently throws an unhandled `IllegalArgumentException` that reaches the
user as a raw error page or HTTP 500 response. This feature replaces that behavior with a
structured HTTP 404 response that renders a friendly, branded "not found" page — protecting
users from seeing stack traces or internal details and giving them a clear path back to the
Find Owners search.

## Goals

- Return HTTP 404 (not 500) when an owner or pet ID is not found in the database.
- Render a user-friendly Thymeleaf template (`error/notFound.html`) that displays
  "The requested resource was not found." and a link back to `/owners`.
- Centralize the 404 handling in a single `@ControllerAdvice` so no individual controller
  needs to be modified for error-code concerns.
- Expose zero stack trace or internal exception detail to the browser.
- Provide a JUnit MockMvc test proving the `GET /owners/9999` path returns 404 and the
  correct view name.
- Provide a Playwright E2E spec (not executed locally; CI-only) that navigates to a
  non-existent owner URL and asserts the friendly message is visible.

## User Stories

- **As a clinic user**, I want to see a clear, friendly message when I follow a broken
  owner or pet link so that I understand the record is missing and know how to get back
  to searching.
- **As a clinic user**, I want a direct link back to Find Owners from the not-found page
  so that I do not have to use the browser back button or guess the correct URL.
- **As a clinic operator**, I want the application to return HTTP 404 (not 500) for missing
  records so that monitoring tools correctly classify these as client errors, not server
  faults.
- **As a developer**, I want error-handling logic centralized in one place (`@ControllerAdvice`)
  so that future controllers automatically benefit from the same behavior without extra code.

## Demoable Units of Work

### Unit 1: Global Exception Handler + Friendly 404 Template

**Purpose:** Intercept `IllegalArgumentException` thrown by owner/pet lookups in
`@ModelAttribute` methods and by `showOwner`, return HTTP 404, and render the new
`error/notFound.html` template with a friendly message and a back-link.

**Functional Requirements:**

- The system shall provide a class annotated `@ControllerAdvice` in the
  `org.springframework.samples.petclinic.system` package containing an
  `@ExceptionHandler(IllegalArgumentException.class)` method.
- The handler method shall set the HTTP response status to 404 and return the
  logical view name `error/notFound`.
- The handler method shall add an attribute (e.g., `message`) to the model
  containing the exception message, so it can optionally be displayed in a
  non-revealing way.
- The system shall provide a Thymeleaf template at
  `src/main/resources/templates/error/notFound.html` that:
  - Uses the existing `fragments/layout` fragment (consistent with `error.html`).
  - Displays the text "The requested resource was not found."
  - Contains a hyperlink to `/owners` labeled "Find Owners" (or equivalent).
  - Does NOT render any Java stack trace or raw exception detail.
- The `OwnerController` and `PetController` shall continue to throw
  `IllegalArgumentException` when an entity is not found (no change required to
  the throw sites).

**Proof Artifacts:**

- `Test: GlobalExceptionHandlerTest — testMissingOwnerReturns404` passes (MockMvc GET
  `/owners/9999` → status 404, view `error/notFound`) demonstrates the handler and
  template are wired correctly.
- `Screenshot or HTML snippet: notFound.html rendered output` demonstrates no stack
  trace is present and the "Find Owners" link exists.

### Unit 2: JUnit MockMvc Test Coverage

**Purpose:** Provide automated regression coverage proving the 404 path works for a
missing owner ID, following the project's strict TDD requirement (test written before
implementation).

**Functional Requirements:**

- The system shall include a test class `GlobalExceptionHandlerTest` (or integrated
  into `OwnerControllerTests`) annotated `@WebMvcTest` that covers the
  `GlobalExceptionHandler`.
- The test shall mock `OwnerRepository.findById(9999)` to return `Optional.empty()`.
- The test shall assert: HTTP status 404, view name `error/notFound`.
- The test shall NOT assert that any stack trace text appears in the response body.
- The test suite (`./mvnw test`) shall pass with all existing tests green.

**Proof Artifacts:**

- `CLI: ./mvnw test output` showing `BUILD SUCCESS` and the new test method name in
  the passing list demonstrates all tests pass including the new 404 test.

### Unit 3: Playwright E2E Spec (Written; CI-executed)

**Purpose:** Provide a browser-level regression spec that verifies the not-found page
is displayed when a user navigates to a URL with a non-existent owner ID.

**Functional Requirements:**

- The system shall have an E2E spec file at
  `e2e-tests/tests/features/not-found.spec.ts`.
- The spec shall navigate to `/owners/9999` (a guaranteed non-existent ID) using
  Playwright.
- The spec shall assert that the page contains the text
  "The requested resource was not found."
- The spec shall assert that a link with text "Find Owners" (or `href` containing
  `/owners`) is visible on the page.
- The spec shall NOT be executed locally during development; it is run in CI only.

**Proof Artifacts:**

- `File: e2e-tests/tests/features/not-found.spec.ts` exists and is syntactically
  valid TypeScript demonstrates the E2E spec is ready for CI execution.

## Non-Goals (Out of Scope)

1. **Handling other HTTP status codes globally**: This feature targets only the
   `IllegalArgumentException`-as-404 case. Handling 403, 401, or other 4xx/5xx codes
   is out of scope.
2. **Modifying controller throw sites**: The throw statements in `OwnerController` and
   `PetController` remain unchanged; this spec adds a handler, not a refactor of
   callers.
3. **Internationalization of the not-found message**: The message "The requested resource
   was not found." is English-only for this iteration.
4. **Custom 404 for missing vets**: Vet lookups do not currently throw
   `IllegalArgumentException` in the same pattern; vet 404 handling is out of scope.
5. **Logging or alerting on 404 events**: Server-side logging of not-found events is not
   required by this spec.
6. **Running the Playwright suite locally**: E2E tests are CI-only per project
   environment constraints.

## Design Considerations

The not-found page should be visually consistent with the existing `error.html` template,
using the same `fragments/layout` pattern, the same Bootstrap card styling
(`liatrio-error-card` or equivalent), and the site's pet image as a friendly visual
element. The "Find Owners" link should use the same button or link style used elsewhere
in the application (e.g., `btn btn-default` or `liatrio-btn`).

No specific mockup is provided; follow the visual style of `error.html` as the reference.

## Repository Standards

- **Package placement**: The `@ControllerAdvice` class goes in
  `org.springframework.samples.petclinic.system` (alongside `CrashController`,
  `WelcomeController`) to stay consistent with existing system-level components.
- **Test placement**: New test class goes in
  `src/test/java/org/springframework/samples/petclinic/system/` (alongside
  `CrashControllerTests`).
- **Test annotations**: Use `@WebMvcTest`, `@DisabledInNativeImage`, `@DisabledInAotMode`,
  `@MockitoBean`, and `MockMvc` as established by `OwnerControllerTests`.
- **Assertions**: Use AssertJ and Spring MockMvc result matchers (`status().isNotFound()`,
  `view().name("error/notFound")`) in the same style as existing tests.
- **Commit convention**: Conventional Commits (`feat:`, `test:`, `chore:`) per
  repository history.
- **TDD order**: Test file must be committed (RED phase) before the implementation
  (GREEN phase), per CLAUDE.md mandate.
- **E2E spec style**: Follow the existing TypeScript Playwright spec pattern from
  `e2e-tests/tests/features/owner-management.spec.ts`.

## Technical Considerations

- **Spring MVC `@ControllerAdvice` + `@ExceptionHandler`**: This is the standard,
  well-established approach for centralizing controller-layer exception handling in
  Spring Boot. The handler method signature should accept `IllegalArgumentException ex`
  and `Model model`, set `HttpServletResponse.setStatus(404)` or use
  `ResponseEntity` / `@ResponseStatus(HttpStatus.NOT_FOUND)` on the method, and return
  a `String` view name.
- **View resolution**: Thymeleaf resolves `"error/notFound"` to
  `templates/error/notFound.html` automatically; no extra configuration needed.
- **`@WebMvcTest` scope for the test**: Because `GlobalExceptionHandler` is a
  `@ControllerAdvice`, it is automatically picked up by `@WebMvcTest` when the
  controllers it advises are included. The test class should use
  `@WebMvcTest(OwnerController.class)` (or a dedicated test that imports
  `GlobalExceptionHandler`) so the advice is active during the mock MVC test.
- **`ResponseStatusException` note**: The user request mentions handling via
  `ResponseStatusException` where appropriate. The `@ControllerAdvice` approach covers
  `IllegalArgumentException` already thrown by the controllers. If any handler is
  refactored in the future to throw `ResponseStatusException(HttpStatus.NOT_FOUND)`,
  Spring MVC handles that natively without additional `@ExceptionHandler` code. No
  change is required for this spec unless a controller explicitly switches exception
  types.
- **No Spring Security**: The application has no authentication layer; no security
  configuration changes are required.

## Security Considerations

- **No stack traces exposed**: The `notFound.html` template must not render
  `${exception}`, `${trace}`, or any raw Java exception detail. Only the user-friendly
  message string (e.g., the exception's `getMessage()` content, which is already a
  developer-written string like "Owner not found with id: 9999...") should be optionally
  visible — or omitted entirely from the rendered page.
- **No internal path disclosure**: The template must not reveal file paths, class names,
  or line numbers.
- **Proof artifacts**: No credentials or sensitive data are involved; proof artifacts
  (test output, HTML snippets) are safe to commit.

## Success Metrics

1. **HTTP status**: `GET /owners/9999` returns HTTP 404 (verified by MockMvc test and
   manually confirmable).
2. **View rendered**: The response body contains "The requested resource was not found."
   and a "Find Owners" link.
3. **No stack trace**: The response body contains no Java class names, line numbers, or
   stack frame patterns (verified by test assertion absence and manual review).
4. **Test suite green**: `./mvnw test` reports `BUILD SUCCESS` with zero failures.
5. **E2E spec present**: `e2e-tests/tests/features/not-found.spec.ts` exists and is
   valid TypeScript (compilable).

## Open Questions

No open questions at this time. All material decisions are covered by the user's
specification input and the existing codebase patterns observed during context assessment.
