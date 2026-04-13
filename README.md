# XML Validator

A portfolio-quality Java project that validates XML documents against XSD schemas. Demonstrates Quality Engineering fundamentals: deterministic behavior, automated tests, CI, and clean interfaces.

## Architecture

**Maven multi-module project** with three modules:

| Module | Purpose |
|--------|---------|
| `validator-core` | Shared validation engine (streams-first API) |
| `validator-cli` | Picocli CLI tool with JSON report output |
| `validator-api` | Spring Boot REST API (multipart upload) |

## Build

```bash
# Requires Java 17 + Maven 3.9+
mvn clean package
```

## Run Tests

```bash
mvn test
```

**11 tests** across 3 modules — all run on CI without local file dependencies.

## CLI Usage

```bash
java -jar validator-cli/target/validator-cli.jar validate \
  --xml path/to/file.xml \
  --xsd path/to/schema.xsd \
  --out report.json
```

### Exit Codes

| Code | Meaning |
|------|---------|
| `0` | VALID — XML conforms to schema |
| `2` | INVALID — schema validation errors found |
| `1` | SYSTEM_ERROR — missing files or unexpected failure |

## REST API

Start the server:

```bash
java -jar validator-api/target/validator-api.jar
```

Validate via curl:

```bash
curl -F "xml=@students.xml" -F "xsd=@students.xsd" \
  http://localhost:8080/api/v1/validate
```

### Response

```json
{
  "xmlName": "students.xml",
  "xsdName": "students.xsd",
  "status": "VALID",
  "startedAt": "2026-04-13T12:00:00Z",
  "finishedAt": "2026-04-13T12:00:00Z",
  "errors": [],
  "systemMessage": null
}
```

### Status Codes

| HTTP | Meaning |
|------|---------|
| `200` | Validation completed (check `status` field for VALID/INVALID) |
| `400` | Missing `xml` or `xsd` part |
| `500` | Unexpected server error |

## Sample JSON Report (INVALID)

```json
{
  "xmlName": "invalid.xml",
  "xsdName": "schema.xsd",
  "status": "INVALID",
  "startedAt": "2026-04-13T12:00:00Z",
  "finishedAt": "2026-04-13T12:00:00Z",
  "errors": [
    {
      "severity": "ERROR",
      "line": 5,
      "column": 19,
      "message": "cvc-minInclusive-valid: Value '-5' is not facet-valid..."
    }
  ],
  "systemMessage": null
}
```

## CI

GitHub Actions runs `mvn test` on every push and pull request (Java 17, Temurin).
