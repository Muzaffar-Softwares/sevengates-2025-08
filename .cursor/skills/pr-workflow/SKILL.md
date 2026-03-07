---
name: pr-workflow
description: Creates repo-compliant branches, generates task tokens, commits changes, pushes, and opens GitHub pull requests for this repository. Use when the user asks to create a branch, generate a task token, write a commit, push changes, or open a PR.
---

# PR Workflow

## Purpose

Handle the full repository workflow for shipping a change:
- choose or generate the right task token
- create the correct branch
- commit with the repo's message rules
- push safely
- open a PR against `main`

## When To Apply

Apply this skill when the user asks for any of the following:
- create a new branch
- generate a `TASK-...` token
- commit the current changes
- push the branch
- open or update a GitHub PR

## Guardrails

- Never commit or push without an explicit user request.
- Never amend unless the user explicitly asks, or a hook modifies a commit you just created and the repo rules allow amend.
- Never force-push unless the user explicitly asks.
- Never mint a new token for docs-only changes.
- If token category inference is low-confidence, stop and ask instead of guessing.
- If the current branch already contains unrelated commits ahead of `main`, move the work onto a fresh branch from `origin/main` before opening a PR.

## Quick Workflow

### 1. Inspect git state first

Always check:

```bash
git status --short --branch
git diff
git log --oneline -10
git log --oneline origin/main..HEAD
```

Use this to answer:
- Is the worktree clean or dirty?
- Is the current branch already suitable for this work?
- Would a PR from the current branch include unrelated commits?

### 2. Decide whether to reuse the current branch

- If the current branch is already a clean feature branch for the same task, keep it.
- If the current branch contains unrelated commits ahead of `main`, create a fresh branch from `origin/main` and move only the intended changes onto it.
- Never open a PR that accidentally includes unrelated earlier work.

### 3. Decide whether a task token is required

Docs-only changes are exempt.

Treat the change as docs-only only if the changed files are limited to:
- `docs/**`
- `**/*.md`

For docs-only changes:
- do not mint a new `TASK-...` token
- omit the task token from the commit message
- omit the task token from the PR title/body

For any non-docs change:
- use a user-provided token if one exists
- otherwise generate the next repo-local token

### 4. Generate the next repo-local token

When the user did not provide a token:

1. Infer the category from the request and changed files.
2. Search the repo for existing tokens in that category.
3. Use the next unused integer.

Prefer category inference in this order:

1. The user's wording, if explicit.
2. The changed files.
3. Existing repo naming patterns in `CHANGELOG.md` and `docs/DEVELOPMENT_ROADMAP.md`.

Common mappings in this repo:
- CI/workflows/build hooks/emulator/test runner changes -> `TASK-CI-*`
- docs, README, contribution guides, rules, skills, process guidance -> `TASK-DOCS-*`
- onboarding flow or onboarding UI logic -> `TASK-ONBOARD-*` or an already-established onboarding category visible in the repo
- generic maintenance with no better fit -> ask instead of inventing a weak category

Use repo search to discover the next number, for example:

```bash
rg -o "TASK-CI-[0-9]+" CHANGELOG.md docs/DEVELOPMENT_ROADMAP.md
```

Rules:
- pick the next unused number in the chosen category
- if the category is ambiguous, ask the user instead of guessing
- say clearly that the token is repo-local, inferred from existing patterns

### 5. Create the branch

Preferred branch shape:

```text
feature/<TASK-ID>-short-description
```

Branch rules:
- Use the task token in the branch name for non-docs changes.
- Keep the short description concise and lowercase with hyphens.
- For docs-only changes, use a descriptive branch name and do not mint a token just to satisfy the branch name.

### 6. Draft the commit correctly

Before committing:
- inspect `git status`
- inspect both staged and unstaged diffs
- inspect recent commits for style

Commit rules:
- Use Conventional Commits.
- Focus the message on why.
- Include the task token for code/test/config/workflow changes.
- Omit the task token for docs-only commits.
- Update `CHANGELOG.md` when the repo rules require it.

Good examples:

```text
ci(workflows): align CI automation and docs -- TASK-CI-016
docs(contributing): clarify manual roadmap sync
```

### 7. Push and open the PR

Push with upstream tracking if needed:

```bash
git push -u origin HEAD
```

Open the PR against `main` and include:
- a concise summary of why the change exists
- a test plan
- the task token in the title or body unless the PR is docs-only

If `gh pr create` cannot resolve the repository:
- set the default repo with `gh repo set-default Muzaffar-Softwares/sevengates-2025-08`
- if auth is broken, use the `github-authentication` skill

## Output Format

When the workflow succeeds, report:
- generated or user-provided task token, or note that the change is docs-only
- branch name
- commit hash
- PR URL
- any skipped validation, hooks, or follow-up risks

## Examples

### Example 1: Non-docs CI change without a token

Input:
- user asks to create branch, commit, and open PR
- changes include `.github/workflows/ci.yml`

Expected behavior:
- infer category `CI`
- search repo-local `TASK-CI-*` history
- choose the next unused token
- create `feature/<TASK-ID>-...`
- commit with token
- push and open the PR

### Example 2: Docs-only policy update

Input:
- user asks to commit changes to `docs/CONTRIBUTING.md` and `README.md`

Expected behavior:
- detect docs-only change
- do not mint a new token
- use a docs-style commit without a token
- open a docs-only PR without a task token
