# Birthdays on the phone

In Settings → Calendars & sync, open Calendars and accounts and choose **Calino contacts**,
**Android contacts**, or both. Each starts off. Birthdays is one read-only
calendar. Hide it in the sidebar to hide its events in the views and widgets
and pause its notifications. Turn the sources off to stop reading them. The
existing per-contact birthday and anniversary actions remain independent.

## What Calino reads

- Calino contacts come from enabled, already synced CardDAV and JMAP address
  books in the current repository snapshot. This needs no Android contacts
  or calendar permission and starts no additional server sync. Groups and
  sample contacts are excluded.
- Turning on Android contacts requests `READ_CONTACTS` at that moment. This
  covers local contacts and those synchronized to the Android Contacts Provider
  by apps such as DAVx⁵. Calino never writes to that provider. A refusal leaves
  the switch off. After a detected revocation, turn the switch on again to
  resume. Granting access in Android Settings alone does not enable a source.
- `AndroidBirthdays` restricts the Data query to event rows of type
  `TYPE_BIRTHDAY`. It reads aggregate contact ID, display name and date. With
  both sources on, it also resolves sync IDs in batches for just the raw
  contacts behind those birthdays. Only UUIDs are retained for matching.
  No email, phone, photo, notes or account columns are queried.
- The device rows and derived occurrences live in memory. Only the switches,
  chosen minute and the ordinary local reminder schedule persist. The
  schedule stores generic dates and times, without names, contact IDs or
  birth years. Home-screen widgets and optional notifications can show names.
  Android or the launcher controls when an already rendered surface disappears.

## Dates and duplicates

The calendar uses floating all-day dates in the previous, current and next
two calendar years. February 29 falls on March 1 in other years, matching
Calino's contact age calculation. There is no age in the event title. A
month and day suffice. Dates before a known birth year, malformed values and
month-only birthdays are skipped. The manual month-only reminder retains its
existing first-of-month behavior.

An Android aggregate contributes one event per month and day. Two people
sharing a name and a birthday stay distinct. Identity uses the aggregate ID
on Android and account, book and contact ID in Calino. Merging or splitting
contacts in Android can change that aggregate ID. The generated event ID
contains an opaque source key and occurrence date.

With both sources enabled, a unique shared UUID (including a sync ID of the
form `uuid.vcf`) and compatible dates select the Calino copy. An existing
visible all-day manual birthday with the exact unambiguous Calino contact
marker wins on days it covers. Imported calendar events, anniversaries and
title matches never prove a shared identity. Some adapters use opaque keys
or unrelated filenames, and conflicting dates can stay separate. If the
same book appears twice without matching IDs, enable just one source.

The manual event keeps its own alarms. If it has none, the person still
appears once in the birthday notification. A phone-only reminder on a
read-only manual event also counts as an alarm.

## Ownership and delivery

`CalinoContainer` owns the source and injects its view into
`ImportingRepository`. Calendar, agenda and widget consumers share these
snapshots. An Android source alone replaces the sample calendar just like
a device calendar import. Contact sync republishes the primary snapshot.
A debounced content observer follows Android changes while enabled. Reads
run off the main thread and obsolete completions cannot restore old rows.
Foreground entry, manual refresh and a local periodic WorkManager job also
check access. Android can kill the process on revocation. In that case the
widget can retain its previous rendering until the next process start or
refresh. The job requests a 12-hour interval and Android can defer it.

Birthday notifications start off. With event reminders enabled, the chosen
local time schedules one notification per birthday date through the existing
chained alarm. It opens that day. Clock changes and boot recalculate the
birthday slots from local data. Delivery checks permission, settings, the
stored slot and the current snapshot before resolving names. Android's
notification and exact alarm settings apply. Disabling the last source
also turns birthday notifications off.

When reminders are on, the birthday settings show how to allow notifications
if Android has blocked them. An outstanding reminder can retry for up to
two hours on the same day. Slow provider reads can finish in a local worker.
Calino checks the names on its posted notification against the current
birthdays and withdraws it if a displayed name disappears or access ends.
An old widget link opens the date if the birthday is no longer visible.

Virtual rows have no write route, server resource or provider projection.
They are excluded from calendar export and sharing, the private AppSearch
index, assistant and phone search results, category suggestions and Wear OS.
The phone notification is local-only. There is no AI, network, sync queue
or settings-sync path for device contact data.
