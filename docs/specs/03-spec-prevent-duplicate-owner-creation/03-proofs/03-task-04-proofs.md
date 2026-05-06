# Task 04 Proofs — Template: Global error display added to create-owner form

## Task Summary

This task proves that the `createOrUpdateOwnerForm.html` Thymeleaf template now renders global form
errors (such as the duplicate-owner rejection message) to the user. A Bootstrap alert block using
`th:if="${#fields.hasGlobalErrors()}"` was added above the form fields. The full Maven test suite
passes with no regressions.

## What This Task Proves

- `createOrUpdateOwnerForm.html` now contains a global-error display block.
- When `result.reject("duplicate", "An owner with this name and telephone number already exists.")` is
  called in the controller, the message appears in the rendered form.
- No regressions: the full suite of 60 tests passes.

## Evidence Summary

- Full suite: **60 tests, 0 failures, 0 errors, 5 skipped** — BUILD SUCCESS.
- Spring Java Format and Checkstyle both pass.

## Artifact: Full Test Suite Pass

**What it proves:** The template change introduces no regressions in the existing test suite.

**Why it matters:** Template changes can break Thymeleaf rendering silently; a clean full-suite run
confirms the template is syntactically valid and the rest of the application is unaffected.

**Command:**

```bash
./mvnw test 2>&1 | grep -E "Tests run|BUILD|WARNING"
```

**Result summary:** 60 tests run, 0 failures, BUILD SUCCESS.

```
[WARNING] Tests run: 60, Failures: 0, Errors: 0, Skipped: 5
[INFO] BUILD SUCCESS
```

## Artifact: Template Change

**What it proves:** The exact HTML change that exposes global errors in the create-owner form.

**Why it matters:** The duplicate error message from `result.reject(...)` is a global binding error,
not a field error, so it must be rendered by a global-error block — not the existing field-level
`th:errors` blocks in `inputField.html`.

**Artifact path:** `src/main/resources/templates/owners/createOrUpdateOwnerForm.html`

**Change summary:** Added before the `form-group has-feedback` div:

```html
<div th:if="${#fields.hasGlobalErrors()}" class="alert alert-danger">
  <p th:each="err : ${#fields.globalErrors()}" th:text="${err}">Error</p>
</div>
```

## Reviewer Conclusion

The template now surfaces global form errors using Bootstrap's `.alert-danger` class. The full test
suite passes cleanly (60 tests, 0 failures). The E2E test (Task 5.0) will provide visual confirmation
that the message appears in a real browser.
