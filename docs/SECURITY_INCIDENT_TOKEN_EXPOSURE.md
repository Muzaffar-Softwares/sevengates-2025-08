# Security Incident: GitHub PAT Exposure

**Date Discovered:** 2025-11-26  
**Date Resolved:** 2025-11-26  
**Severity:** CRITICAL  
**Status:** RESOLVED

## Issue
A GitHub personal access token was committed to `.cursor/mcp.json` and `.vscode/mcp.json` in commits:
- `308c80b` - Initial addition (feature/TASK-DEV-001-tooling-config)
- `b344610` - Modification (origin/testing-generate-agents.md)

**Exposed Token (REVOKED):** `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`

## Actions Taken
1. ✅ Added `.cursor/mcp.json` and `.vscode/mcp.json` to `.gitignore`
2. ✅ Removed token from both files (replaced with placeholder)
3. ✅ Token revoked at GitHub
4. ✅ New token generated and stored securely in `~/.profile` (per AGENTS.md guidelines)
5. ✅ Verified no secrets remain in tracked files

## Historical Reference: Manual Steps That Were Required

### 1. Revoke the Exposed Token (CRITICAL - DO THIS FIRST)
```bash
# Visit GitHub and revoke the token immediately:
# https://github.com/settings/tokens
# Find token ending in: ...O4FJNICTS42yrxcJ
# Click "Delete" or "Revoke"
```

### 2. Remove Files from Git History
Since the token is in git history, you need to remove it:

```bash
# Option A: Using git filter-repo (recommended)
pip install git-filter-repo
git filter-repo --path .cursor/mcp.json --path .vscode/mcp.json --invert-paths --force

# Option B: Using BFG Repo-Cleaner
# Download from: https://rtyley.github.io/bfg-repo-cleaner/
java -jar bfg.jar --delete-files "{mcp.json}" .

# After either option, force push:
git push origin --force --all
git push origin --force --tags
```

### 3. Generate New Token
```bash
# Create a new GitHub PAT at:
# https://github.com/settings/tokens/new
# 
# Required scopes depend on your MCP usage, typically:
# - repo (for private repos)
# - read:org (if needed)
# 
# Store it securely in your local config (NOT in git)
```

### 4. Update Local Configs (Not Tracked by Git)
```bash
# Edit .cursor/mcp.json and .vscode/mcp.json locally
# Replace "YOUR_GITHUB_TOKEN_HERE" with your new token
# These files are now in .gitignore and won't be committed
```

### 5. Verify Clean State
```bash
# Ensure no secrets in tracked files:
git grep -i "github_pat"
git grep -i "ghp_"

# Verify gitignore is working:
git status .cursor/mcp.json .vscode/mcp.json
# Should show: "nothing to commit" or not listed
```

## Prevention Measures Implemented
- ✅ Added MCP config files to `.gitignore`
- ✅ Updated AGENTS.md with token storage guidelines (use `~/.profile`, not workspace files)
- ✅ Configured MCP to use environment variables instead of hardcoded tokens

## Lessons Learned
1. **Never commit tokens to workspace config files** - Use `~/.profile` or environment variables
2. **MCP config belongs in user-level settings** - `~/.kiro/settings/mcp.json`, not workspace `.cursor/mcp.json`
3. **Token scope matters** - Use fine-grained PATs with minimal permissions
4. **Immediate revocation is critical** - Exposed tokens must be revoked within minutes, not hours

## Future Improvements to Consider
- Add pre-commit hook to scan for token patterns (`github_pat_`, `ghp_`, etc.)
- Enable GitHub secret scanning alerts for the repository
- Document token rotation schedule in security policy

## References
- Security Policy: AGENTS.md (Security & Operational Hygiene section)
- GitHub Token Management: https://github.com/settings/tokens
- Git History Rewriting: https://git-scm.com/book/en/v2/Git-Tools-Rewriting-History
