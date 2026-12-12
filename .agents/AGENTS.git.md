# Git rules

Commit or push only when explicitly requested.

### Branches

- `main` is protected. Direct commits and direct pushes (including `--force` / `--force-with-lease`) to `main` are prohibited; all changes must enter `main` via pull requests from short-lived branches (`feat/<topic>`, `fix/<issue>`, `chore/<task>`).
- Sync your branch with `origin/main` before starting new work when a remote is available.
- Commit on the current feature branch. If currently on `main`, create a new kebab-case branch before committing.
- Do not open pull requests unless told to.

### Commits

- Make small, focused commits and keep branches short-lived so PRs merge cleanly without drifting from `main`.
- Never use plain `--force`. Use `--force-with-lease` only when needed, and never rewrite history on a branch another teammate is actively pushing to without coordinating.

### Commit messages

Format: `<prefix>: <short summary>`

Prefixes:

- `feat:` features, additions, deletions, and overall changes
- `chore:` minor cleanups, typo fixes, refactoring, tidying, and other housekeeping
- `fix:` code fixes

Special prefixes:

- `test:` only when the change touches nothing but tests
- `merge:` for merging branches, and for pull requests
- `docs:` for README or md edits

If a commit mixes kinds of changes, use the prefix of the main change.

Style:

- Keep the summary short and concise
- Write everything in lowercase. Use uppercase only when needed, such as a file name, type, or method
- Examples:
  - `feat: added http outpost`
  - `fix: performance regression when adding outlines`

Extended description:

- Only add one when the summary alone cannot fit the change. Most commits should have none
- Leave a blank line between the summary and the description
- Use `-` for each item that lists a change, in lowercase and concise
- `>` marks a todo or a maybe-later plan. Never write `>` lines or invent todos. Only the user writes those

Example with a description:

```
fix: performance regression when adding outlines

- added the ability to download more
- improve the fetching
```
