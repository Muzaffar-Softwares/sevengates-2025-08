#!/usr/bin/env node
import { readFile, writeFile } from 'fs/promises'

const GITHUB_TOKEN = process.env.GITHUB_TOKEN
const REPO = process.env.GITHUB_REPOSITORY
const ROADMAP_PATH = 'docs/DEVELOPMENT_ROADMAP.md'

if (!GITHUB_TOKEN || !REPO) {
  console.error('GITHUB_TOKEN and GITHUB_REPOSITORY must be set')
  process.exit(1)
}

async function ghSearch(query) {
  const url = new URL('https://api.github.com/search/issues')
  url.searchParams.set('q', query)
  const res = await fetch(url, {
    headers: {
      Authorization: `Bearer ${GITHUB_TOKEN}`,
      Accept: 'application/vnd.github+json',
      'X-GitHub-Api-Version': '2022-11-28',
      'User-Agent': 'roadmap-sync-script'
    }
  })
  if (!res.ok) throw new Error(`GitHub search failed ${res.status}`)
  return res.json()
}

async function isComplete(taskId) {
  const prQ = `repo:${REPO} ${taskId} is:pr is:merged`
  const pr = await ghSearch(prQ)
  if (pr.total_count > 0) return true
  const issueQ = `repo:${REPO} ${taskId} is:issue is:closed`
  const is = await ghSearch(issueQ)
  return is.total_count > 0
}

async function main() {
  const md = await readFile(ROADMAP_PATH, 'utf8')
  const lines = md.split(/\r?\n/)

  const taskLine = /^(\s*-\s*\[( |x)\]\s*)(TASK-[A-Z]+-\d+)(.*)$/
  const candidates = []
  for (let i = 0; i < lines.length; i++) {
    const m = lines[i].match(taskLine)
    if (m && m[2] === ' ') candidates.push({ i, prefix: m[1], id: m[3], suffix: m[4] })
  }

  const ids = Array.from(new Set(candidates.map(c => c.id)))
  const status = {}
  for (const id of ids) {
    try { status[id] = await isComplete(id) } catch { status[id] = false }
  }

  let changed = false
  for (const c of candidates) {
    if (status[c.id]) {
      lines[c.i] = `${c.prefix.replace('[ ]', '[x]')}${c.id}${c.suffix}`
      changed = true
    }
  }

  if (changed) await writeFile(ROADMAP_PATH, lines.join('\n'), 'utf8')
  console.log(changed ? 'Roadmap updated' : 'No changes')
}

main().catch(e => { console.error(e); process.exit(1) })


