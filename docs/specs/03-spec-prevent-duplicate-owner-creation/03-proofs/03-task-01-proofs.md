# Task 01 Proofs — RED Phase: Failing test for duplicate owner detection

## Task Summary

This task proves the RED phase of TDD: a failing test for duplicate owner detection was written
before any production code was changed. The test calls a method that does not exist yet on
`OwnerRepository`, causing a compilation failure. This confirms the test-first discipline required
by the project's AGENTS.md strict TDD policy.

## What This Task Proves

- `OwnerControllerTests.testProcessCreationFormDuplicateOwner` exists in source and references `findByFirstNameAndLastNameAndTelephone`.
- The test compiles only after the repository method is added (Task 2.0).
- The `@BeforeEach` setup stubs `findByFirstNameAndLastNameAndTelephone` to return `Optional.empty()` by default, so existing tests will not break once the method exists.
- Spring Java Format validation passes — no formatting violations.

## Evidence Summary

- Format validation passes (`spring-javaformat:validate` — PASS).
- Compilation fails with two `cannot find symbol` errors for `findByFirstNameAndLastNameAndTelephone` — confirming the RED phase.
- No production code has been modified.

## Artifact: Spring Java Format Validation

**What it proves:** The test file changes conform to the project's enforced code style.

**Why it matters:** The Spring Java Format plugin runs before tests and blocks the build on violations. A clean format check proves the test is commit-ready (style-wise).

**Command:**

```bash
./mvnw test -Dtest=OwnerControllerTests 2>&1 | grep -E "spring-javaformat|BUILD"
```

**Result summary:** Format validation passed — `spring-javaformat:validate` emitted no violations.

```
[INFO] --- spring-javaformat:0.0.47:validate (default) @ spring-petclinic ---
[INFO]
[INFO] --- checkstyle:3.6.0:check (nohttp-checkstyle-validation) @ spring-petclinic ---
[INFO] You have 0 Checkstyle violations.
```

## Artifact: Compilation Failure (RED Phase Confirmation)

**What it proves:** The test references `findByFirstNameAndLastNameAndTelephone` which does not yet
exist on `OwnerRepository`, establishing the RED phase before production code is written.

**Why it matters:** This is the mandatory first step of TDD — the test must fail before implementation begins.

**Command:**

```bash
./mvnw test -Dtest=OwnerControllerTests 2>&1 | grep -E "ERROR|cannot find symbol|BUILD"
```

**Result summary:** Two `cannot find symbol` compilation errors confirm the method does not exist yet.
The build fails at compile time, not at assertion time — which is the expected RED state.

```
[ERROR] COMPILATION ERROR :
[ERROR] .../OwnerControllerTests.java:[102,34] cannot find symbol
  symbol:   method findByFirstNameAndLastNameAndTelephone(java.lang.Object,java.lang.Object,java.lang.Object)
  location: variable owners of type org.springframework.samples.petclinic.owner.OwnerRepository
[ERROR] .../OwnerControllerTests.java:[126,34] cannot find symbol
  symbol:   method findByFirstNameAndLastNameAndTelephone(java.lang.String,java.lang.String,java.lang.String)
  location: variable owners of type org.springframework.samples.petclinic.owner.OwnerRepository
[INFO] 2 errors
[INFO] BUILD FAILURE
```

## Reviewer Conclusion

The RED phase is correctly established: the test `testProcessCreationFormDuplicateOwner` exists,
the format is clean, and compilation fails only because the production repository method is missing.
No production code was changed during this task.
