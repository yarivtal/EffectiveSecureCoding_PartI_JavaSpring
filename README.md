# Book Code Examples

This directory contains standalone Maven/Spring Boot projects generated from the extracted snippets in `../src`.

Each chapter/example folder contains variants such as `bad/`, `good/`, and occasionally `variant-3/` or `variant-4/`.

## Layout

- `src/book/java/` contains the book snippet files.
- `src/main/java/` contains boilerplate support code only.
- `src/test/java/` contains executable security demonstrations.

Boilerplate Java files start with a large comment marking them as support code, not book content.

## Linux

Install Maven once:

```bash
sudo apt update
sudo apt install maven openjdk-17-jdk
```

Run an example:

```bash
cd "code/habit_01 - Think in Trust Boundaries/good"
mvn test
mvn spring-boot:run
```

## Windows

Install Maven once from PowerShell:

```powershell
winget install Apache.Maven
winget install Microsoft.OpenJDK.17
```

Open a new PowerShell window, then run an example:

```powershell
cd "code\habit_01 - Think in Trust Boundaries\good"
mvn test
mvn spring-boot:run
```

## Test Semantics

`bad/` tests are passing demonstrations of the vulnerability. They assert that the insecure behavior is possible.

`good/` tests are passing demonstrations of the fix. They assert that the corresponding behavior is blocked, constrained, sanitized, authorized, or otherwise made safer.

Projects listed as skipped in `BUILD_REPORT.md` contain intentional book omissions such as literal `...`; their snippets are preserved but not compiled by Maven.

## Current Verification Status

As of the latest local verification pass, all compile-enabled projects are verified by `mvn test`. See `BUILD_REPORT.md` for the project inventory and `MAVEN_VERIFICATION.md` for per-project results.

## Versions

Generated projects use Spring Boot `3.5.16` and Java `17`.
