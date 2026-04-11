# ADR-0001: Architecture Decision Records Process

## Status
Accepted

## Context
As SevenDomains grows in complexity (M8+), we need a lightweight way to document significant architectural decisions—especially when:
- Guidelines in AGENTS.md or `.cursor/rules/*.mdc` conflict
- Introducing new module boundaries or dependencies
- Choosing between competing approaches for domain logic (e.g., ACWR calculation strategies, gate policies)
- Making migration or data model changes with long-term implications

Without a decision log, agents and contributors must reverse-engineer rationale from commit messages or PR discussions, which fragments knowledge and leads to re-litigation of settled questions.

## Decision
We will use **Architecture Decision Records (ADRs)** following the [MADR format](https://adr.github.io/madr/) to document significant technical decisions.

### ADR Location & Naming
- Store ADRs in `docs/adr/NNNN-title-with-dashes.md`
- Use sequential numbering: `0001`, `0002`, etc.
- Keep titles concise and searchable (e.g., `0002-room-migration-strategy`, `0003-plyo-progression-model`)

### When to Write an ADR
Write an ADR when:
1. **Guideline conflict:** AGENTS.md or coding rules offer competing advice
2. **Module boundaries:** Creating or merging modules (e.g., splitting `gates` into `gates/policies` and `gates/engine`)
3. **Domain model change:** Altering core entities (DayLog, WorkoutSession) or computations (ACWR, readiness score)
4. **Technology choice:** Selecting libraries/frameworks with lock-in risk (e.g., workout scheduling, sync backends)
5. **Migration strategy:** Database schema changes affecting multiple milestones
6. **Performance trade-off:** Choosing between accuracy and speed (e.g., caching gate results)

### ADR Template (MADR)
```markdown
# ADR-NNNN: Title

## Status
[Proposed | Accepted | Deprecated | Superseded by ADR-XXXX]

## Context
What is the issue motivating this decision? What constraints exist?

## Decision
What is the change we're proposing/accepting? Be specific.

## Consequences
### Positive
- Benefit 1
- Benefit 2

### Negative
- Trade-off 1
- Mitigation for trade-off 1

### Neutral
- Related changes required

## Alternatives Considered
### Option 1: [Name]
- Pros: ...
- Cons: ...
- Why rejected: ...

## References
- Link to PR, issue, or research doc
- Related ADRs
```

### ADR Workflow
1. **Draft:** Create ADR with status `Proposed` on a feature branch
2. **Review:** Include ADR in PR; reviewers validate rationale
3. **Accept:** Merge with status `Accepted`; update AGENTS.md or `.cursor/rules/*.mdc` if process changes
4. **Supersede:** If a later ADR reverses a decision, mark original as `Superseded by ADR-XXXX`

### ADR Updates
- ADRs are immutable once accepted—don't edit Context/Decision/Consequences
- To reverse or refine: write a new ADR and mark the old one `Superseded`
- Typo fixes and clarifications are OK with a note at the bottom

## Consequences
### Positive
- **Agents can self-correct:** When guidelines conflict, AGENTS.md now instructs: "pause for an ADR" → agents know to check `docs/adr/` first
- **Faster onboarding:** New contributors see the "why" behind non-obvious choices
- **Reduced re-work:** Settled decisions aren't relitigated in every PR

### Negative
- **Overhead:** Writing ADRs takes 10–20 minutes; some decisions are obvious in hindsight
  - *Mitigation:* Only write for "significant" decisions (see "When to Write" above); skip for trivial choices
- **Discovery:** ADRs can get stale if not linked from README or module docs
  - *Mitigation:* Cross-reference ADRs in AGENTS.md and relevant module READMEs

### Neutral
- Requires discipline to update status when superseding

## Alternatives Considered
### Option 1: Google Docs or Notion
- **Pros:** Rich formatting, collaborative comments
- **Cons:** Out-of-repo, harder to version control, no CI validation
- **Why rejected:** ADRs must live alongside code for git blame/grep discoverability

### Option 2: GitHub Discussions or Issues
- **Pros:** Built-in threading, notification
- **Cons:** Ephemeral, hard to link from code, no enforced structure
- **Why rejected:** ADRs are permanent artifacts; discussions are transient

### Option 3: Inline code comments
- **Pros:** Zero distance from implementation
- **Cons:** Scattered, hard to search, can't document rejected alternatives
- **Why rejected:** Architectural context is broader than single files

## References
- [MADR format](https://adr.github.io/madr/)
- [Architectural Decision Records (Michael Nygard)](https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions)
- AGENTS.md: "pause for an ADR if guidelines conflict"
