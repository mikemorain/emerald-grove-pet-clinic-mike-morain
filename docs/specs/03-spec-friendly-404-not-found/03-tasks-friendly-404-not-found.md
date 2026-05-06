# 03-tasks-friendly-404-not-found.md

## Relevant Files

| File | Why It Is Relevant |
| --- | --- |
| `src/main/java/org/springframework/samples/petclinic/system/GlobalExceptionHandler.java` | New `@ControllerAdvice` class — primary production deliverable. |
| `src/main/resources/templates/error/notFound.html` | New Thymeleaf template rendering the friendly 404 page. |
| `src/test/java/org/springframework/samples/petclinic/system/GlobalExceptionHandlerTest.java` | New `@WebMvcTest` test class — written first (RED phase). |
| `src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java` | Existing controller — throws `IllegalArgumentException`; no changes expected, but read for context. |
| `src/main/java/org/springframework/samples/petclinic/owner/PetController.java` | Existing controller — throws `IllegalArgumentException`; no changes expected. |
| `src/main/resources/templates/error.html` | Reference template for layout fragment pattern to replicate. |
| `src/main/resources/templates/fragments/layout.html` | Shared layout fragment used by `notFound.html`. |
| `e2e-tests/tests/features/not-found.spec.ts` | New Playwright E2E spec — written but not executed locally. |

### Notes

- Unit tests are placed in the same package structure as the code they test under `src/test/`.
- Run the Java test suite with `./mvnw test`.
- Follow the repository's TDD mandate: the failing test (`GlobalExceptionHandlerTest`) must be committed **before** the production implementation (`GlobalExceptionHandler` + `notFound.html`).
- Use `@WebMvcTest`, `@DisabledInNativeImage`, `@DisabledInAotMode`, `@MockitoBean`, and `MockMvc` per established patterns in `OwnerControllerTests`.
- The `@ControllerAdvice` class belongs in the `system` package alongside `CrashController`.
- Commit messages must follow Conventional Commits format (e.g., `test:`, `feat:`).

## Tasks

### [~] 1.0 Write Failing JUnit MockMvc Test (RED Phase)

#### 1.0 Proof Artifact(s)

- CLI: `./mvnw test -Dtest=GlobalExceptionHandlerTest` output showing a **compilation error or test failure** (because the handler and template don't exist yet) demonstrates the RED phase is genuine.

#### 1.0 Tasks

- [ ] 1.1 Create test class `GlobalExceptionHandlerTest.java` in
  `src/test/java/org/springframework/samples/petclinic/system/` annotated
  with `@WebMvcTest(OwnerController.class)`, `@DisabledInNativeImage`, and
  `@DisabledInAotMode`.
- [ ] 1.2 Add `@MockitoBean OwnerRepository owners` to the test class so the
  mock repository can be configured without hitting the database.
- [ ] 1.3 Write test method `testMissingOwnerReturns404`: mock
  `owners.findById(9999)` to return `Optional.empty()`, perform
  `GET /owners/9999` via `MockMvc`, assert `status().isNotFound()` and
  `view().name("error/notFound")`.
- [ ] 1.4 Verify the test compiles but **fails** when run (the handler and
  view don't exist yet). Record the failure output as the RED phase artifact.
- [ ] 1.5 Commit the failing test with message:
  `test: add failing MockMvc test for missing owner 404 (RED phase)`

### [ ] 2.0 Implement Global Exception Handler and Friendly Template (GREEN Phase)

#### 2.0 Proof Artifact(s)

- CLI: `./mvnw test -Dtest=GlobalExceptionHandlerTest` output showing
  `BUILD SUCCESS` and `testMissingOwnerReturns404` in the passing list
  demonstrates the handler and view are correctly wired.
- CLI: `./mvnw test` output showing `BUILD SUCCESS` with zero failures
  demonstrates no regressions in the existing test suite.

#### 2.0 Tasks

- [ ] 2.1 Create `GlobalExceptionHandler.java` in
  `src/main/java/org/springframework/samples/petclinic/system/` annotated
  with `@ControllerAdvice`.
- [ ] 2.2 Add method `handleIllegalArgumentException(IllegalArgumentException ex, Model model)`:
  annotate it with `@ExceptionHandler(IllegalArgumentException.class)` and
  `@ResponseStatus(HttpStatus.NOT_FOUND)`; add the exception message to the
  model under the key `"message"`; return the string `"error/notFound"`.
- [ ] 2.3 Create the directory `src/main/resources/templates/error/` (if it
  doesn't already exist).
- [ ] 2.4 Create `notFound.html` in `src/main/resources/templates/error/`
  using the same `th:replace="~{fragments/layout :: layout (~{::body},'error')}"`
  pattern as `error.html`.
- [ ] 2.5 In the template body, add a section that displays the text
  "The requested resource was not found." and a hyperlink to `/owners` labeled
  "Find Owners". Do NOT render any `${exception}` or stack trace content.
- [ ] 2.6 Run `./mvnw test -Dtest=GlobalExceptionHandlerTest` and confirm
  `testMissingOwnerReturns404` passes (GREEN phase achieved).
- [ ] 2.7 Run the full suite `./mvnw test` and confirm `BUILD SUCCESS` with
  no regressions.
- [ ] 2.8 Commit with message:
  `feat: add GlobalExceptionHandler and notFound template for missing owner/pet 404`

### [ ] 3.0 Write Playwright E2E Spec (CI-Only)

#### 3.0 Proof Artifact(s)

- File: `e2e-tests/tests/features/not-found.spec.ts` exists and compiles
  without TypeScript errors (run `cd e2e-tests && npx tsc --noEmit` to verify)
  demonstrates the E2E spec is syntactically valid and ready for CI.

#### 3.0 Tasks

- [ ] 3.1 Create `e2e-tests/tests/features/not-found.spec.ts` using the
  `import { test, expect } from '@fixtures/base-test'` import pattern
  established in other feature specs.
- [ ] 3.2 Write a test in a `test.describe('Not Found Page', ...)` block:
  navigate to `/owners/9999`, assert the page contains the text
  "The requested resource was not found.", and assert a link with text
  "Find Owners" (or `href` containing `/owners`) is visible.
- [ ] 3.3 Verify TypeScript compiles without errors: run
  `cd e2e-tests && npx tsc --noEmit` (do NOT run `npm test` — E2E is CI-only).
- [ ] 3.4 Commit with message:
  `test: add Playwright E2E spec for friendly 404 not-found page (CI-only)`
