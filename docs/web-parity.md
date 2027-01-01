# Web parity

Calino Android has to be at least 1:1 with the web app (`~/dev/calino`) in
features, feel and polish, and better where the platform allows. This file is the
checklist that claim is measured against, so a gap is a written-down gap rather
than an opinion.

Keep it current: when either app grows a surface, add a row here. When a
difference is deliberate, say so and say why — "deliberate" is a claim that has
to survive review.

## Views

The web has eight views behind a tab strip. Android has the same destinations,
but the calendar itself is one morphing surface with three endpoints (week strip,
split, month grid) instead of separate Week/Month pages, because the zoom gesture
is the way between them.

| Web view | Android | Notes |
|---|---|---|
| Month | Calendar at the month endpoint (zoom 3) | Android's month grid is the paper/ink surface: day dots, category styles, week rail. The web draws chips in a table. |
| Week | Calendar at the week-strip endpoint (zoom 1) + the selected day's agenda | The agenda under the strip is the web's `DayView` role; Android has no separate hour-grid day page. |
| Day | Split endpoint (zoom 2) + the day sheet (`OPEN DAY`) | Web `DayView` is an hour grid; Android's day is the agenda plus a sheet. The hour grid lives in Range. |
| Agenda | `AgendaScreen` root (month list; day pane beside it in landscape) | The focus line selects the day for the add pill. Tasks inherit that due date unless the person clears or changes it. |
| Year | `YearScreen` root (twelve month tiles, day dots) | |
| Task cancellation | Task status picker, long-press actions and Closed filter | Cancel one task, one occurrence or the whole series. Cancelled tasks appear separately from completed work. Tap the slashed circle to reopen. |
| Tasks | `TasksSurface` root | Rows carry the notes excerpt, priority chip, category and due cue, as the web's list does. Android defaults to due-date sections, with optional category sections and a category filter that combines with status. |
| Journal | `JournalScreen` root | Entries carry the web's tags as category chips (editor, cards, reader) on VJOURNAL `CATEGORIES`, so a tag set on either side survives an edit on the other. |
| Birthdays calendar | `CalendarAccountsSurface`, sidebar, calendar and widgets | Native extra. Independent opt-ins for synced Calino contacts and Android contacts, including DAVx⁵, with a local notification time. The [date and deduplication rules](contact-birthdays.md) keep manual reminders independent. |
| Contacts | `ContactsScreen` root | Sort by display, given or family name, or organization. Birthdays accept a full date, month and day, or just a month. Only a known year shows age. The optional local reminder uses the first for month-only birthdays. |
| Task repeat interval | New task and task detail repeat controls | Choose every N days, weeks, months or years, with optional weekdays and end date or count. |
| Journal grouping | Journal header | Switch between the calendar and tag groups. An entry with several tags appears in each group. Undated entries are included. |
| Android navigation preferences | Settings → Display | Back can leave the calendar at its current zoom. Task taps can open the full editor directly, including from split layouts. Both shortcuts are optional. |
| — | **Range** (1 / 3 / 7 days) with the week-task shelf | Android's answer to the web's Week grid: same hour rail (now marker included) plus the shelf for planning "sometime this week". The web has no multi-day range surface; planning "sometime this week" happens here. |

## Feature areas

| Web (`src/features/…`) | Android | Verified by |
|---|---|---|
| `caldav` | `data/caldav/` (discovery, fetch, write, patch, conditional writes), `data/repository/CalDavRepository` | `CalDavLiveTest`, `CalDavRepositoryIncrementalTest`, unit suite |
| `carddav` | the same DAV stack (`data/repository`, `data/caldav`) | `CalDavLiveTest` (CardDAV case), unit suite |
| `jmap` | `data/jmap/` (`.well-known/jmap` detection, calendars, scheduling, push, contacts) | `docs/jmap-handoff.md`, unit suite |
| `nlp` | `data/parser/PocQuickAddParser.kt` | `PocQuickAddParserTest`, `PocQuickAddParserNaturalLanguageTest` |
| `commandPalette` | the search sheet (`ui/surfaces/SearchSheet.kt`) plus named commands and the pill's view menu | `SearchCommandsTest`, `SearchCommandsUiTest`, `SearchQualityTest` |
| `onboarding` | the first-run tour (`state/CalinoTour.kt`, `ui/tour/`) | `CalinoTourTest`, `TourTest`, `TourOfferFromRangeTest` |
| `settings` | `ui/surfaces/SettingsScreen.kt` and its sub-screens | `SettingsRetentionTest`, `NavigationDestinationsTest` |
| Encrypted `calino.config.json` v1 | Calendars & sync → Open calendars and accounts → Import accounts | Choose a file or enter an HTTPS instance prefix or exact config URL. Android unlocks locally and adds all accounts only after review. It ignores browser proxies, sign-in hints and unrelated fields. Custom headers are rejected because the native credential store has no header support. |
| `setup` (accounts) | the account sheet in `ui/surfaces/CalDavScreen.kt`, plus the account authenticator | live suite, manual against Radicale |
| `webcal` | `ui/surfaces/WebcalSubscribe.kt` + `data/sync` | unit suite |
| `aiVision` | `data/ai/` (photo import; key in Android Keystore) | unit suite, manual |
| `webmcp` | **Web-only by nature.** Android answers it with AppFunctions (`platform/assistant/`) and the phone-search provider (`platform/search/`) | `AssistantFunctionsTest`, `PhoneSearchTest`, `PrivateAppSearchIndexTest` |

Web-shell concerns have no Android counterpart by design: cookie consent (no
cookies), the MCP server (above), and the browser error boundary (Android reports
write failures in the pill lane and Settings → Calendars & sync).

## Native extras the web cannot have

- Home-screen widgets (`widget/`): scrolling agenda, size-aware, themed. Both agenda styles can use a translucent background without fading text or cards, plus an optional outline.
- Both agenda widgets have an experimental, off-by-default wallpaper blur option for Samsung One UI Home at 1–99% background opacity. The launcher owns the effect. The provider declarations are static and may affect Samsung’s widget picker or size choices even with blur off. Verify whether One UI Home honors the background ID inside Glance’s hierarchy and whether existing widgets pick up the provider metadata without being re-added. [One UI blur proof of concept](https://github.com/thatjoshguy67/blur-widget-demo/wiki/One-UI-Blur-Integration)
- Wear OS companion (`wear/`): the phone stays authoritative; local Data Layer only.
- Android Calendar Provider: outbound projection (`platform/CalendarProjection*`)
  and device-calendar import/write-back (`docs/calendar-provider.md`).
- AppFunctions and phone search (Samsung Finder and similar), both off by default.
- Tappable phone numbers and email addresses in descriptions, task notes,
  journal entries, contact notes and the attendee/organizer lines: `tel:` opens
  the dialer (never places a call), `mailto:` the mail composer
  (`ui/components/TextEntities.kt`, `LinkedText.kt`). The web app only links what
  Markdown already autolinks.
- Display size (Settings → Display): Calino's own 100 % is a tenth below the
  system density, with 110 % above it and 90 or 80 % below, so more fits on a
  small or high-density phone: the in-app equivalent of lowering the system DPI
  for Calino only.
- Two-line event titles in the expanded month grid (Settings → Display, on by
  default, switchable off): only a card whose title does not fit on one line grows to two
  lines; the rest stay one line. Each day's cards stack from the bottom of that
  day's own card above (`packedByDay`), so one tall title pushes down only its
  own day, not the whole week; a multi-day span still starts level across the
  days it covers. Lanes grow from the top down while everything the density
  setting shows still fits, so a taller card never pushes an event into "+n"
  (`monthRowLanes`). Like the web's adaptive rows, the current week and the
  weeks after it come first: past weeks shrink (never below one card under the
  date), then the weeks furthest ahead where they have room, to give those weeks
  room for second lines (`monthRowHeightScales`), so a past week is the first to
  fall back to one line. A lane's room is judged per day, since days stack on
  their own: wraps on different days do not add up. Rows still too short for a
  taller lane stay one line; Display size 90 % makes more room.
- Reminders and notifications with actions, overdue-task nagging (`notify/`).
- Undo offers and the 30-day local trash.
- The offline queue: a write lands locally and flushes on the next sync
  (verified end to end — see `HANDOFF.md`, "Offline, verified end to end").
- First run asks whether to start with sample events or an empty calendar
  (`state/SampleCalendarChoice.kt`, `ui/tour/SampleCalendarQuestion.kt`), and
  Settings keeps a switch while no account is connected. The web app always
  shows its sample data until an account is added.
- First-run tour, keyboard shortcuts (⌘/Ctrl+K, ⌘/Ctrl+N, Esc), a generated
  baseline profile, and the whole paper/ink visual language.

## Deliberate divergences

These are decisions, not omissions:

- **Client certificates (mutual TLS) belong to an account.** The certificate
  travels with that account's login in `DavCredentials`, so it reaches only
  where the password does. Webcal subscriptions, the AI provider and the update
  check never present it; a subscription behind mutual TLS therefore does not
  work. The web app has no merged support yet: its draft PR #304 proposes one
  app-wide certificate (checked 2026-11-30).
- **Calendar visibility has no modifier key.** The web shows only one calendar
  with Alt/Option-click on it. A phone has no modifier, and a long-press would
  compete with the double-tap rename, so the sidebar's calendar menu carries
  "Show only this" (with an Undo, since it hides everything else at once), and
  the "n of m visible" count opens Show all / Hide all. Both go through one
  batch write (`CalDavAccountStore.updateCalendarsVisibility`) so a long list is
  one stored change and one sync, not one per calendar.
- **An event's card names its calendar only when there is more than one.** The
  row sits above Location with the calendar's colour and its name as text, since
  the card's tint is the event's own colour and colour alone does not tell
  similar calendars apart. With a single calendar it would say the same thing on
  every event. The calendar picker in the editor shows each calendar's colour
  too, on the closed row and every option.
- **The paper/ink design language** (Krellis heritage) replaces the web's plain
  app shell. Same information, different voice.
- **One morphing calendar** instead of Month/Week pages: the zoom gesture is the
  navigation. Range is the multi-day surface.
- **Actions live on the pill**, not in toolbars: save, delete, dismiss and undo
  are the same object changing shape, with gestures for the frequent ones.
- **The tour teaches gestures the web does not have** (hold to create, slide the
  time, swipe or hold the pill), so it has no web equivalent to copy.

### Android account import

Use a file up to 256 KiB with 1–16 accounts. Each URL, username and password
needs its own encrypted envelope. Both web setup Base64 and CLI Base64URL work.
The source and account servers require HTTPS without embedded credentials,
query strings or fragments. The source request follows no redirects and has
no sign-in step; authenticated/per-user configuration endpoints are unsupported.
LAN deployments need a normally trusted TLS certificate, and HTTP DAV account
URLs are not imported. The master password never leaves the device.

Review the servers before choosing **Add and sync accounts**. This starts the
usual account discovery and sync. An existing or repeated server and username
rejects the whole batch. The draft stays only in memory and is discarded if the Activity is recreated
or the process dies. A confirmed save finishes
in the application scope. Keystore ciphertext and account metadata commit in
one preference file, under separate keys. Older credentials remain readable.
