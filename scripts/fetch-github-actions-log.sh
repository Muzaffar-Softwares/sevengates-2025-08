#!/usr/bin/env bash

set -euo pipefail

usage() {
    local code=${1:-1}
    cat <<'EOF'
Usage:
  scripts/fetch-github-actions-log.sh [--run RUN_ID] [--job JOB_ID] [--url JOB_OR_RUN_URL] [--repo owner/name]

Examples:
  GITHUB_API_TOKEN=ghp_xxx scripts/fetch-github-actions-log.sh --run 19129948698
  GITHUB_API_TOKEN=ghp_xxx scripts/fetch-github-actions-log.sh --job 54669325445
  GITHUB_API_TOKEN=ghp_xxx scripts/fetch-github-actions-log.sh --url https://github.com/org/repo/actions/runs/19129948698/job/54669325445

Notes:
  - Provide a Classic PAT or fine-grained token with at least "Actions: Read" / "Repo: Metadata" scope via GITHUB_API_TOKEN or GH_TOKEN.
  - REPO defaults to Muzaffar-Softwares/sevengates-2025-08 unless overridden via --repo or GITHUB_REPOSITORY.
EOF
    exit "${code}"
}

REPO=${GITHUB_REPOSITORY:-"Muzaffar-Softwares/sevengates-2025-08"}
TOKEN=${GITHUB_API_TOKEN:-${GH_TOKEN:-}}
RUN_ID=""
JOB_ID=""
URL_INPUT=""

while [[ $# -gt 0 ]]; do
    case "$1" in
        --run)
            RUN_ID=${2:-}
            shift 2
            ;;
        --job)
            JOB_ID=${2:-}
            shift 2
            ;;
        --url)
            URL_INPUT=${2:-}
            shift 2
            ;;
        --repo)
            REPO=${2:-}
            shift 2
            ;;
        -h|--help)
            usage 0
            ;;
        *)
            echo "Unknown argument: $1" >&2
            usage
            ;;
    esac
done

if [[ -n "${URL_INPUT}" ]]; then
    if [[ "${URL_INPUT}" =~ runs/([0-9]+) ]]; then
        RUN_ID=${RUN_ID:-"${BASH_REMATCH[1]}"}
    fi
    if [[ "${URL_INPUT}" =~ job/([0-9]+) ]]; then
        JOB_ID=${JOB_ID:-"${BASH_REMATCH[1]}"}
    fi
fi

if [[ -z "${RUN_ID}" && -z "${JOB_ID}" ]]; then
    echo "error: supply --run, --job, or --url" >&2
    usage
fi

if [[ -z "${TOKEN}" ]]; then
    cat >&2 <<'EOF'
error: set GITHUB_API_TOKEN (preferred) or GH_TOKEN with a PAT that can access this repo.
Tip: create a classic PAT with repo:status + repo:read or fine-grained token with Actions read access.
EOF
    exit 1
fi

API_ROOT="https://api.github.com/repos/${REPO}"
HEADERS=(
    -H "Accept: application/vnd.github+json"
    -H "Authorization: Bearer ${TOKEN}"
    -H "X-GitHub-Api-Version: 2022-11-28"
)

request_json() {
    local path=$1
    curl --fail --silent --show-error "${HEADERS[@]}" "${API_ROOT}${path}"
}

tmp_files=()
cleanup() {
    for f in "${tmp_files[@]:-}"; do
        [[ -f "$f" ]] && rm -f "$f"
    done
}
trap cleanup EXIT

print_run_summary() {
    local run_json
    run_json=$(request_json "/actions/runs/${RUN_ID}")
    echo "== Workflow Run ${RUN_ID} :: ${REPO} =="
    python3 - "$RUN_ID" <<'PY'
import json, sys
run = json.load(sys.stdin)
print(f"Name      : {run.get('name')}")
print(f"Event     : {run.get('event')}")
print(f"Status    : {run.get('status')} -> {run.get('conclusion')}")
print(f"Branch    : {run.get('head_branch')} @ {run.get('head_commit', {}).get('id', '')}")
print(f"Triggered : {run.get('created_at')}")
print(f"Updated   : {run.get('updated_at')}")
print(f"HTML URL  : {run.get('html_url')}")
PY

    echo ""
    echo "Jobs:"
    local jobs_json
    jobs_json=$(request_json "/actions/runs/${RUN_ID}/jobs?per_page=100")
    python3 <<'PY' <<<"$jobs_json"
import json
data = json.load(sys.stdin)
jobs = data.get("jobs", [])
if not jobs:
    print("  (no jobs reported)")
else:
    for job in jobs:
        print(f"  - {job['id']}: {job['name']} :: {job['status']} -> {job['conclusion']} ({job['html_url']})")
PY
}

print_job_summary() {
    local job_json
    job_json=$(request_json "/actions/jobs/${JOB_ID}")
    echo "== Job ${JOB_ID} Details =="
    python3 <<'PY' <<<"$job_json"
import json
job = json.load(sys.stdin)
print(f"Name      : {job.get('name')}")
print(f"Run ID    : {job.get('run_id')}")
print(f"Status    : {job.get('status')} -> {job.get('conclusion')}")
print(f"Started   : {job.get('started_at')}")
print(f"Completed : {job.get('completed_at')}")
print(f"Runner    : {job.get('runner_name') or job.get('runner_group_name') or 'N/A'}")
print(f"HTML URL  : {job.get('html_url')}")
steps = job.get("steps") or []
if steps:
    print("")
    print("Steps:")
    for step in steps:
        print(f"  - {step['number']:>2}: {step['name']} :: {step['status']} -> {step.get('conclusion')}")
PY
}

print_job_logs() {
    local zip_file
    zip_file=$(mktemp)
    tmp_files+=("$zip_file")
    curl --fail --silent --show-error \
        -H "Authorization: Bearer ${TOKEN}" \
        -H "X-GitHub-Api-Version: 2022-11-28" \
        "${API_ROOT}/actions/jobs/${JOB_ID}/logs" \
        --output "$zip_file"

    echo ""
    echo "== Logs =="
    python3 - "$zip_file" <<'PY'
import sys, zipfile
zip_path = sys.argv[1]
with zipfile.ZipFile(zip_path) as zf:
    for name in zf.namelist():
        print(f"----- {name} -----")
        data = zf.read(name)
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            text = data.decode("utf-8", errors="replace")
        print(text.rstrip())
PY
}

if [[ -n "${RUN_ID}" ]]; then
    print_run_summary
    echo ""
fi

if [[ -n "${JOB_ID}" ]]; then
    print_job_summary
    print_job_logs
fi
