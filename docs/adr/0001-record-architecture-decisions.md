# 1. Record architecture decisions

Date: 2026-10-23

## Status

Accepted

## Context

The reasoning behind a design choice (why the smallest spot first, why a Strategy for pricing, why optimistic locking) is worth as much as the code. Without notes, that reasoning is lost, and later changes get made without knowing why things are the way they are.

## Decision

We will record significant architecture decisions as Architecture Decision Records in `docs/adr/`, using Michael Nygard's format (see [0000-template.md](0000-template.md)). Each ADR is numbered, short, and immutable once accepted. A changed decision gets a new ADR that supersedes the old one. The index is [README.md](README.md).

## Consequences

- Decisions and trade-offs are easy to review and talk through.
- Writing an ADR forces the alternatives to be considered before coding.
- Small overhead per decision. Only decisions that are hard to reverse or worth explaining get an ADR.
