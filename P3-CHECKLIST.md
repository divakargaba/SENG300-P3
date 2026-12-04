# P3 team checklist

**Reference files:** the `main` branch of [divakargaba/SENG300-P3](https://github.com/divakargaba/SENG300-P3). It is the P2 `main` with all of P3 on top. Copy each listed file from there.

**Do all work here:** [SENG-300-PROJECT](https://github.com/micobenissa/SENG-300-PROJECT)

**Due:** Wednesday, 9 December 2026 at 11:59 PM.

## Responsibilities

Each P3 issue extends the part you built in P1 and P2. Create one GitHub issue per row first, then replace `P3-n` with the real issue number.

| Person | Issue to claim | Builds on | Responsible for | Reviewer |
| --- | --- | --- | --- | --- |
| Selina | P3-1 | #3 rooms, P2 suggestions | Room closure record with its interval rules, tests, and the expanded `RoomTest` that never reached `main` in P2 | Saarim |
| Sardar | P3-2 | #5 drafts and state, P2 scheduled events | Closures and rescheduling history in the application state, moving a scheduled event, the versioned save format and P2 migration | Abdullah |
| Raman | P3-3 | #8 sample data, P2 fixtures | Migration tests against the unchanged P2 sample, and the P3 sample file | Divakar |
| Saarim | P3-4 | #4 availability, P2 eligibility | Room closure scheduling rule, replacement suggestions in the engine, tests | Selina |
| Divakar | P3-5 | #2 students, P2 roster | Replacement preview: who can attend, who loses eligibility, which responses reset; tests | Sardar |
| Abdullah | P3-6 | #6 operations and storage, P2 operations | Closure and replacement operations in the service, undo/redo of each, restart tests | Mico |
| Mico | P3-7 | #7 command-line interface | Room closures, Reschedule and History menus, the NEEDS_REPLAN marker, migration messages, tests | Raman |
| Raman | P3-8 | #8 final checks | P3 documents, test results, release record and attribution | Divakar |

Divakar is the P3 release coordinator (Raman did P2): he checks the final clean-clone build and tags `p3`.

## Commit checklist

- [ ] **Before anything:** tag P2. `p2` was never pushed.
- [ ] **P3-1 — Selina:** room closure record, tests and expanded `RoomTest`.
- [ ] **P3-2 — Sardar:** state, moved events, history record, save format and migration.
- [ ] **P3-3 — Raman:** migration tests and P3 sample file.
- [ ] **P3-4 — Saarim:** closure rule, replacement suggestions and tests.
- [ ] **P3-5 — Divakar:** replacement preview, planner and tests.
- [ ] **P3-6 — Abdullah:** service operations, undo/redo and tests.
- [ ] **P3-7 — Mico:** CLI menus and tests.
- [ ] **P3-8 — Raman:** documents, results and attribution.

**Tag P2 first** (once, by Raman or Divakar):

```text
git switch main
git pull --ff-only origin main
git tag p2 32018fb
git push origin p2
```

`32018fb` is the merge of PR #34, the last P2 change on `main`.

**Merge order:** P3-1 → P3-2 → P3-3, P3-4 and P3-5 can happen together → merge all three → P3-6 → P3-7 → P3-8. After P3-8 is merged, tag the merge commit `p3`.

The order matters because each step builds on the one before. We checked it: starting from the P2 `main` and adding each step in this order, the project compiles and all tests pass after every step. P3-3, P3-4 and P3-5 also each pass on their own on top of P3-2.

| After merging | Total tests expected |
| --- | --- |
| P2 `main` today | 194 |
| P3-1 | 229 |
| P3-2 | 236 |
| P3-3 | 247 |
| P3-4 | 253 |
| P3-5 | 259 |
| P3-6 | 292 |
| P3-7 | 299 |
| P3-8 | 299 |

The P3-3 to P3-5 rows assume that order. Alone on top of P3-2 the totals are 247 (P3-3), 242 (P3-4) and 242 (P3-5).

**For your turn:**

1. Assign your issue to yourself.
2. Update your local `main`, then create your branch.
3. Add only the files listed under your name below.
4. Run the listed checks, commit and push.
5. Open a PR and request your reviewer from the table.
6. Merge after review and passing checks.

## Rules

1. Claim only the issue listed under your name. On GitHub, click **Assign yourself**.
2. Work in the SENG-300-PROJECT repo. The reference repo is only the source of the files.
3. Copy the complete file into the same path in your branch. Download the file or copy it from a clone; do not retype it. Keep the other files untouched.
4. Keep `.git/`, `target/`, `data/` and `exports/` out of anything you stage. (`docs/` is allowed only for Raman's P3-8.)
5. Stop if a test or the build fails. Fix it before committing.
6. Open your PR into `main`, include the actual test command and result, and get the named reviewer's approval before merging.
7. Link your issue with `refs #n`; use `closes #n` only when its full behaviour is verified.
8. `CampusPlanService.java` belongs to Abdullah only, as in P1 and P2. Nobody else edits it.
9. Run Maven from the repo root. Some tests read `sample-data/` relative to the folder you run from.
10. Read your files and run your tests before you open the PR. You will be asked to explain your own part in the individual demonstration.

## Get ready

Clone the reference once, next to your work folder, so you can copy files from it:

```text
git clone https://github.com/divakargaba/SENG300-P3.git SENG300-P3-reference
```

Before starting each new branch, in your work folder:

```text
git switch main
git pull --ff-only origin main
```

Use JDK 21. Run all commands from the repo folder. On macOS/Linux, use `./mvnw` in place of `.\mvnw.cmd`.

## Selina — P3-1: room closures

Claim P3-1. Reviewer: **Saarim**. Start from the current `main`.

This extends your room work. A `RoomClosure` is a time when one room cannot be used. It follows the same interval rules as availability (inside 08:00-22:00, 30-minute boundaries, start before end) and can say whether it overlaps a room and time. Your expanded `RoomTest` from the P1 feedback (issue #25) never reached `main`, so it goes in here too.

```text
git switch -c selina/p3-closures
```

Paste these files:

- `src/main/java/campusplan/domain/RoomClosure.java` (new)
- `src/test/java/campusplan/domain/RoomClosureTest.java` (new)
- `src/test/java/campusplan/domain/RoomTest.java` (replaces the file on `main`; 21 cases instead of 1)

Check:

```text
.\mvnw.cmd "-Dtest=RoomClosureTest,RoomTest" test
.\mvnw.cmd clean verify
```

Save and push:

```text
git add -- src/main/java/campusplan/domain/RoomClosure.java src/test/java/campusplan/domain/RoomClosureTest.java src/test/java/campusplan/domain/RoomTest.java
git commit -m "add room closure record and room boundary tests"
git push -u origin selina/p3-closures
```

Open a PR from `selina/p3-closures` into `main`. Link P3-1, add your actual test result, and ask **Saarim** to review.

## Sardar — P3-2: state, moved events and save format

Claim P3-2. Reviewer: **Abdullah**. Start after P3-1 has merged.

This extends your events and application state. The state now holds room closures and a rescheduling history, and it can tell whether a scheduled event needs replanning (its room is closed for part of its time). That flag is worked out from the closures and never stored. `DraftEvent.movedTo` moves a scheduled event: a new date or time resets every response to PENDING, a room-only move keeps them.

The save format changes in the same PR, because a state with two new lists cannot load old files without it. `JsonStorage` writes `"version": 3`, loads P1 and P2 files that have no version, and copies the original to `<file>.p2-backup` before the first save in the new format. **All five main files must go in together**, or P1 and P2 files stop loading. That is why Abdullah, who owns storage, reviews this one.

```text
git switch -c sardar/p3-state
```

Paste these files:

- `src/main/java/campusplan/domain/RescheduleRecord.java` (new)
- `src/main/java/campusplan/domain/AppState.java` (replaces the P2 file)
- `src/main/java/campusplan/domain/DraftEvent.java` (replaces the P2 file)
- `src/main/java/campusplan/persistence/JsonStorage.java` (replaces the P2 file)
- `src/main/java/campusplan/persistence/Storage.java` (replaces the P2 file)
- `src/test/java/campusplan/domain/ClosureStateTest.java` (new)

The four-list `AppState` constructor is kept, so no P1 or P2 code or test has to change.

Check:

```text
.\mvnw.cmd "-Dtest=ClosureStateTest,AppStateTest,ScheduledEventTest,JsonStorageTest,ScheduledStorageTest,SampleDataTest" test
.\mvnw.cmd clean verify
```

Save and push:

```text
git add -- src/main/java/campusplan/domain/RescheduleRecord.java src/main/java/campusplan/domain/AppState.java src/main/java/campusplan/domain/DraftEvent.java src/main/java/campusplan/persistence/JsonStorage.java src/main/java/campusplan/persistence/Storage.java src/test/java/campusplan/domain/ClosureStateTest.java
git commit -m "add closures and rescheduling history to app state and version the save format"
git push -u origin sardar/p3-state
```

Open a PR from `sardar/p3-state` into `main`. Link P3-2, add your actual test result, and ask **Abdullah** to review.

## Raman — P3-3: migration tests and P3 sample

Claim P3-3. Reviewer: **Divakar**. Start after P3-2 has merged.

This extends your sample files and storage tests. `MigrationTest` loads the P2 sample exactly as you saved it in P2 and checks that IDs and responses survive, that loading does not write, that the first save makes a byte-identical backup, and that broken files, unknown versions and a failed backup leave the original alone. `p3-sample.json` is a P3 save made from the P2 sample: four closures, the scheduled event moved to another room, and its history.

**Do not edit `sample-data/p2-sample.json`.** The tests need it unchanged.

```text
git switch -c raman/p3-migration
```

Paste these files:

- `src/test/java/campusplan/persistence/MigrationTest.java` (new)
- `sample-data/p3-sample.json` (new)

Check:

```text
.\mvnw.cmd "-Dtest=MigrationTest,SampleDataTest,ScheduledStorageTest" test
.\mvnw.cmd clean verify
```

Save and push:

```text
git add -- src/test/java/campusplan/persistence/MigrationTest.java sample-data/p3-sample.json
git commit -m "add migration tests and p3 sample file"
git push -u origin raman/p3-migration
```

Open a PR from `raman/p3-migration` into `main`. Link P3-3, add your actual test result, and ask **Divakar** to review.

## Saarim — P3-4: closure rule and replacement suggestions

Claim P3-4. Reviewer: **Selina**. Start after P3-2 has merged.

This extends your eligibility and planning-context work. `RoomOpenRule` is a fifth scheduling rule: a candidate in a room that is closed for any part of its time is rejected, and counted with the room rejections. `SuggestionEngine` gets the new rule in its standard list and a `suggestReplacements` method, which searches for other rooms and times for an event that is already scheduled and leaves out the plan it has now. Your P2 eligibility already ignores the event being planned, which is what makes replacements ignore only that event's own booking and acceptances.

`SuggestionEngine.java` was Selina's file in P2, so she reviews this one.

```text
git switch -c saarim/p3-closure-rule
```

Paste these files:

- `src/main/java/campusplan/application/scheduling/RoomOpenRule.java` (new)
- `src/main/java/campusplan/application/scheduling/SuggestionEngine.java` (replaces the P2 file)
- `src/test/java/campusplan/application/scheduling/RoomOpenRuleTest.java` (new)

Check:

```text
.\mvnw.cmd "-Dtest=RoomOpenRuleTest,SuggestionEngineTest,SuggestionPerformanceTest" test
.\mvnw.cmd clean verify
```

Save and push:

```text
git add -- src/main/java/campusplan/application/scheduling/RoomOpenRule.java src/main/java/campusplan/application/scheduling/SuggestionEngine.java src/test/java/campusplan/application/scheduling/RoomOpenRuleTest.java
git commit -m "add room closure rule and replacement suggestions"
git push -u origin saarim/p3-closure-rule
```

Open a PR from `saarim/p3-closure-rule` into `main`. Link P3-4, add your actual test result, and ask **Selina** to review.

## Divakar — P3-5: replacement preview

Claim P3-5. Reviewer: **Sardar**. Start after P3-2 has merged.

This is the participant side of rescheduling. Before an event is moved, `ReplacementPlanner` works out who can attend the proposed room and time, who can attend now but would not be able to, and which recorded responses would go back to PENDING. A room-only change resets nothing. `ReplacementPreview` is the record that carries that answer to the service and the CLI. Both only read the state.

```text
git switch -c divakar/p3-preview
```

Paste these files:

- `src/main/java/campusplan/application/ReplacementPreview.java` (new)
- `src/main/java/campusplan/application/ReplacementPlanner.java` (new)
- `src/test/java/campusplan/application/ReplacementPlannerTest.java` (new)

Check:

```text
.\mvnw.cmd "-Dtest=ReplacementPlannerTest" test
.\mvnw.cmd clean verify
```

Save and push:

```text
git add -- src/main/java/campusplan/application/ReplacementPreview.java src/main/java/campusplan/application/ReplacementPlanner.java src/test/java/campusplan/application/ReplacementPlannerTest.java
git commit -m "add replacement preview and planner"
git push -u origin divakar/p3-preview
```

Open a PR from `divakar/p3-preview` into `main`. Link P3-5, add your actual test result, and ask **Sardar** to review.

## Abdullah — P3-6: closure and replacement operations

Claim P3-6. Reviewer: **Mico**. Start after P3-3, P3-4 and P3-5 have merged.

This extends your application operations. The service gains adding, listing and removing closures, the list of events needing replan, replacement suggestions, the preview, and confirming a replacement. Confirming works the preview out again and rejects it if anything changed. The move, the response reset and the history entry are committed as one command, so one undo restores all three. Recording ACCEPTED is now rejected for an event in a closed room.

```text
git switch -c abdullah/p3-operations
```

Paste these files:

- `src/main/java/campusplan/application/CampusPlanService.java` (replaces the P2 file)
- `src/test/java/campusplan/application/ClosureServiceTest.java` (new)
- `src/test/java/campusplan/application/ReplacementServiceTest.java` (new)
- `src/test/java/campusplan/persistence/ClosureRestartTest.java` (new)

Check:

```text
.\mvnw.cmd "-Dtest=ClosureServiceTest,ReplacementServiceTest,ClosureRestartTest,SchedulingServiceTest,UndoRedoTest,CampusPlanServiceTest" test
.\mvnw.cmd clean verify
```

Save and push:

```text
git add -- src/main/java/campusplan/application/CampusPlanService.java src/test/java/campusplan/application/ClosureServiceTest.java src/test/java/campusplan/application/ReplacementServiceTest.java src/test/java/campusplan/persistence/ClosureRestartTest.java
git commit -m "add closure and replacement operations"
git push -u origin abdullah/p3-operations
```

Open a PR from `abdullah/p3-operations` into `main`. Link P3-6, add your actual test result, and ask **Mico** to review.

## Mico — P3-7: CLI menus

Claim P3-7. Reviewer: **Raman**. Start after P3-6 has merged.

This extends your command-line interface. The Scheduling menu gains 7 (Room closures), 8 (Reschedule an event) and 9 (Rescheduling history). Flagged events show `NEEDS_REPLAN` on the main menu, in event lists and in event details. `Main` says when the data file is in the P1/P2 format, and Save reports where the original was kept. The menu title becomes `CampusPlan | P3`, which is the one-line change in `SchedulingConsoleTest`.

```text
git switch -c mico/p3-cli
```

Paste these files:

- `src/main/java/campusplan/cli/ConsoleApp.java` (replaces the P2 file)
- `src/main/java/campusplan/Main.java` (replaces the P2 file)
- `src/test/java/campusplan/cli/ClosureConsoleTest.java` (new)
- `src/test/java/campusplan/cli/SchedulingConsoleTest.java` (replaces the P2 file; one assertion changed)

Check:

```text
.\mvnw.cmd "-Dtest=ClosureConsoleTest,SchedulingConsoleTest,ConsoleAppTest" test
.\mvnw.cmd clean verify
```

The full suite should now show 299 tests.

Save and push:

```text
git add -- src/main/java/campusplan/cli/ConsoleApp.java src/main/java/campusplan/Main.java src/test/java/campusplan/cli/ClosureConsoleTest.java src/test/java/campusplan/cli/SchedulingConsoleTest.java
git commit -m "add closure, reschedule and history menus"
git push -u origin mico/p3-cli
```

Open a PR from `mico/p3-cli` into `main`. Link P3-7, add your actual test result, and ask **Raman** to review.

## Raman — P3-8: documents and results

Claim P3-8. Reviewer: **Divakar**. Start writing any time, but open the PR after P3-7 has merged so the results are real.

```text
git switch -c raman/p3-docs
```

Paste these files:

- `docs/change_impact.md` (new)
- `docs/requirements.md`
- `docs/design.md`
- `docs/pattern_catalogue.md`
- `docs/plan.md`
- `docs/changelog.md`
- `docs/traceability.csv`
- `docs/release.txt`
- `docs/test-report/README.md`
- `README.md`

`attribution.md` in the reference is the P2 file, unchanged. `P3-CHECKLIST.md` stays in the reference repo; do not copy it into the submission repo.

Then do these by hand (the files contain placeholders):

- Replace every `P3-n` in `docs/plan.md`, `docs/changelog.md` and `docs/traceability.csv` with the real issue links.
- Run `.\mvnw.cmd clean verify` on a fresh clone of the merged `main`. Check the total is 299. Record the date, commit, machine, Java version, test totals and the ten NFR-03 timings in `docs/test-report/README.md` and `docs/release.txt`, and replace the reports under `docs/test-report/generated/` with the new ones from `target/`.
- Add any defect found during integration to `docs/changelog.md` with its issue and regression test.
- Fill in every member's P3 entry in `attribution.md`, including each person's own AI-use statement and any transcript the course requires. Each member writes their own.
- Write the P3 retrospective at the end of `docs/plan.md`.
- Check with the TA whether the Markdown documents must be PDFs, and export them if so.

Check:

```text
.\mvnw.cmd clean verify
```

Save and push:

```text
git add -- docs README.md attribution.md
git commit -m "add p3 documents, results and attribution"
git push -u origin raman/p3-docs
```

Open a PR from `raman/p3-docs` into `main`. Link P3-8, add your actual test result, and ask **Divakar** to review.

## After everything is merged

1. Divakar: build a fresh clone, confirm 299 tests pass, and tag the final merge commit.

```text
git switch main
git pull --ff-only origin main
git tag p3
git push origin p3
```

2. Everyone: record your part of the demo and add your worklog. The README has a P3 demo script: open the P2 sample, close a room, see the flag, preview and cancel, preview and confirm, view the history, undo, redo, save and restart.
3. Build `p3.zip` from the tagged commit using the list at the end of `docs/release.txt`.
