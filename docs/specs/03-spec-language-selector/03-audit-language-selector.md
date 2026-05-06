# 03-audit-language-selector.md

## Executive Summary

- Overall Status: PASS
- Required Gate Failures: 0
- Flagged Risks: 1

## Gateboard

| Gate | Status | Why it failed (<=10 words) | Exact fix target |
| --- | --- | --- | --- |
| Requirement-to-test traceability | PASS | All 9 FRs have mapped test artifacts | n/a |
| Proof artifact verifiability | PASS | All artifacts are observable with exact paths/commands | n/a |
| Repository standards consistency | PASS | AGENTS.md, README, .pre-commit-config.yaml, e2e workflow all read; no conflicts | n/a |
| Open question resolution | PASS | Spec declares no open questions; no material ambiguity found | n/a |
| Regression-risk blind spots | FLAG | Happy-path only; no negative test for invalid lang param | See Findings |
| Non-goal leakage | PASS | No tasks exceed spec scope | n/a |

## Standards Evidence Table (Required)

| Source File | Read | Standards Extracted | Conflicts |
| --- | --- | --- | --- |
| `AGENTS.md` | yes | Strict TDD (RED→GREEN→REFACTOR); 90% line coverage; context markers required | none |
| `README.md` | yes | Maven build `./mvnw`; H2 default; conventional commits (`feat:` prefix) | none |
| `.pre-commit-config.yaml` | yes | `maven-test-check` runs `./mvnw test` on pre-commit; markdownlint; no-direct-commits-to-main | none |
| `.github/workflows/e2e-tests.yml` | yes | E2E runs on PR/push; Playwright chromium; node 20; `npm ci` + `npx playwright install` | none |
| `docs/DEVELOPMENT.md` | yes | TDD workflow; `./mvnw test`; coverage > 90% | none |
| `docs/TESTING.md` | yes | `@WebMvcTest` for controllers; Arrange-Act-Assert; `MockMvc` patterns | none |

## Findings (Only include when non-empty)

### FLAG Findings

1. **Regression-risk: no negative test for invalid or unsupported `lang` parameter**
   - Risk: `LocaleChangeInterceptor` silently ignores unknown locale codes (Spring default behavior), but this is not explicitly verified. If behavior changes in a dependency upgrade, no test would catch it.
   - Suggested remediation: Add one additional test case in `WebConfigurationLocaleTest` — `requestWithUnknownLangParamRetainsCurrentLocale()` — that sends `?lang=xx` (unsupported) and asserts the locale falls back to the previous value (English default). This is low effort and prevents silent regression.

## Re-Audit Delta

N/A — first run.
