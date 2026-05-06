# Task 02 Proofs — GREEN Phase (data layer): OwnerRepository query method added

## Task Summary

This task proves that `findByFirstNameAndLastNameAndTelephone` has been added to `OwnerRepository`
as a Spring Data JPA derived query method. The test suite now compiles successfully, and the new
duplicate detection test progresses from a compilation error to an assertion failure — confirming the
repository layer is wired correctly and the remaining gap is in the controller.

## What This Task Proves

- `OwnerRepository` declares `Optional<Owner> findByFirstNameAndLastNameAndTelephone(String, String, String)`.
- Spring Data JPA will generate the SQL query automatically from the method name at startup.
- The test file compiles without errors now that the method exists.
- The duplicate detection test fails on assertion (HTTP 302 vs expected 200) because the controller guard is not yet implemented — the mid-TDD state is correct.

## Evidence Summary

- `./mvnw test -Dtest=OwnerControllerTests` compiles (0 compilation errors).
- 13 of 14 tests pass; only `testProcessCreationFormDuplicateOwner` fails on assertion.
- Failure reason: `Status expected:<200> but was:<302>` — controller redirects (saves) instead of rejecting the duplicate.

## Artifact: Test Compilation Success + Assertion Failure

**What it proves:** The repository method exists (compilation succeeds), and the test now exercises
the controller path — the duplicate is not yet blocked (assertion failure), which is expected before
Task 3.0.

**Why it matters:** This is the mid-point verification in TDD: moving from compilation failure to
assertion failure proves the data layer is ready for the controller guard.

**Command:**

```bash
./mvnw test -Dtest=OwnerControllerTests 2>&1 | grep -E "Tests run|Failures|testProcessCreation"
```

**Result summary:** 14 tests run; 1 failure on assertion (`Status expected:<200> but was:<302>`),
0 compilation errors.

```
[INFO] Tests run: 14, Failures: 1, Errors: 0, Skipped: 0
[ERROR] Failures:
[ERROR]   OwnerControllerTests.testProcessCreationFormDuplicateOwner:135 Status expected:<200> but was:<302>
```

## Reviewer Conclusion

The repository method exists and the test compiles cleanly. The only failing test is the duplicate
detection test, which fails because the controller has not yet been updated. This mid-TDD state
confirms the data layer task is complete and the next task (controller guard) is the correct next step.
