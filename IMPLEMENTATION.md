# IMPLEMENTATION.md — Java XML Validator (Shared Core) + CLI + Spring Boot API

**Version:** 1.1 | **Date:** 2026-04-13

## Goal
Ship a portfolio-quality Java project that demonstrates Quality Engineering fundamentals: deterministic behavior, automated tests, CI, and clean interfaces. Three modules: a shared validation engine (core library), a Picocli CLI tool, and a Spring Boot REST API.

CLI: `java -jar validator-cli/target/validator-cli.jar validate --xml <path> --xsd <path> --out report.json`

Outputs: JSON validation report with status, errors, timestamps

## Logic
1. **Core engine** accepts XML + XSD as InputStreams, validates using javax.xml.validation
2. CollectingErrorHandler captures SAXParseExceptions with severity/line/column
3. Status decision: errors collected → INVALID; no errors + exception → SYSTEM_ERROR; clean → VALID
4. **CLI** reads files, calls core, writes JSON report via Jackson, returns exit codes (0/2/1)
5. **API** accepts multipart upload, calls core, returns JSON response (200/400/500)

## Key Concepts
- `SchemaFactory.newInstance(W3C_XML_SCHEMA_NS_URI)` + `Schema.newValidator()`
- Custom `ErrorHandler` implementation for collecting validation errors
- Picocli `@Command` with `Callable<Integer>` for exit code control
- Maven Shade plugin for runnable CLI jar
- Spring Boot `@SpringBootTest` + `@AutoConfigureMockMvc` for integration tests
- Maven multi-module with parent POM dependency management

## Verification Checklist
- [x] `mvn test` passes at repo root (11 tests, 0 failures)
- [x] Core: valid XML → VALID, invalid XML → INVALID, malformed → SYSTEM_ERROR/INVALID
- [x] CLI: exit code 0 for valid, 2 for invalid, 1 for missing files
- [x] API: 200 + VALID for valid upload, 200 + INVALID for invalid, 400 for missing parts
- [x] No tests depend on `C:\Users\...` paths
- [x] CI workflow configured for push + PR

## Risks
- Saxon/Xerces differences could change error messages across JVMs — mitigated by testing status/count, not exact messages
- Spring Boot test startup adds ~3s to test time — acceptable for 4 tests

## Results
| Metric | Value |
|--------|-------|
| Core tests | 4 passed |
| CLI tests | 3 passed |
| API tests | 4 passed |
| Total | 11 passed, 0 failures |

All modules compile cleanly on Java 17 with Maven 3.9.9. Validation engine correctly distinguishes VALID, INVALID, and SYSTEM_ERROR cases.
