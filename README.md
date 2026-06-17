# BFHL REST API — D.Y. Patil Campus Hiring (June 2026)

## Overview
A Spring Boot REST API that processes a mixed array of inputs and returns categorised data.

## Endpoints

| Method | Path          | Description                 |
|--------|---------------|-----------------------------|
| POST   | `/bfhl`       | Process data array          |
| GET    | `/bfhl/health`| Health check                |

## Running Locally
```bash
# Requires Java 17 and Maven 3.9+
mvn spring-boot:run
```

## Running Tests
```bash
mvn test
```

## Building Docker Image
```bash
docker build -t bfhl-api .
docker run -p 8080:8080 bfhl-api
```

## Sample Request
```bash
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -H "X-Request-Id: REQ-1001" \
  -d '{"data": ["A", "1", "22", "$", "B", "7"]}'
```

## Architecture
```
Controller  →  ServiceInterface  →  Service (impl)
     ↓               ↓
  DTOs            GlobalExceptionHandler (@ControllerAdvice)
```

## Design Decisions on Ambiguous Spec Points

The assignment's prose requirements and its sample request/response pairs disagree
with each other in a few places (e.g. whether digits embedded in an alphanumeric
string like `"Test123"` are extracted into the numeric fields). Where that happened,
this implementation follows the prose requirements consistently rather than
special-casing individual sample inputs, since a single deterministic algorithm
can't reproduce every sample byte-for-byte without contradicting itself. The
specific choices made:

- **Alphanumeric strings** (e.g. `"A1B2"`, `"Test123"`) are split character-by-character:
  every digit run becomes a number, every letter is extracted individually and
  uppercased. This directly implements requirement #3 ("extract numbers and
  alphabets from alphanumeric strings").
- **Mixed tokens with special characters** (e.g. `"A1$B2"`) are handled the same
  way, char-by-char, so no digit, letter, or special character is ever silently
  dropped just because more than one category appears in a single token.
- **Numeric fields** (`sum`, `largest_number`, `smallest_number`, `sorted_numbers`)
  are returned as actual numeric-looking strings via `BigDecimal`, preserving full
  precision for decimals (e.g. `0.1 + 0.2` returns exactly `0.3`, not a
  floating-point approximation).
- **Odd/even classification** for decimal values is based on the truncated integer
  part (e.g. `25.5` → odd, since `25` is odd). The spec doesn't state this case
  explicitly.
- **`longest_alphabetic_value` / `shortest_alphabetic_value`** are computed from
  pure alphabetic input strings only, not from individual letters extracted out of
  alphanumeric tokens.
- **Optional fields** (`unique_element_count`, `sorted_numbers`, `vowel_count`,
  `consonant_count`, `alphabet_frequency`) are omitted from the JSON response when
  not meaningful for the given input (e.g. `unique_element_count` only appears when
  duplicates were actually found), via `@JsonInclude(NON_NULL)`.

## Code Review Notes (fixed during review)

This codebase originally shipped with two parallel, duplicate package trees
(`com.bfhl.api.*` and `com.dypatil.bfhl.*`), each containing its own
`@SpringBootApplication`, controller mapped to `POST /bfhl`, service, and DTOs —
left over from an earlier re-scaffold. That would have caused Spring's component
scan to register two controllers on the same route, leading to an
"Ambiguous mapping" startup failure (or two clashing `main` classes for the
build plugin to choose between). The duplicate tree has been removed, keeping
`com.bfhl.api` as the single source of truth, and `<mainClass>` is now pinned
explicitly in `pom.xml` to avoid any future ambiguity.

Two real logic bugs were also fixed in the surviving service:
1. Calling the service directly with a `null` data list (e.g. from a unit test
   that doesn't go through controller-level `@Valid` validation) previously threw
   a `NullPointerException`; it's now treated as an empty list.
2. A token containing letters, digits, *and* special characters in the same
   string (e.g. `"A1$B2"`) previously fell into the "special characters only"
   branch and silently lost its letters and digits. It's now parsed
   character-by-character so nothing is dropped.

## Deployment
Supports Render, Railway, AWS, Azure, GCP via the included Dockerfile.
