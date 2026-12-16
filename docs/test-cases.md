# Step 1–2 test cases

Checklist for tests to write. Tests go in `src/test/kotlin`, written in Kotlin with JUnit 5 + AssertJ, plus mockito-kotlin where a mock is needed. Domain tests are plain unit tests (no `@SpringBootTest`).

## Fit rules (`Spot.canFit`)
- [x] Motorcycle fits SMALL, MEDIUM, LARGE
- [x] Car fits MEDIUM and LARGE, not SMALL
- [x] Truck fits LARGE only
- [x] ~~An occupied spot fits nothing~~ Decided: `canFit` is size-only; availability is checked separately in `park`
- [x] Parameterized test over every `VehicleType` × `SpotSize` pair → `SpotTest.canFit follows the size rules`

## Spot state
- [x] New spot is available
- [x] After `park`, spot is not available
- [x] After `release`, spot is available again
- [x] Parking into an occupied spot throws (`IllegalStateException`)
- [x] Parking a vehicle that doesn't fit throws (`IllegalArgumentException`)
- [x] Releasing an empty spot throws (`IllegalStateException`) → `SpotTest.releasing an empty spot throws`
- [x] Occupied *and* doesn't fit: which exception wins? → occupied (`IllegalStateException`) is checked first → `SpotTest.parking a vehicle that does not fit in an occupied spot throws occupied`

## License plate (`LicensePlate`)
- [x] Same jurisdiction and number are equal
- [x] Plates that differ only in formatting are equal
- [x] Same number in different jurisdictions is not equal
- [x] Jurisdiction is normalized (case, spaces, underscores, repeated dashes) → `jurisdiction is normalized`
- [x] Malformed jurisdiction throws (`WA`, `USA-WA`, `GB-ENG`, `U1-WA`, `US-`, empty) → `invalid jurisdiction throws`
- [x] Null jurisdiction / null number throw `NullPointerException`
- [x] Blank number (e.g. `---`) throws `IllegalArgumentException`
- [x] Number normalization checked directly on `number()`: `ABC-123`, `abc 123` → `ABC123` → `number is normalized`
- [x] Vanity (`MIKEY`) and all-digit (`123456`) numbers are accepted → `number is normalized`

## `findSpot`: selection rule (see `decisions.md`, ADR 0002)
One level (`LevelTest`):
- [x] Motorcycle gets SMALL when SMALL, MEDIUM, LARGE are all free
- [x] Car gets MEDIUM when MEDIUM and LARGE are free (LARGE listed first, so it proves size wins over list order)
- [x] Car gets LARGE when its MEDIUM is taken
- [x] Truck gets LARGE when all sizes are free
- [x] Motorcycle gets MEDIUM when no SMALL is free (single level)
- [x] Car gets empty result on a level with only SMALL spots
- [x] Truck gets empty result on a level with only SMALL/MEDIUM spots
- [x] Two free SMALL spots: the lowest id wins (spots listed out of id order, so list order can't fake it)
- [x] `allowedSizes` is respected: with only `{SMALL, MEDIUM}` allowed, a free LARGE spot is never returned
- [ ] Lowest id with two-digit ids: `L1-S2` beats `L1-S10` (expect red: ids compare as strings)
- [ ] Empty result when every spot on the level is occupied
- [ ] Empty result for a level with no spots
- [ ] `findSpot` does not change any spot's state

Across levels (`ParkingLotTest`):
- [x] Exact fit on level 1 beats the same exact fit on level 2
- [x] Levels are searched by floor, not by the order they were passed in
- [x] A level where nothing fits is skipped
- [x] Lower level wins when the level above has nothing that fits
- [x] A lot with one level finds a spot
- [x] Look one level up: motorcycle gets SMALL on level 2 over MEDIUM on level 1
- [x] Only one level up: motorcycle gets MEDIUM on level 1 when level 2 has no SMALL but level 3 does
- [x] Car gets MEDIUM on level 3 rather than LARGE on level 1 (LARGE is the last resort)
- [x] Motorcycle gets LARGE only when no SMALL or MEDIUM is free anywhere
- [ ] Car gets the lowest-level LARGE when no MEDIUM is free anywhere
- [x] Truck gets the lowest-level LARGE
- [ ] Pass 2 with 10+ levels: truck gets `L2-S1` over `L10-S1` (should already pass: guards against id sorting)
- [x] Truck gets empty result when only SMALL/MEDIUM are free
- [x] Empty result when the lot is full
- [x] Empty result for a lot with no levels
- [ ] `findSpot` does not change any spot's state

## Park and release (`ParkingLot`)
- [ ] `park` puts the vehicle in the spot `findSpot` would pick
- [ ] `park` when full throws (`LotFullException`, an `IllegalStateException`)
- [ ] Parking the same vehicle twice throws
- [ ] Park, release, park again reuses the freed spot
- [ ] Releasing a spot not in this lot throws
- [ ] Filling the last spot, then releasing it, makes it findable again

## Parking session (step 2)
- [ ] New session has entry time, null exit time, null fee
- [ ] `close` sets exit time and fee from the strategy
- [ ] `close` twice throws
- [ ] Exit time before entry time throws
- [ ] `close` calls the `PricingStrategy` once with the right type and times (Mockito `verify`)

## Pricing edge cases (step 2)
- [ ] Zero duration (entry == exit): free or minimum charge (decide)
- [ ] Exactly 1 hour charges 1 hour; 1h 1m rounds up to 2 hours (or decide rounding)
- [ ] Under 1 minute / grace period
- [ ] Rate differs by vehicle type (truck > car > motorcycle), if you go that way
- [ ] Flat rate is the same for 5 minutes and 5 hours
- [ ] Daily cap: long stays never exceed the max
- [ ] Multi-day stay
- [ ] Weekend: entry Friday 23:00, exit Saturday 02:00 (crosses into weekend)
- [ ] Weekend: entry Sunday 23:00, exit Monday 01:00 (crosses out of weekend)
- [ ] Time zone: weekend is judged in the lot's zone, not UTC (inject a `Clock` / `ZoneId`)
- [ ] Daylight saving change night (23h or 25h day)
- [ ] Fee uses `BigDecimal` with fixed scale; compare with `isEqualByComparingTo`, not `equals`
