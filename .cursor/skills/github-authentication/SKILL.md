---
name: github-authentication
description: Diagnoses and resolves GitHub authentication failures for gh and git workflows in WSL, including invalid keyring tokens, SSH/PAT mismatches, and private Actions log access. Use when users mention gh auth/login/token errors, push/PR permission failures, or GitHub 404/unauthorized responses.
---

# GitHub Authentication

## Purpose

Fix GitHub authentication issues quickly and safely for this repository.

## When To Apply

Apply this skill when the user reports any of the following:
- `gh auth status` failures (invalid token, keyring errors, not logged in)
- `git push` or PR creation auth failures
- permission denied errors over SSH
- private GitHub Actions logs returning 404/unauthorized

## Guardrails

- Never expose token values in command output.
- Never write tokens to repository files.
- Store persistent tokens only in user shell profile files (for this repo, prefer `~/.profile` in WSL).
- Prefer least-privilege PAT scopes and explain why additional scopes are required.

## Workflow

### 1) Diagnose first (no changes yet)

Run:

```bash
gh auth status
git remote -v
```

Interpret quickly:
- If `gh` token is invalid but remote is SSH and SSH works, this is usually a **GitHub CLI auth issue only**.
- If SSH remote exists and push fails, verify SSH auth path.
- If HTTPS remote exists, token/credential helper is likely the issue.

### 2) Validate transport path

If remote uses SSH, run:

```bash
ssh -T git@github.com
git ls-remote origin
```

If remote uses HTTPS, verify `gh` auth and PAT validity before retrying push/PR operations.

### 3) Select the best auth method for current context

Use the method that minimizes user friction:

1. **Non-interactive preferred when env token exists**
   - Check token presence only (not value):

   ```bash
   if [ -n "$GITHUB_PERSONAL_ACCESS_TOKEN" ]; then echo TOKEN_PRESENT; elif [ -n "$GITHUB_TOKEN" ]; then echo TOKEN_PRESENT; else echo TOKEN_MISSING; fi
   ```

   - If present, login with token:

   ```bash
   printf '%s' "${GITHUB_PERSONAL_ACCESS_TOKEN:-$GITHUB_TOKEN}" | gh auth login -h github.com --with-token
   ```

2. **Interactive fallback when token is missing or rejected**

   ```bash
   gh auth login -h github.com --git-protocol ssh --web
   ```

3. **If stale/invalid account exists, clear it first**

   ```bash
   gh auth logout -h github.com -u <account>
   ```

### 4) Repository default (required for this project)

Set and verify default repository:

```bash
gh repo set-default Muzaffar-Softwares/sevengates-2025-08
gh repo set-default --view
```

Without this, `gh pr` commands may fail even when authentication is valid.

### 5) WSL persistence checks

If auth works now but fails later in agent sessions, verify login-shell token loading:

```bash
bash -lc 'echo ${GITHUB_PERSONAL_ACCESS_TOKEN:+TOKEN_PRESENT}'
```

If missing, advise storing token in `~/.profile` (not only `~/.bashrc`).

### 6) Private Actions logs 404 fallback

When run/job logs return 404 due private repo auth:
- Use `GITHUB_API_TOKEN` with read-only Actions/Metadata access.
- Fetch logs through helper script:

```bash
scripts/fetch-github-actions-log.sh --url <run-or-job-url>
```

## Output Format

Use **brief by default**, detailed only when needed.

### Success response (default)
- Root cause (one line)
- Actions taken (2-4 bullets)
- Current status (`resolved` / `partially resolved`)
- Any remaining user action (for interactive browser/device confirmation)

### Failure response (expanded)
- Which command failed
- Exit status
- Key stderr summary
- Next fix attempt and why

## Quick Playbooks

### A) `gh auth status` says token invalid
1. `gh auth logout -h github.com -u <account>`
2. Re-auth via env token if present, otherwise `--web`
3. `gh auth status`
4. `gh repo set-default ...` and verify

### B) Push fails on SSH repo but `gh` is logged in
1. Check `ssh -T git@github.com`
2. If SSH fails, fix SSH key path (outside `gh`)
3. Re-test with `git ls-remote origin`

### C) `gh pr create` cannot resolve repository
1. `gh repo set-default Muzaffar-Softwares/sevengates-2025-08`
2. Re-run `gh pr` command

## Additional Resources

- For concrete incident walkthroughs and response examples, see [examples.md](examples.md).

