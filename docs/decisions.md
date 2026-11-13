# Decision backlog

Open design questions, grouped by roadmap step. When you decide one, check it off and link where the answer lives:

- **→ ADR**: hard to undo, or worth explaining to another developer. Write it from [adr/0000-template.md](adr/0000-template.md).
- **→ test**: a small behavior choice. The test name records it.

```markdown
- [x] Releasing an empty spot: throws → `SpotTest.releasingEmptySpotThrows`
- [x] Framework-free domain core → [ADR 0002](adr/0002-framework-free-domain.md)
```

## Step 1: Core domain (decide now)
- [ ] Framework-free domain core: no Spring/JPA/Jackson in `domain` → ADR
- [x] Spot selection: smallest fit across the whole lot, or the first level with room? → [ADR 0002](adr/0002-spot-selection.md)
  - Two passes over the levels, lowest level first.
    1. SMALL and MEDIUM only. On each level, take the smallest size that fits. If the only fit on this level is one size bigger than the vehicle needs, look one level up first: an exact fit there wins, otherwise take the bigger spot here.
    2. LARGE only, and only when pass 1 found nothing anywhere in the garage. Take the lowest level.
  - Consequence: `Level` can't apply pass 2 alone, so `ParkingLot` runs the passes and `Level.findSpot` takes the sizes it may choose from.
- [x] Tie-break between equal-size spots (lowest level? lowest id? nearest entrance?) → [ADR 0002](adr/0002-spot-selection.md)
  - Lowest level, then lowest spot id. Watch string sorting: `L1-S10` sorts before `L1-S2`.
- [x] Fallback: can a smaller vehicle take a bigger spot when its size is full? → [ADR 0002](adr/0002-spot-selection.md)
  - Yes, but LARGE is a last resort for the whole garage (see spot selection).
- [x] Failure style: full lot returns `Optional.empty()`, or throws? → [ADR 0002](adr/0002-spot-selection.md)
  - `findSpot` is a question, so a full lot returns `Optional.empty()`. `park` is a command, so it throws when there's no spot (e.g. `LotFullException extends IllegalStateException`). Availability checks are only a hint; `park` is the truth.
- [x] Parking into an occupied spot, or a vehicle that doesn't fit: which exception? → `IllegalStateException` / `IllegalArgumentException`, tested in `SpotTest`. Custom exceptions may come in step 3, extending these.
- [ ] Parking the same vehicle twice → test
- [x] Releasing an empty spot → throws `IllegalStateException` → `SpotTest.releasing an empty spot throws`
- [ ] Releasing a spot not in this lot → test (`ParkingLot`)
- [ ] Who may release: `release()` frees whatever is parked; should it be `release(Vehicle)` and throw for the wrong vehicle? → test
- [x] `canFit`: size only, or size + availability? → size only; `park` checks availability → `SpotTest.canFit follows the size rules`
- [x] Does a spot hold a `Vehicle` reference, or just an occupied flag? → a nullable `Vehicle occupiedBy`; `isAvailable()` derives from it
- [ ] Spot/vehicle identity: what `equals`/`hashCode` mean (id? plate?) → test (`Vehicle` is a record of `id` + plate + type, so all three count; `Spot` still uses object identity)
- [x] `LicensePlate` value object: jurisdiction + number, normalized in the compact constructor. Jurisdiction must match `[A-Z]{2}-[A-Z]{2}` (e.g. `US-WA`); number is letters/digits, any length, not blank → `LicensePlateTest`
- [ ] Is a vehicle's identity its plate alone, or plate + type? → test
- [ ] Vehicle kinds via composition (size `VehicleType` + separate category/permits), not subclasses like `PoliceCar` → ADR

## Step 2: Session + pricing
- [ ] Pricing as a Strategy: one strategy per lot, or chosen per session? → ADR
- [ ] Combining rules (weekend rate + daily cap): composite, decorator, or a chain? → ADR
- [ ] `VehicleCategory` (private, police, emergency, government, commercial): does it change pricing? → ADR
- [ ] Permits (accessible, EV, monthly pass) and matching spot features: needed, and how they filter `findSpot`? → ADR
- [ ] Money: `BigDecimal` scale and rounding mode → ADR
- [ ] Billing unit: per minute, or round up to the hour? Grace period? → test
- [ ] Time: inject `Clock`; which `ZoneId` defines "weekend" (the lot's zone?) → ADR
- [ ] Does rate depend on vehicle type, spot size, or both? → test
- [ ] Who closes a session and frees the spot: the lot, the session, or a service? → ADR
- [ ] Is `ParkingSession` mutable (`close`) or replaced by an immutable closed copy? → test

## Step 3: REST API
- [ ] Domain objects vs DTOs at the API boundary → ADR
- [ ] Saved vehicles: a separate `SavedVehicle` (id, owner, nickname, plate + type) owned by a user, vs id/nickname on `Vehicle` itself → ADR
- [ ] Do users/accounts exist at all? Saved vehicles need an owner (not on the roadmap yet) → ADR
- [ ] Error mapping: domain exceptions → HTTP status (`@ControllerAdvice`, Problem Details) → ADR
- [ ] Id strategy for sessions (UUID? DB sequence?) → ADR
- [ ] Is `POST /sessions/{id}/exit` idempotent? What does a second exit return? → test
- [ ] Availability response shape (per level? per size?) → test
- [ ] Redirect when full: on `LotFullException`, a service (not the domain) suggests nearby lots with availability. Needs a location per lot and a "nearby lots" query → ADR
- [ ] Validation: Bean Validation on DTOs, invariants in the domain → test

## Step 4: Postgres + concurrency
- [ ] Domain-to-JPA mapping: separate entities, or annotate domain classes? → ADR
- [ ] Locking for the last spot: optimistic (`@Version`), pessimistic (`SELECT ... FOR UPDATE`), or a unique constraint → ADR
- [ ] Retry policy on an optimistic lock failure (how many times, and what the client sees) → ADR
- [ ] Schema migrations: Flyway or Liquibase → ADR
- [ ] Transaction boundaries: which service methods are `@Transactional` → ADR
- [ ] Integration testing: Testcontainers, or a shared Docker DB? → ADR
- [ ] Concurrency test design: how to prove two cars can't get the last spot → test

## Step 5 (optional): Reservations
- [ ] Time ranges: half-open `[start, end)`? How to detect overlaps (query vs Postgres exclusion constraint) → ADR
- [ ] Holds: how long they last, and how they expire (scheduled job vs checked when read) → ADR
- [ ] Hold on search: does looking up a spot place a short hold, so it's still there on arrival? → ADR
- [ ] No-show: release the spot, charge a fee, both? → test
- [ ] Reserve a specific spot, or just "a spot of this size"? → ADR

## Step 6 (optional): Kafka via Docker
- [ ] Event schema and format (JSON vs Avro, versioning) → ADR
- [ ] Topic design and partition key (lot id? spot id?) → ADR
- [ ] Publishing: outbox table, or publish straight from the transaction? → ADR
- [ ] Delivery: at-least-once, plus idempotent consumers (dedupe by event id) → ADR
- [ ] Availability read model: where it's stored, how it's rebuilt, how stale it may be → ADR
- [ ] Local setup: single-node KRaft in Docker Compose; tests with Testcontainers Kafka → ADR

## Step 7 (optional): Kotlin
- [ ] Which piece to rewrite (pricing strategies are a good candidate) and why → ADR
- [ ] Gradle setup: Kotlin and Java in one module, or a separate module → ADR

## Later: not decided yet, keep in mind
Ideas that aren't on the roadmap yet. Check these before any decision they touch.

- [ ] **Garage above lots:** a `Garage` that contains several `ParkingLot`s. Examples: an airport garage with Green, Gold, Red and Blue lots, or a mall with North and South parking. Not decided until `ParkingLot` is finished → ADR
  - Is a color/side its own structure with its own levels (`Garage → Lot → Level → Spot`), or a section of shared floors (a tag on `Spot`)?
  - Do lots in one garage have different prices (e.g. a premium lot near the terminal)? Affects step 2 pricing.
  - Does the driver choose a lot, or does the system assign one? Affects `findSpot`'s inputs.
  - Scope of ADR 0002's "last resort": is LARGE saved per lot, or across the whole garage? May need a new ADR that supersedes part of 0002.
  - Overlaps with step 3's redirect when full: "Green is full, try Gold" is the same problem inside one garage.
