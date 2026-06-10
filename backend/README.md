# InalteraDocs - Technical Test Delivery

## Overview
InalteraDocs is the backend API for the document-to-HTML workflow:
- PDF upload
- parsing and generated fields persistence
- admin review/edit/regenerate
- immutable publication
- public article listing/detail with language grouping

## Prerequisites
- Java 17
- Maven Wrapper (included)
- MySQL 8+

## Configuration
Default configuration is in src/main/resources/application.properties.

Main local DB settings:
- URL: jdbc:mysql://localhost:3306/inalteradocs
- User: root
- Password: (empty by default)

Flyway is enabled and runs migrations at startup.

## Run Locally
1. Create/start MySQL locally.
2. From this folder, run:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw spring-boot:run
```

API base URL:
- http://localhost:8080

## Test Commands
Run all tests:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw test
```

## Implemented Scope
- Upload endpoint with PDF validation, SHA-256 and source storage
- Parsing pipeline + generatedTitle/generatedSummary/generatedBodyHtml persistence
- Admin endpoints: get, patch, regenerate-title/body/summary
- Publish endpoint with immutable behavior once published
- Public endpoints with languageGroup filtering (fr | other)
- HTML sanitization before publish/display

## Targeted Tests Added
- Immutability around publish flow (already published behavior)
- Sanitization behavior removing unsafe constructs
- Public language filter behavior (fr, other, no filter)

## Known Limitations
- PDF parsing heuristics are intentionally simple for this version
- Summary generation is extractive and short by design
- Security configuration is still basic (generated dev credentials in local profile)
- Frontend bundle size currently exceeds Angular default budget warning

## Delivery Notes
Time spent on the test:
- [TO COMPLETE] (example format: 9h30)

Recommended email attachment/checklist:
- Backend repo link or archive
- Frontend repo link or archive
- Run instructions
- Known limitations
- Time spent
