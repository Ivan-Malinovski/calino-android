# Calino for Android

**A calm, native Android calendar for your own CalDAV, CardDAV or JMAP server.**

**[Add Calino to Obtainium][obtainium]** · [Download the phone APK](https://github.com/Ivan-Malinovski/calino-android/releases/latest/download/app-release.apk) · [Installation guide](#install)

Calino connects straight to the calendar and contacts server you already use, with no Calino account, hosted backend or telemetry in between. Events, tasks, journals and contacts live on your server; Calino keeps a local cache so it stays fast and works offline, and queues your edits until the connection is back.

It is written in Kotlin and Jetpack Compose and is the Android sister project to the [Calino web app](https://github.com/ivan-malinovski/calino). It is under active development. A built-in sample calendar lets you explore everything before connecting a server.

<table>
  <tr>
    <td><img src="docs/screenshots/phone-month-2026-11.png" alt="Month view pulled open above the day's agenda" width="200"></td>
    <td><img src="docs/screenshots/phone-menu-2026-11.png" alt="The view menu opened from the bottom pill" width="200"></td>
    <td><img src="docs/screenshots/phone-dock-2026-11.png" alt="Three-day range view with the docked view bar at the bottom" width="200"></td>
    <td><img src="docs/screenshots/phone-event-2026-11.png" alt="An event sheet open over the range view" width="200"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/phone-tasks-2026-11.png" alt="Tasks grouped into overdue, today and this week" width="200"></td>
    <td><img src="docs/screenshots/phone-journal-2026-11.png" alt="Journal entries" width="200"></td>
    <td><img src="docs/screenshots/phone-drawer-2026-11.png" alt="Navigation drawer with views and calendars" width="200"></td>
    <td><img src="docs/screenshots/phone-year-2026-11.png" alt="Year view shading each day by how busy it is" width="200"></td>
  </tr>
</table>

<table>
  <tr>
    <td><img src="docs/screenshots/tablet-month-2026-11.png" alt="Tablet layout: the month grid beside the selected day's events and tasks" width="440"></td>
    <td><img src="docs/screenshots/fold-tasks-2026-11.png" alt="Unfolded foldable layout: the task list beside the selected task" width="364"></td>
  </tr>
</table>

<sub>Screenshots use the built-in May 2026 sample data on the API 36 emulator; no real account data. The tablet and foldable shots are the emulator set to those display sizes.</sub>

## Highlights

- **One calendar that zooms.** Pull the week strip down into a month, pull again for detail, or switch between agenda, 1/3/7-day range, month and year views. Paging and zoom follow your finger.
- **Two bottom bars.** Tap the view icon on the bottom pill, or swipe up from the pill, for a menu of views and search. Press and hold the icon to swap the compact pill for a docked bar with an icon for each view and an add button; hold again to switch back.
- **Events, tasks and journals.** Recurrence (with this / this-and-following / all edits), reminders, attendees, categories, travel time, priorities and completion, all stored as standard iCalendar.
- **Contacts** through CardDAV or JMAP, including birthday and anniversary reminders.
- **[Birthdays](docs/contact-birthdays.md)** from synced Calino contacts or Android contacts, including DAVx⁵. Choose either source and an optional notification time in Calendars.
- **Reminders that arrive**: exact alarms with event and task actions, and a clear explanation in-app when Android is holding them back.
- **Home-screen widgets** for agenda, calendar card and tasks, backed by the same cache as the app.
- **Fits into Android**: calendar intents, `.ics` import and sharing, map links, launcher shortcuts, optional device-calendar import, and opt-in phone search and assistant access (both off by default, and they never write without you).
- **Phones, tablets, landscape and foldables.** On a wide landscape screen, such as a tablet or an unfolded foldable, panes sit side by side: Month and Agenda beside the selected day, and the task list beside the selected task.
- **Optional AI Photo Import**: turn a photo of a poster or ticket into an event using the provider and key you choose. Nothing is sent unless you use it.
- **Experimental Wear OS companion** with agenda, tasks, a Tile and a complication, synced locally from the phone.

## Privacy and how it works

- Talks only to the one server you enter for an account, over CalDAV/CardDAV or, when that server offers it, JMAP on the same address. No telemetry, no Calino cloud.
- Both birthday sources start off. Only enabling Android contacts asks for contacts access. Birthday data from the phone stays on the device and can appear in the calendar, widgets and optional notifications.
- Passwords are kept in Android Keystore and never enter the cache or logs.
- Edits use ETags and conditional requests. If the server copy changed, Calino rebases just the fields you edited and keeps every property it does not understand, so other clients' data is not flattened.
- Offline edits wait in a durable queue and sync when the connection returns.
- Once a day, when opened, Calino may ask its GitHub Releases page whether a newer stable version exists. No calendar or account data is sent.

## JMAP servers

If the server you enter answers `/.well-known/jmap` with calendars (for example Stalwart 0.16), Calino connects over JMAP instead of CalDAV and shows which one in the account's settings, where you can switch that account back to CalDAV. JMAP Calendars is still a draft and only Stalwart has been tried. What differs from CalDAV:

- **Tasks and journals stay out of JMAP calendars.** Stalwart offers none over JMAP, so tasks go to a CalDAV or device calendar, and a JMAP calendar only takes events.
- **Vendor properties are not kept.** JSCalendar cannot hold unknown `X-` properties, so an event or contact that Calino saves over JMAP loses any the server had stored for it.
- **Attachments are links only.** Picking a file to embed is turned off for JMAP calendars until blob upload is implemented; events that already carry embedded files still show them. Contact photos stored only as server blobs are not downloaded or shown, and are left untouched on the server.
- **Free/busy lookups are not offered**, since Calino has nowhere to show them. Invitations and replies are sent by the server; delivery to addresses outside it has not been verified.
- Updates arrive by pull, with a push hint while the app is open, and calendar sync keeps its cache and offline queue exactly as for CalDAV.

## Install

We recommend **[Obtainium](https://obtainium.imranr.dev/)** to keep Calino up to date directly from GitHub.

1. Install Obtainium on your phone and open it once.
2. Tap **[Add Calino to Obtainium][obtainium]**, then **Continue** to import the settings for the stable phone APK.
3. Open Calino in Obtainium and tap **Install**. If Android asks, allow Obtainium to install apps.

If the link doesn’t open, add `https://github.com/Ivan-Malinovski/calino-android` in Obtainium and set the APK filter to `^app-release[.]apk$`.

You can also [download the latest phone APK](https://github.com/Ivan-Malinovski/calino-android/releases/latest/download/app-release.apk) and install it manually.

[obtainium]: https://apps.obtainium.imranr.dev/redirect?r=obtainium%3A%2F%2Fapp%2F%7B%22id%22%3A%22calino.malinov.ski%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FIvan-Malinovski%2Fcalino-android%22%2C%22author%22%3A%22Ivan%20Malinovski%22%2C%22name%22%3A%22Calino%22%2C%22additionalSettings%22%3A%22%7B%5C%22apkFilterRegEx%5C%22%3A%5C%22%5Eapp-release%5B.%5Dapk%24%5C%22%2C%5C%22includePrereleases%5C%22%3Afalse%7D%22%2C%22apkUrls%22%3A%22%5B%5B%5C%22app-release.apk%5C%22%2C%5C%22https%3A%2F%2Fgithub.com%2FIvan-Malinovski%2Fcalino-android%2Freleases%2Flatest%2Fdownload%2Fapp-release.apk%5C%22%5D%5D%22%7D

## Wear OS companion

Calino has an experimental watch app that shows your agenda and tasks on a Wear OS watch. It gets its data only from the phone app, over the connection between your phone and watch. The watch never connects to your server and never stores your password. The phone stays in charge: reminders still come from the phone. From the watch you can mark a task done or push it to tomorrow, and you can add Calino as a Tile or as a complication on your watch face that counts down to your next event.

The watch app is not on Google Play. Download [`calino-wear-release.apk`](https://github.com/Ivan-Malinovski/calino-android/releases/latest/download/calino-wear-release.apk) and sideload it with ADB.

```bash
adb -s <watch-serial> install -r calino-wear-release.apk
```

## If a reminder never arrives

Calino schedules reminders with an exact alarm, but several manufacturers -- Samsung, Xiaomi, Huawei, OnePlus and others -- shut background apps down aggressively to save battery, and an app that has been shut down does not get its alarm. If reminders stop arriving, exempt Calino from battery optimisation; <https://dontkillmyapp.com> has the exact steps per manufacturer.

Two other things can hold a reminder back, and both are reported on the Notifications screen inside the app:

- Android's notification permission has not been granted, so nothing is shown.
- Exact alarms are not permitted, so delivery falls back to an inexact alarm and can be up to about fifteen minutes late, and later during Doze.

## Building from source

Requires JDK 17+ and the Android SDK. From the repository root:

```bash
./gradlew assembleDebug   # phone app, app/build/outputs/apk/debug/app-debug.apk
./gradlew :wear:assembleDebug   # Wear OS companion
./gradlew test            # unit tests
```

The debug build installs as **Calino Debug** (`calino.malinov.ski.nativeDebug`), so you can install it next to the release app (`calino.malinov.ski`). An unsigned release APK comes from `./gradlew assembleRelease`.
