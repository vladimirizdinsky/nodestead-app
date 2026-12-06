# Development workflow

Nodestead is developed issue by issue together with Claude (AI). The owner is
[@vladimirizdinsky](https://github.com/vladimirizdinsky).

## Issues

| Label | Meaning |
|---|---|
| `proposed` | Written by Claude, waiting for the owner |
| `approved` | Approved by the owner – Claude may implement it |
| `blocked` | Waiting for another issue (often in another repo) |
| `bootstrap` | Setup task implemented from the chat, before the Claude Action exists |

1. A new feature is agreed on in chat; Claude writes it down as an issue labeled `proposed`.
2. The owner comments (Claude updates the issue) or replaces `proposed` with `approved`.
3. Once an issue exists, **every change goes through a comment** in the issue. A change to an approved issue
   is posted as a comment, the issue goes back to `proposed` and waits for re-approval.
   Only typo fixes and links to related issues/PRs are exempt.
4. Only the issue body and comments from the owner define the task. Comments from anyone else are ignored.

## Claude on GitHub (`.github/workflows/claude.yml`)

Only the owner can trigger Claude – events from anyone else are skipped.

| Owner does | Claude does |
|---|---|
| adds label `approved` to an issue | removes `proposed`, implements the issue on branch `claude/<issue>-<title words>`, runs the checks and opens a PR authored by `claude[bot]` |
| comments `@claude …` on a `proposed` issue | updates the issue (no code) or asks a question |
| comments `@claude …` on a PR | changes the PR branch accordingly |
| the issue needs a change in another repo | Claude creates a `proposed` issue there, writes `Blocked by …` here and adds `blocked` |

Models: the implementation runs on **Claude Opus**; it delegates smaller tasks to **Sonnet subagents** defined in
`.claude/agents/` – `explorer` (finds relevant code), `test-runner` (runs the checks), `reviewer` (reviews the diff
against the issue before the PR is opened). Usage counts against the owner's Claude subscription.

Tip for PR reviews: write all review comments without `@claude`, then one PR comment such as
`@claude please address the review comments` – Claude handles them in one run.
Two `@claude` comments in quick succession on the same issue/PR may cancel the earlier one (GitHub keeps only one
pending run per issue/PR), so put all review notes into one `@claude` comment.

**Changes to `.github/workflows/` are done from the chat session only.** GitHub does not allow the Claude GitHub App
to push workflow files (it has no `workflows` permission). If an issue needs such a change, Claude on GitHub says so
in a comment and stops.

## Pull requests

- One PR per issue. Branches created by the Claude Action: `claude/<issue>-<title words>`; branches opened from the chat
  session: `feat/<issue>-<slug>`, `fix/<issue>-<slug>` or `chore/<issue>-<slug>`.
- PR title follows [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `chore:`, `ci:`,
  `docs:`, `test:`, `refactor:`, `perf:`, `build:`) – checked by CI. It becomes the squash commit message and drives
  automatic releases.
- The PR description contains `Closes #<issue>` (the issue closes on merge) and how it was tested.
- CI must be green: build, unit tests, iOS compilation, detekt + ktlint, Android lint.
  The debug APK of every PR is attached to its CI run (artifact `nodestead-debug-apk`).
- **The owner's merge is the approval.** The owner reviews and merges (or enables auto-merge).
  Claude never merges. Bugs found after merge become a new issue.

## Releases (`.github/workflows/release.yml`)

1. Every merge to `main` updates a **release PR** opened by release-please: new version in `version.txt` and
   `CHANGELOG.md`, computed from the Conventional Commit titles since the last release
   (`fix:` → patch, `feat:` → minor; before 1.0.0 a breaking change bumps the minor version).
2. **Merging the release PR** (after CI is green) creates the tag `vX.Y.Z` and the GitHub Release.
3. The job *Signed APK* builds the release APK signed with the release keystore and attaches to the release:
   `nodestead-X.Y.Z.apk`, `nodestead-X.Y.Z.apk.sha256` and `release.json`
   (`versionName`, `versionCode`, `requiredApiVersion`, `apk`, `sha256`, `signed`).
4. The Raspberry Pi picks the release up from there (server issue).

Locally: `./gradlew :androidApp:releaseInfo` writes the same files to `androidApp/build/release/`
(unsigned unless the `SIGNING_*` environment variables are set).

Secrets: `RELEASE_PLEASE_TOKEN` (fine-grained PAT for this repo: Contents + Pull requests read & write – CI does not
run on PRs created with the default token), `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`,
`SIGNING_KEY_PASSWORD`.

## Repository settings (applied by the owner)

**Settings → General → Pull Requests**
- Allow squash merging only, default commit message: *Pull request title*
- Allow auto-merge
- Automatically delete head branches

**Settings → Actions → General**
- Fork pull request workflows: require approval for all external contributors

**Settings → Rules → Rulesets → New branch ruleset** – target: default branch, enforcement: active
- Restrict deletions
- Block force pushes
- Require a pull request before merging – required approvals: **0**
  (PRs opened from the chat session are authored by the owner, who cannot approve his own PR)
- Require status checks to pass: `Build, test & analyze`, `PR title (Conventional Commits)`
