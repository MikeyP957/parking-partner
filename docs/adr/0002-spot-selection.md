# 2. Spot selection: lowest level first, LARGE as a last resort

Date: 2026-11-12

## Status

Accepted

## Context

When a vehicle arrives, the lot has to choose one spot. A motorcycle fits SMALL, MEDIUM and LARGE spots, a car fits MEDIUM and LARGE, and a truck fits only LARGE (see `Spot.canFit`). The lot has several levels, each with spots of mixed sizes.

The forces:

- **Trucks have the fewest options.** Every LARGE spot used by a car or motorcycle could turn away a truck later.
- **Drivers enter at the bottom.** A spot on a lower level is closer and quicker to reach.
- **Wasting a bigger spot is a cost, not a rule violation.** A motorcycle in a MEDIUM spot is fine if it saves a trip up the ramp, but not if a SMALL spot is just one level up.
- **The choice must be deterministic**, so it can be tested and explained.
- **A full lot is normal, not exceptional.** It happens every busy night.
- **Availability goes stale.** By the time a driver arrives, a spot seen as free may be taken.

## Decision

We will choose a spot in two passes over the levels, lowest level first.

**Pass 1: SMALL and MEDIUM only.**

1. On each level, from the lowest up, take the smallest free spot that fits the vehicle.
2. If that spot is bigger than the vehicle needs (in practice, a motorcycle with only MEDIUM free on this level), look **one level up** before taking it. An exact fit there wins. Otherwise, take the bigger spot on this level. The lookahead is only one level; we don't scan the whole garage for an exact fit.
3. If nothing fits on this level, move up a level.

**Pass 2: LARGE only.** If pass 1 finds nothing anywhere in the garage, take the lowest-level free LARGE spot. For a truck, this is the only pass that can match.

**Tie-break:** between spots of the same size on the same level, the lowest spot id wins. Ids are compared by their number, so `L1-S2` comes before `L1-S10`.

**Where it lives:** pass 2 depends on the whole garage, which a single `Level` can't see. `ParkingLot` runs the passes. `Level.findSpot` answers "the best free spot on this level, choosing only from these sizes", so it takes the allowed sizes as a parameter.

**Failure style:** `findSpot` is a question, so a full lot (or a vehicle with no fitting spot) returns `Optional.empty()`. `park` is a command, so it throws when there is no spot, using a `LotFullException` that extends `IllegalStateException`. An availability check is only a hint: `park` makes the final decision, and has to handle a full lot no matter what an earlier check said.

## Consequences

- LARGE spots stay free for trucks until the garage has no other choice.
- Drivers usually park low, and a motorcycle takes a MEDIUM spot only when a SMALL spot isn't one level up.
- The rule is more complex than "smallest fit" or "first free spot", so it needs more tests. The one-level lookahead is the subtle case, and it needs a test for each side of it (exact fit one level up, and exact fit two levels up).
- `Level.findSpot(Vehicle)` changes shape to accept the allowed sizes, and `ParkingLot` holds the selection logic.
- Ordering by id needs care: plain string sorting puts `L1-S10` before `L1-S2`. Either parse the number, or rely on spots being created in order.
- Callers of `findSpot` must handle the empty case; the type forces them to. `park` callers get an exception they can map to an HTTP response in step 3, where a service can also suggest nearby lots with free spots.
- Neither pass solves the "spot taken before I arrive" problem. That's for holds (step 5) and locking (step 4).
- Changing the rule later (for example, nearest-to-entrance, or reserving MEDIUM for cars) needs a new ADR that supersedes this one.
