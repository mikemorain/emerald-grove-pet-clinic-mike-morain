# Task 1.0 Proofs - Controller exposes lastName in pagination model

## Task Summary

Task 1.0 added a `lastName` model attribute to `OwnerController.addPaginationModel` so the
Thymeleaf view layer can embed the active search term in every pagination URL. The controller
was updated following Strict TDD: failing tests were written first, then minimal production
code was added to make them pass.

## What This Task Proves

- `OwnerController` adds `lastName` to the Spring MVC model whenever the owners list view is
  rendered (both the filtered and all-owners cases).
- The existing controller tests are unaffected (regression guard passes).
- All 17 `OwnerControllerTests` pass after the change.

## Evidence Summary

- Three new tests assert `lastName` model attribute behaviour; all pass.
- Two existing pagination-related tests continue to pass (regression guard).
- Full `OwnerControllerTests` run: 17 tests, 0 failures, 0 errors.
- Full suite run: 63 tests, 0 failures, 0 errors (5 pre-existing skips for native/AOT mode).

## Artifact: New failing tests (RED phase)

**What it proves:** Tests were written before production code, satisfying Strict TDD.

**Why it matters:** The project mandates RED → GREEN → REFACTOR. Evidence of a failing test
before the production change confirms TDD was followed.

**Result summary:** Before the controller change, 3 tests failed for the correct reason
(`lastName` model attribute was `null`; pagination links did not contain `lastName=Franklin`).

```
[ERROR] Tests run: 17, Failures: 3, Errors: 0, Skipped: 0
  testProcessFindFormWithFilterExposesPaginationLastName: Model attribute 'lastName' expected:<Franklin> but was:<null>
  testProcessFindFormSuccessExposesEmptyLastName: Model attribute 'lastName' expected:<> but was:<null>
  testPaginationLinksIncludeLastNameFilter: HTML did not contain "lastName=Franklin"
```

## Artifact: OwnerControllerTests — all 17 tests pass (GREEN phase)

**What it proves:** The controller change (`model.addAttribute("lastName", lastName)` in
`addPaginationModel`) makes all new tests pass without breaking any existing tests.

**Why it matters:** This is the primary observable proof that the controller now exposes
the filter value to the view model.

**Command:**

```bash
./mvnw test -Dtest=OwnerControllerTests
```

**Result summary:** 17 tests run, 0 failures, 0 errors. All new assertions pass:
`model().attribute("lastName", "Franklin")` and `model().attribute("lastName", "")`.

```
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.242 s
[INFO] BUILD SUCCESS
```

## Artifact: Full test suite — no regressions

**What it proves:** No existing test was broken by the controller signature change.

**Why it matters:** The `addPaginationModel` signature changed (added a `String lastName`
parameter). Verifying the full suite confirms no other call sites or behaviour were affected.

**Command:**

```bash
./mvnw test
```

**Result summary:** 63 tests run, 0 failures, 0 errors, 5 skipped (pre-existing AOT/native
skips unrelated to this change).

```
[WARNING] Tests run: 63, Failures: 0, Errors: 0, Skipped: 5
[INFO] BUILD SUCCESS
```

## Reviewer Conclusion

The controller change is minimal, TDD-compliant, and does not break any existing behaviour.
The `lastName` model attribute is now available to the Thymeleaf template for all code paths
that render the owners list view.
