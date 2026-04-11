# ADR-0002: Hybrid Spec-TDD Workflow

## Status
Accepted

## Context
SevenDomains follows strict TDD: write a failing test first, confirm the failure, then implement the minimal fix. While TDD provides excellent regression safety and emergent design, it can lead to significant rework when:

- The feature scope is unclear or spans multiple components
- Domain logic requires upfront design decisions (e.g., new gate policies, ACWR adjustments)
- API contracts between layers need agreement before implementation
- Edge cases and error handling aren't fully enumerated

Conversely, pure spec-driven development (design everything upfront) loses the tight feedback loop and refactoring safety that TDD provides. We need a balanced approach.

## Decision
For **non-trivial features**, we will add a lightweight spec phase *before* starting TDD. The spec captures design intent; TDD validates and refines it.

### When to Write a Spec
Write a spec when the feature involves:
- 3+ components or files
- New screens or navigation flows
- Domain logic changes (gates, ACWR, recommendations)
- Data model or Room schema changes
- Work that would warrant an ADR

### When to Skip the Spec
Skip the spec for:
- Bug fixes with clear reproduction steps
- Refactors with well-defined scope
- Single-file changes
- Documentation-only updates

### Spec Contents
A feature spec should cover (template at `docs/templates/feature-spec.md`):
1. **Problem statement**: What user need or technical gap does this address?
2. **Proposed solution**: High-level approach, API contracts, key decisions
3. **Data model changes**: New/modified entities, migrations required
4. **Edge cases & errors**: Boundary conditions, failure modes, fallbacks
5. **Affected components**: Which modules/screens change
6. **Out of scope**: Explicitly excluded concerns

### Workflow Integration
The updated development workflow becomes:
1. Create feature branch
2. **[NEW]** Draft spec (for non-trivial work)
3. **[NEW]** Review spec (in PR or sync discussion)
4. Write failing test (guided by spec)
5. Implement minimal code
6. Run gates, commit, PR

## Consequences

### Positive
- **Reduced rework**: Design flaws surface before code is written
- **Clearer test design**: Specs enumerate edge cases that become test scenarios
- **Better PR reviews**: Reviewers understand intent before reading code
- **AI agent alignment**: Agents can reference specs to stay on track

### Negative
- **Overhead for small features**: 10-20 minutes to write a spec
  - *Mitigation*: Skip for trivial changes (see "When to Skip")
- **Spec can drift from implementation**: Code may evolve beyond the spec
  - *Mitigation*: Specs are living documents; update if scope changes significantly

### Neutral
- TDD discipline remains unchanged—specs don't replace tests, they inform them
- Existing coverage gates (>=70% domain) still apply

## Alternatives Considered

### Option 1: Pure TDD (Status Quo)
- **Pros**: Simple, no additional artifacts, emergent design
- **Cons**: Rework when design is wrong, tests may miss edge cases not discovered until implementation
- **Why evolved**: Works for small changes; insufficient for complex features

### Option 2: Full Upfront Design (Waterfall-style)
- **Pros**: Comprehensive documentation, fewer surprises
- **Cons**: Slow, specs become stale, loses TDD's feedback loop
- **Why rejected**: Overkill for an agile mobile project

### Option 3: Spike + TDD
- **Pros**: Exploratory code informs design
- **Cons**: Spike code often becomes production code; discipline required to throw it away
- **Why not chosen**: Hybrid spec approach achieves similar clarity without throwaway code

## References
- ADR-0001: Architecture Decision Records Process
- AGENTS.md: Development Workflow, Testing Principles
- `docs/templates/feature-spec.md`: Spec template
