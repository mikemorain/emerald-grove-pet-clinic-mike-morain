# Task 01 Proofs - Failing JUnit Tests Establish RED Phase for VisitValidator

## Task Summary

This task proves that the TDD RED phase is properly established: the `VisitValidatorTests.java`
file exists with four test methods covering all validation rule branches (past date rejected,
null date rejected, today accepted, future date accepted), and the tests fail to compile because
`VisitValidator` does not yet exist.

## What This Task Proves

- The test contract for `VisitValidator` is written and captures all four required behaviors
  before any production code exists.
- The compilation failure confirms the RED phase: tests cannot pass because the class under test
  is absent.
- Every functional requirement from the spec has a corresponding test method.

## Evidence Summary

- `VisitValidatorTests.java` was created with 4 tests covering past-date rejection, null-date
  rejection, today acceptance, and future-date acceptance.
- Running `./mvnw test -Dtest=VisitValidatorTests` produces a compilation error confirming
  `VisitValidator` does not exist — the expected RED phase outcome.

## Artifact: VisitValidatorTests.java — Test Coverage of All Validation Branches

**What it proves:** The test file fully specifies the `VisitValidator` contract before
implementation, covering all four branches required by the spec.

**Why it matters:** TDD discipline requires the test to be written first. This file defines
exactly what the validator must and must not do.

**File path:** `src/test/java/org/springframework/samples/petclinic/owner/VisitValidatorTests.java`

**Result summary:** Four test methods — `shouldRejectPastDate`, `shouldRejectNullDate`,
`shouldAcceptToday`, `shouldAcceptFutureDate` — are present and use `LocalDate.now()` arithmetic
so they remain correct at any future date.

## Artifact: Compilation Failure Confirming RED Phase

**What it proves:** `VisitValidator` does not exist, so the tests fail to compile — this is the
expected RED phase state that TDD requires before any implementation.

**Why it matters:** Committing the failing test before any production code demonstrates the
project's Strict TDD requirement (AGENTS.md: "Never write production code before a failing test").

**Command:** `./mvnw test -Dtest=VisitValidatorTests`

**Result summary:** Build fails at `testCompile` with `cannot find symbol: class VisitValidator`
on lines 41 and 49. No production code for `VisitValidator` exists at this point.

```text
[ERROR] COMPILATION ERROR :
[ERROR] .../VisitValidatorTests.java:[41,17] cannot find symbol
  symbol:   class VisitValidator
  location: class ...petclinic.owner.VisitValidatorTests
[ERROR] .../VisitValidatorTests.java:[49,38] cannot find symbol
  symbol:   class VisitValidator
  location: class ...petclinic.owner.VisitValidatorTests
[INFO] 2 errors
[INFO] BUILD FAILURE
```

## Reviewer Conclusion

The RED phase is properly established. `VisitValidatorTests.java` exists with complete test
coverage of the validation rule, and the compilation failure confirms no production code has
been written yet — satisfying the project's Strict TDD requirement.
