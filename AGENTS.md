# Calino Android agent guide

This is the standalone Kotlin/Jetpack Compose Android app. It does not use the parent Calino repository, WebView, Capacitor, or webcal.

Before substantial work, read [`HANDOFF.md`](HANDOFF.md) for current behavior, architecture and known gaps. [`TODO.md`](TODO.md) is the priority-ordered backlog; unless the user specifies a task, take its next unfinished item and work one item at a time.

## Local infrastructure TODO

- [ ] Resume the authorized Bitwarden Secrets Manager migration for Asahi and Jankyboi. Read [the BWS handover](/home/ivan/reports/BWS-HANDOVER-2026-10-04.md) first: host projects and read-only machine accounts are created and tested, but no secrets are imported and no host integration is deployed. Reuse the recorded resources and follow the handover's resume steps. Keep credentials out of this repository.

## Parity with the web app

The Android app must stay at least 1:1 with the web app in features, feel and
polish, and better where the platform allows. [`docs/web-parity.md`](docs/web-parity.md)
is the checklist that claim is measured against: the view and feature mapping,
the native extras, and the divergences that are deliberate. Add a row there when
either app grows a surface, and say why when a difference is intentional.

## Scope and privacy

- The sample calendar (`FixtureRepository`, the default with no account connected) follows the real date: it is the May 2026 layout moved by whole weeks so it sits around the current week (`SampleClock`, `FixtureRepository(anchor)`). Unit tests construct `FixtureRepository()` and the device suite runs through `CalinoTestRunner`, which sets `SampleClock.frozen`; both stay on the frozen Monday 2026-05-18 contract, so keep that layout stable and add new sample records as offsets from the anchor. Sample events are a first-run choice (`state/SampleCalendarChoice.kt`, `ui/tour/SampleCalendarQuestion.kt`): a fresh install is asked once, before the tour offer; an install that already ran keeps them without being asked; Settings → Calendars & sync has a switch while no account is connected. The question never appears under the frozen test clock.
- Remote calendar/contact access is CalDAV, CardDAV and JMAP (calendars, scheduling, push and contacts), always to the one server the person entered for that account. JMAP is detected from that server's `/.well-known/jmap` and stays on its origin; it is not a new host. Do not add webcal, telemetry, or other hosts. The JMAP plan and wire quirks are in [`docs/jmap-handoff.md`](docs/jmap-handoff.md).
- Approved exceptions are narrowly scoped: user-triggered AI photo import to the provider the person configured; the in-app stable-release check against Calino's GitHub repository; and local Android integrations (`CalendarContract`, `.ics`/intents, reminders, widget, and Wear OS Data Layer). They must not become general networking or send calendar/account data to new services.
- Assistant access (AppFunctions) is off by default and turned on only by the person in Settings. It exposes downloaded events and tasks on visible calendars, and drafts that open Calino's editor; never journals, contacts, notes, attendees, credentials, raw iCalendar or server data, and never a write without the person's Save. Phone search (a `GLOBAL_SEARCH`-guarded suggestion provider, for Samsung Finder and similar) follows the same rules, stays on the device, and has its own switch, also off by default. Rules for both are in [`docs/assistant-functions.md`](docs/assistant-functions.md).
- AI photo import stays opt-in and foreground-only. Keep its key encrypted in Android Keystore; never log or commit keys.
- Android device-calendar import/write rules are in [`docs/calendar-provider.md`](docs/calendar-provider.md). Keep imported calendars off by default, enable writes only for provider-writable calendars (with a per-calendar opt-out), keep those writes out of the CalDAV queue, and exclude Calino's own projection using the documented account-type predicate.
- Wear OS uses only the local Data Layer. The phone stays authoritative; the watch gets no direct network/DAV access, credentials, contacts, journals, or reminder ownership. See `docs/wear-companion.md`.
- The release application ID is `calino.malinov.ski`. Changing it requires an explicit migration/release task.
- Never commit credentials, local environment files, keystores, generated build output, `.gradle/`, `.kotlin/`, or `local.properties`. Do not edit sibling Calino checkouts or the old `android-native-poc` copy.
- The release signing key and its passwords are backed up in the Bitwarden vault item `Calino Android release signing key`, restored with `bw` (not `bws`). If `keystore/` is missing, follow the restore steps in `HANDOFF.md` before building a release; never generate a replacement key, because it cannot update the installed app.

## Shared state and data ownership

`CalinoContainer` owns repositories, caches, credential stores, queues, reminder scheduling and widget bridges. `PocRepositoryViewModel` is a state facade, not a place to construct parallel stores: notification receivers write without an Activity and must use the same durable queue.

`FixtureRepository` is process-local. `CalDavRepository` is selected for a connected account. Keep `MainActivity.kt` as the route host and `ui/home/HomeScreen.kt` as the only calendar implementation.

## CalDAV and CardDAV invariants

- Keep server resources conditional. Patch existing records from raw cached bytes and their ETags. After 412, refresh bytes and validator, then safely rebase modeled fields while preserving foreign properties. Use iCalendar `SEQUENCE`, not timestamps, for conflict policy; local-wins applies only after a safe rebase.
- Queued UPDATEs retain their original raw `baseData` for three-way rebase. Reject legacy entries without it. Verify a queued CREATE after 412 with GET before treating it as a collision or retry.
- A cross-calendar move writes the destination first, then conditionally removes the source. Keep failed cleanup as its own queued `DELETE_HREF`; never delete the source after a failed destination write. Preserve the source payload and ETag proof for recovery.
- `LocalOverlay` is optimistic process state, not durable storage. The write queue is durable; discarding its dead letter must remove an edit that never synced.
- Cache raw iCalendar/vCard text, not mapped occurrences. This permits recurrence re-expansion and preserves properties Calino does not model. Cache contents are read-only; credentials never belong in the cache.
- Client-side recurrence expansion lives in `ICalMapper`; do not restore server `<c:expand>` requests.
- CardDAV uses the same conditional-write, cache and queue protections. Do not add vCard import/export, duplicate merging, contact picking or group editing without separate review. Contact-derived reminder events remain local.

Credentials live in `KeystoreCredentialStore`; account JSON and logs must not contain passwords. Live tests use environment variables and the throwaway Radicale server described in `scripts/live-caldav/README.md`, never a real calendar.

## UI, animation and gestures

Animation is required for visible state changes. Use `CalinoMotion` and shared components from `ui/components/`; do not add subtly different one-off controls. Keep committed route/date state separate from gesture preview state, mount pager preview content before swipes, and animate enter/exit states. Controls need a 44dp touch lane and useful accessibility semantics.

Before changing a gesture, identify its pointer-stream owner. Check conflicts between `HorizontalPager` and zoom, list scrolling and downward dismissal, preview and committed pager state, and child drag offsets and host exit animations. Test slow drags, fast flings and cancellation.

## Tests and handoff

- Markdown-only/documentation-only edits do not require Gradle builds or tests: `.md` files are not Android source/resource inputs. Do not launch a rebuild for a diff containing only Markdown.
- Prefer behavior-level assertions for committed dates/routes, visible content and semantics over private coordinates. Device tests use fixtures with the clock frozen (by `CalinoTestRunner`) and pager epoch at 2026-05-18; read `CalinoUiTest` and the device-test notes in `HANDOFF.md` before extending them.
- Use the Android SDK in the `android-sdk` Distrobox when available. From the repository root, run the focused checks and handoff build:

  ```bash
  distrobox enter android-sdk -- bash -lc './gradlew test lintDebug assembleDebug'
  ```

- **Clear the app's data on the emulator after any manual session that
  connected an account**, before running the device suite:
  `adb -s <serial> shell pm clear <applicationId>`, then install the build under
  test. A live account left in the app switches every fixture-based test to real
  data ("today" becomes the wall clock), and the whole suite fails on dates that
  have nothing to do with the change being tested. It is also worth force-stopping
  the app: a still-running instance keeps the account in memory even after the
  files are cleared.
- Instrumented tests are separate and require the pinned emulator. The `ANDROID_SERIAL` pin is mandatory so tests cannot run on an attached phone:

  ```bash
  distrobox enter android-sdk -- bash -lc 'ANDROID_SERIAL=emulator-5554 ./gradlew :app:connectedDebugAndroidTest'
  ```

- For user-visible UI changes, inspect the rendered surface and relevant animation frames on the API 36 emulator; do not claim phone validation from emulator results. Use a physical phone only when explicitly requested.
- Review the diff for ownership and gesture conflicts. Update `HANDOFF.md` when an architectural invariant, active risk, or operational instruction changes. Report changed files, checks, device validation and uncertainty.

Keep commits focused and descriptive, preserve user work, keep generated files ignored, and leave the worktree clean unless intentional changes are reported.
