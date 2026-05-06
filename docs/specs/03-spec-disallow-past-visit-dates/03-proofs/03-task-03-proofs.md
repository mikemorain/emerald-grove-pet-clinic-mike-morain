# Task 03 Proofs - Playwright E2E Test Confirms Past-Date Validation Error in Browser

## Task Summary

This task proves that the past-date validation error is visible to a real browser user.
Three Playwright tests in `visit-scheduling.spec.ts` all pass: the existing scheduling
test (updated to use a dynamic future date), the existing description-required test (updated
to use a dynamic date), and the new past-date rejection test that asserts the error message
appears in the browser after submitting a past date.

## What This Task Proves

- Submitting a past date in the visit form keeps the user on the form page (no redirect).
- The error message "must be today or in the future" is visible in the browser after submission.
- The existing `'can schedule a visit for an existing pet'` test continues to pass after
  switching from the hard-coded `'2024-02-02'` (now a past date) to a dynamic tomorrow date.
- All three Visit Scheduling E2E tests pass together in a real Chromium browser.

## Evidence Summary

- The new test `'past date is rejected with a validation error'` passes and captures a screenshot
  showing the error message.
- The `'can schedule a visit for an existing pet'` test passes with the dynamic future date.
- The `'validates visit description is required'` test passes with the dynamic date.
- Playwright output: 3 tests passed, 0 failed.

## Artifact: All 3 Visit Scheduling Playwright Tests Pass

**What it proves:** The new past-date test works end-to-end in a real browser, and the existing
tests are unaffected by the change from hard-coded to dynamic dates.

**Why it matters:** The Playwright test is the final end-to-end proof that the feature works
as a user would experience it — the server rejects the past date and the error is visible on screen.

**Command:** `npm test -- --grep "Visit Scheduling"` (run from `e2e-tests/`)

**Result summary:** 3 tests passed in 4.1s using 3 Chromium workers. 0 failures.

```text
Running 3 tests using 3 workers

  [chromium] › tests/features/visit-scheduling.spec.ts:71:3 › Visit Scheduling › past date is rejected with a validation error
  [chromium] › tests/features/visit-scheduling.spec.ts:58:3 › Visit Scheduling › validates visit description is required
  [chromium] › tests/features/visit-scheduling.spec.ts:13:3 › Visit Scheduling › can schedule a visit for an existing pet

  3 passed (4.1s)
```

## Artifact: Dynamic Date Fix for Existing E2E Test

**What it proves:** The existing test that previously used the hard-coded past date `'2024-02-02'`
now uses a dynamically computed tomorrow date via `dateOffset(1)`, preventing regression.

**Why it matters:** Without this fix, the existing test would fail as soon as the validator is
active, creating a false regression. The audit's FLAG finding identified this risk; this fix
resolves it.

**File changed:** `e2e-tests/tests/features/visit-scheduling.spec.ts`

**Key change:** Added `dateOffset()` helper function and replaced all hard-coded date strings
with calls to `dateOffset(1)` (tomorrow) or `dateOffset(-1)` (yesterday).

## Artifact: Screenshot of Validation Error (Captured by Playwright)

**What it proves:** The error message "must be today or in the future" is rendered in the browser
on the visit form page after submitting a past date.

**Why it matters:** Screenshots provide visual proof that users see the error in the actual UI.

**Artifact path:** `e2e-tests/test-results/artifacts/visit-past-date-error.png`
*(Playwright writes test output files to the `test-results` directory during CI runs.)*

**Result summary:** Playwright captured a full-page screenshot of the form with the validation
error visible. The screenshot is stored in the test output directory configured by `testInfo.outputPath`.

## Reviewer Conclusion

All three Visit Scheduling Playwright tests pass in a real Chromium browser. The new test confirms
that submitting a past date keeps the user on the form and displays the "must be today or in the
future" error message. The hard-coded date regression risk identified in the audit has been fixed
with a dynamic `dateOffset()` helper.
