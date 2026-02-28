# GitHub Authentication Examples

## Incident 1: `gh auth status` reports invalid keyring token

### Signals
- `gh auth status` includes `token in keyring is invalid`.
- `git remote -v` shows SSH remote.
- `ssh -T git@github.com` works.

### Action sequence

```bash
gh auth logout -h github.com -u <account>
if [ -n "$GITHUB_PERSONAL_ACCESS_TOKEN" ] || [ -n "$GITHUB_TOKEN" ]; then
  printf '%s' "${GITHUB_PERSONAL_ACCESS_TOKEN:-$GITHUB_TOKEN}" | gh auth login -h github.com --with-token
else
  gh auth login -h github.com --git-protocol ssh --web
fi
gh repo set-default Muzaffar-Softwares/sevengates-2025-08
gh auth status
gh repo set-default --view
```

### Expected summary style
- Root cause: stale/invalid `gh` keyring token
- Actions taken: logout, re-auth, set default repo, verification
- Status: resolved (or partially resolved if interactive browser step pending)

## Incident 2: `git push` fails with SSH permission denied

### Signals
- `git push` returns `Permission denied (publickey)`.
- `git remote -v` uses `git@github.com:...`.

### Action sequence

```bash
ssh -T git@github.com
git ls-remote origin
gh auth status
```

### Interpretation
- If SSH checks fail, issue is SSH key configuration, not `gh` login.
- If SSH checks pass but `gh` fails, issue is CLI auth only.

### Expected summary style
- Root cause: SSH key path/agent issue or CLI-only auth issue
- Actions taken: validated SSH path and repo reachability
- Status: partially resolved unless push succeeds after SSH fix

## Incident 3: Private Actions logs return 404

### Signals
- Browser/CLI access to run/job logs returns 404 despite valid URL.
- Repository is private.

### Action sequence

```bash
export GITHUB_API_TOKEN=ghp_xxx
scripts/fetch-github-actions-log.sh --url <run-or-job-url>
```

### Interpretation
- 404 commonly indicates missing authentication for private Actions logs.
- Use read-only Actions/Metadata access token.

### Expected summary style
- Root cause: unauthenticated access to private run logs
- Actions taken: set `GITHUB_API_TOKEN`, fetched logs via script
- Status: resolved if logs are retrievable
