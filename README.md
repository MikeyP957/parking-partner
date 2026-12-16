# parking-partner
Helping you find a spot before you lose your mind.

A parking lot system in Java with tests in Kotlin, built test-first with design decisions recorded as ADRs.

It's also a hands-on project for getting fluent in **Spring Boot, Kotlin, JUnit 5, and Mockito**, and later Postgres, concurrency, and Kafka.

## Tech
Java 25 · Kotlin 2.4 (tests) · Spring Boot 3.5 · Gradle (Kotlin DSL) · Lombok · JUnit 5 · Mockito + mockito-kotlin · AssertJ

## Layout
```
src/main/java/com/parkingpartner/
  domain/        plain Java, no Spring imports (step 1-2)
  api/           REST controllers (step 3)
  persistence/   Postgres (step 4)
src/test/kotlin/com/parkingpartner/   tests, in Kotlin
docs/adr/        Architecture Decision Records
docs/test-cases.md
docs/decisions.md    open design questions, by step
```

## Build and test
```bash
./gradlew build          # compile + test
./gradlew test           # tests only
./gradlew test --tests 'com.parkingpartner.domain.*'   # one package
./gradlew test --tests '*ParkingLotTest.parks*'        # one method
```
Test reports: `build/reports/tests/test/index.html`.

In IntelliJ: open the project folder (it imports from `build.gradle.kts`), then click the green gutter arrow next to a test class or method. If tests don't run, set **Settings → Build Tools → Gradle → Run tests using** to *Gradle* or *IntelliJ IDEA*.

## Roadmap
- [ ] **1. Core domain**, test-first in plain Java: `findSpot` picks a spot by [ADR 0002](docs/adr/0002-spot-selection.md) (lowest level first, LARGE as a last resort); park and release
- [ ] **2. Parking session** record + swappable pricing rules (hourly, flat, weekend) via the Strategy pattern
- [ ] **3. REST API**: `POST /sessions` (enter), `POST /sessions/{id}/exit` (exit + fee), `GET /lots/{id}/availability`
- [ ] **4. Postgres via Docker**; two cars grabbing the last spot at once (transactions, optimistic locking)
- [ ] **5.** *(optional)* **Reservations**: book ahead without double-booking (overlapping time ranges, holds that expire)
- [ ] **6.** *(optional)* **Kafka events via Docker** for enter/exit; an availability count kept up to date from them (eventual consistency)
- [ ] **7.** *(optional)* **Rewrite one piece in Kotlin**

## Status / what's unfinished
- **Step 1 in progress.** `Spot` is done: fit rules, park (`IllegalStateException` when occupied, `IllegalArgumentException` when too big; occupied is checked first), and release (throws on an empty spot), covered by `SpotTest`.
- `LicensePlate` is done: a jurisdiction + number value object, normalized and validated on creation, covered by `LicensePlateTest`. `Vehicle` is a record of id, plate, and type.
- `Level.findSpot` picks the smallest free spot that fits on one level (lowest id on ties), limited to the sizes it's given, covered by `LevelTest`.
- `ParkingLot.findSpot` follows [ADR 0002](docs/adr/0002-spot-selection.md): levels by floor, SMALL/MEDIUM first with a one-level lookahead, LARGE as a last resort. Covered by `ParkingLotTest`.
- **Still stubs:** `ParkingLot.park` / `release`, `ParkingSession.close`, `PricingStrategy` implementations.
- Test checklist and progress: [docs/test-cases.md](docs/test-cases.md).
- `api` and `persistence` are empty. There's no web starter yet; add `spring-boot-starter-web` in step 3.
- Open decisions: [docs/decisions.md](docs/decisions.md). Recorded decisions: [docs/adr](docs/adr/README.md).
