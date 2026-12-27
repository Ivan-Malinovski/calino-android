# Changelog

Notable changes per release. Releases before 0.2.1 are recorded in the git
history and their tags.

## 0.18.0 — 2026-12-27

Calino 0.18.0 lets you repeat a task every six months, group journal entries by tag and save a birthday even if you only know the month.

### Added

- **Custom task repeats** (#37). Choose how many days, weeks, months or years to wait between occurrences.
- **Journal by tag** (#37). Switch from dates to tags to see related entries together, including undated ones. An entry with several tags appears under each one.
- **Partial birthdays** (#48). Enter a month and day or just a month. Calino only shows an age when it knows the year. If you enable birthday reminders, month-only birthdays appear on the first of the month.
- **Two optional shortcuts** under **Settings → Display**. Turn on **Exit calendar on Back** to leave the calendar at its current zoom (#45), or **Edit tasks on tap** to open the editor with the title ready to edit (#46).

### Fixed

- **Calendar and contact sync** (#47). If sync stops after checking for changes, the next sync picks up the missed edits. The first sync after updating also checks for changes that earlier versions may have missed.
- **Task dates in Agenda** (#49). A task added with the bottom button now uses the highlighted day as its due date. You can still change or clear it.

## 0.17.0 — 2026-12-20

Calino 0.17.0 lets you cancel and reopen tasks, change how agenda widgets look, and keep an unfinished edit when you rotate your phone.

### Added

- **Cancel a task without marking it complete.** For a repeating task, cancel one occurrence or the whole series. Find it again under Cancelled to reopen it. Cancelled tasks stop generating reminders and no longer appear as open tasks on your watch.
- **Adjust the background opacity of both agenda widget styles** and add an optional outline. On supported Samsung One UI Home launchers, you can also blur the wallpaper behind a partially transparent widget.

### Fixed

- **Editing:** Rotating the screen keeps your draft. Remove a task’s due time without losing its date. Task actions and AM/PM controls fit better on narrow screens.
- **Search and Agenda:** Relative dates use today as their starting point, typed event times are preserved, and Agenda holds the requested date until you scroll.
- **Calendar:** A single pull from the split view can reach Year again. Range uses the first visible date for its second time zone, including daylight-saving changes.
- **Demo calendar:** Calino explains that demo edits disappear on restart and asks before resetting a modified demo calendar.

## 0.16.0 — 2026-12-06

Calino 0.16.0 lets you group and filter tasks by category, sort contacts, and see undated journal entries. It names an event's calendar in its quick view and shows calendar colours in the picker, adds show all, hide all and show only one calendar to the sidebar, and makes moving an event between calendars and hiding the sample calendars behave.

### Added

- **Group and filter tasks by category (#37).** The funnel button at the top right of Tasks switches the sections from due date (still the default) to categories, and filters to one category or to tasks with none. The category filter works on its own, alongside All / Active / Completed. Subtasks stay nested under their parent in the same section; when the parent sits in another section, the subtask shows a link to it. All still shows a single Completed preview.
- **Sort contacts (#37).** Contacts can be sorted by display name, first name, last name or organization. The choice is remembered, and search and filters carry over when it changes.
- **Undated journal entries (#37).** CalDAV journal entries that have no date now show up, under an Undated tab beside the months. Editing one keeps it undated unless you choose to add a date.
- **An event's calendar in its quick view (#32).** With more than one calendar, the card shows which one the event is in, above Location, with the calendar's colour and its name as text. The card's tint follows the event's own colour, which can differ from its calendar's, so the name settles it. With a single calendar the row is left out.
- **Show all, hide all, and show only one calendar (#32).** The "n of m visible" count in the sidebar now has a chevron and opens Show all / Hide all, and each calendar's menu has "Show only this", with an Undo for a few seconds. Changing many calendars at once is one stored change and one sync, not one per calendar.

### Changed

- **Moving an event only offers calendars it can go to (#34).** The calendar picker leaves out read-only calendars and ones that do not take events. Moving a repeating event to another calendar moves the whole series, so the editor says so and asks for Entire series instead of a partial move. An event that has not synced yet cannot be moved until it has, and Calino now says so instead of failing later with an unclear error.
- **Hiding a sample calendar sticks (#35).** Turning Personal, Work or Travel off now survives a restart, and Calendars & sync has a switch for each beside "Sample events". With an account connected, turning every calendar off no longer brings the sample calendars back: the editor says "No calendar available" and points to where to turn one on.
- **The calendar picker shows each calendar's colour (#32).** On the closed row and on every option in the editor's calendar menu, with a check on the current one, so the colours match the sidebar's.
- **Location in the quick view reads like the rows around it.** Its label is small caps like Description and Calendar, the gap between label and value is the same on all three, and an empty location offers "+ Add location".

## 0.15.0 — 2026-12-02

Calino 0.15.0 makes the month grid fit more and read better (display size, two-line titles that favour the current week), shows your phone's own calendars properly, and adds client certificates, tappable phone numbers and addresses, and a first-run choice about sample events.

### Added

- **Client certificates for servers behind mutual TLS.** Install the certificate in Android's settings, then choose it while adding an account or on the account's card under Calendars & sync. It is chosen per account and sent only to that account's server, for calendars, contacts and push. If it cannot be read, syncing stops with an error and queued changes wait until you choose one again. Calendars subscribed by URL cannot use a certificate.
- **Two-line event titles in the month grid.** A title that does not fit on one line takes a second, and only that card grows: a tall title pushes down just its own day, and multi-day events stay level across the days they cover. The current week and the weeks after it get the room first, so past weeks are the first to fall back to one line. On by default; Settings > Display switches it off.
- **Display size.** Settings > Display scales Calino alone: 100 % is now a tenth below the system density, with 110 % above and 90 or 80 % below, so more fits on a small or high-density screen. The old 90 % setting is the new 100 %.
- **Tappable phone numbers and email addresses.** In descriptions, task notes, journal entries, contact notes and an event's organizer and attendee lines, a phone number opens the dialer (it never places the call) and an address opens your mail app. Dates, times, amounts and bare digit runs are left alone.
- **A choice on first run: sample events or an empty calendar.** A fresh install asks once, before the tour offer. Installs that already ran keep their samples. Settings > Calendars & sync has a "Sample events" switch while no account is connected.

### Changed

- **The sample calendar follows today's date.** It keeps its layout but sits around the current week instead of being stuck in May 2026.
- **Phone calendars count as real data.** When the only calendars you have are ones imported from the phone, Calino now opens on today, no longer shows the sample events beside them, and the widget and phone search read them too.
- **The event editor is only as tall as its form.** A short event no longer opens a sheet that is mostly empty; a long form or "More options" still scrolls as before.
- **A softer first-run tour card**, with roomier padding, a rounder shape, a larger step badge and a faint tint on Next once the gesture has landed. The tour offer no longer draws a second calendar icon.

### Fixed

- **Home-screen widgets keep their size on Samsung phones.** The widget's correction for the launcher shrinking it could be skipped, leaving the agenda drawn too small. It now follows the launcher's current setting.
- **Settings category bar stays with the pages.** Swiping between Settings pages kept the bar behind and made it jump when the page settled. It now follows the pages as you swipe.
- **Phone calendars can be turned on.** Settings > Calendars asked for calendar access only after calendars were already visible, so a fresh install never offered them. The card now appears right away and asks for access itself, and the list refreshes after you grant it (#24).
- **Contacts with typed phone numbers load in release builds.** Numbers typed `HOME,VOICE`, as Nextcloud writes for landlines, are read correctly (#29).
- **Saving with an unreachable server no longer makes you wait.** When the phone is online but the server is slow or not answering (load, DNS trouble), a change is now kept on the device after about three seconds and syncs once the server is back, instead of waiting out the full timeout. Moving an event to another calendar while offline no longer waits on the server either (#28).

## 0.14.0 — 2026-11-22

Calino 0.14.0 lets you style events by category and sync those styles between devices, pick any colour, and take a one-minute tour of the gestures. It also adds search commands, keyboard shortcuts, journal tags and a much wider quick add, and fixes how shared calendars, `tel:` contacts, attendees and offline saves behave.

### Added

- **Style events by category.** Ordered rules match whole category names and compose, last rule winning each property: tint, hatching, a dashed edge, a pen loop around the title, underline, strike-through and a handwriting font. Important gets a red pen loop and Not confirmed, Unconfirmed, Tentative and Maybe get blue hatching by default. Edit the rules in Settings > Category styles; the sample calendar shows them.
- **Category styles can sync between devices.** They are Calino-only data, so they travel the way the web app syncs its own settings: one event in a hidden `Calino Settings` calendar on your server. Off by default; Settings > Category styles turns it on. A push merges into what the server holds, so settings this app does not know about are never dropped.
- **Any colour, not five.** The colour row in the event and task editors and in category styles ends in a custom swatch that opens a picker: drag for a colour, or type the hex value when it has to match something exact. The stored value is the same opaque `#rrggbb` a preset produces, so a custom colour is just as portable and travels with synced settings. A colour that would vanish against the page says so, and the choice is still yours.
- **A first-run tour.** Calino offers a one-minute walk through its gestures once: swiping the calendar to zoom, holding empty space to create, sliding a time by quarter hours, and swiping or holding the pill. A step counts only when the gesture actually happens, and Settings > Advanced > About can replay it. Swiping the offer away stops it for good; it never writes data.
- **A calendar shared with you can be added by its own URL.** The URL you enter is now checked first, and a calendar there (or a folder of them, such as `…/shared-folder/`) is what the account gets, instead of only your own calendars (#30).
- **Search does things, not only finds them.** The sheet carries named commands beside its results: New event, New task and Sync now are one tap away before you type, and typing "go to tasks", "settings" or "new task" answers with that command.
- **Keyboard shortcuts.** On a Fold with its keyboard cover, or any hardware keyboard: Cmd/Ctrl+K opens search, Cmd/Ctrl+N starts a new event, and Esc closes what is open without leaving the app.
- **Quick add understands more.** It now reads spoken tasks ("remind me to …", "reminder: …"), casual times ("tonight", "noon", "in the morning"), time ranges ("from 2pm to 3pm", "10-11", including one that crosses midnight), durations like "1,5 hours", more date forms ("20 May", "the 20th of May", "end of month", "in 3 days", "last friday") and recurrence ("daily", "weekly", "every other week"). A bare number is no longer read as a clock time, so "meeting with 3 people" keeps its title.
- **Journal tags.** The editor tags an entry with the same category chips events and tasks use, several at once; overview cards and the reader show them. They live on the entry's `CATEGORIES`, so a tag set on the web shows up here and survives an edit in either app, including on a brand-new entry.
- **Task rows carry notes and priority.** Each row shows the first line of the task's notes and a tinted High, Medium or Low chip, the way the web list does.
- **Range shows where "now" is.** The multi-day grid draws the same current-time line as the day timeline, on today's column, moving by the minute.
- **Widget header opens today.** Tapping the pills at the top of the agenda widget opens today's agenda, or the Tasks list on the tasks widget.

### Changed

- **New tasks start without a due date.** A task gets a due date only when you pick a day or time, or write one in the title ("friday", "at 5pm"), so a plain to-do list no longer needs an extra step to clear it (#31).
- **Attendees on servers without scheduling.** An event with attendees now saves even when the server does not advertise automatic invitations. The editor says "attendees may not be notified" in that case, since Calino never sends invitations itself. Servers that do schedule keep ORGANIZER and still ask for your own address first.
- **Calendar colours are written in both spellings.** Creating or recolouring a calendar sends both the standard `COLOR` and Apple's `calendar-color`, and reading accepts either.
- **The pill settles.** The "Saved" beat and an undo offer's ten-second window run on the pill's own clock, and the countdown ring drains from the offer's real deadline.

### Fixed

- **Contacts with `tel:` numbers.** Nextcloud's `TEL;VALUE=uri:tel:+45…` numbers arrived empty and were dropped on the next save; they are now read and written back as plain numbers (#29).
- **Offline saves are instant.** With no network the write is queued without waiting for a connection that cannot succeed, so the entry appears at once (#28).
- **Keyboard gap in the editor.** The form ends exactly at the keyboard instead of leaving a blank band above the pill.
- **Wide month grid.** A notice floating over the pane no longer hides the last week row.

## 0.13.0 — 2026-11-07

Calino 0.13.0 makes deleting safe: events, tasks, journals and contacts can be undone, and a 30-day Recently deleted screen keeps them for later. It also adds scrolling home screen widgets, reminders for overdue tasks and a calmer action pill.

### Added

- **Undo for deletes.** Deleting an event, task, journal or contact offers Undo on the add pill. Up to five offers stack, each on its own 10-second clock with a countdown ring, and Undo steps back through them. Undoing puts the item back through the same write path as any other change, including repeating items deleted as "this one", "this and future" or "the entire series".
- **Recently deleted.** Settings > Data & access lists what you deleted in the last 30 days, grouped Today, This week and Earlier, each card showing its type, how many days it has left (rose in the last three) and Restore or Delete forever. "Empty recently deleted" asks for confirmation in place. The trash is kept on the phone only, is wiped with the account, and holds at most 200 items. Sample mode keeps its own in-memory trash, so the screen can be tried without a calendar.
- **Overdue task reminders.** A task whose reminder went unanswered is raised again until it is done or rescheduled: daily at 09:00 or hourly from 08:00 to 21:00. The notification has Snooze, Mark done and Tomorrow, up to three post individually and the rest fold into one summary that opens Tasks. Choose Off, Daily or Hourly in Settings > Reminders > Tasks (default Daily).
- **Scrolling widgets.** A home screen widget now reaches as far ahead as you choose (Today, 3, 7, 14 or 30 days, default 7) and its rows scroll, no matter how big the widget is. Events already over today can be shown dimmed (default) or hidden.
- **Create from the day list.** Holding empty space in the selected-day list under the week strip opens a new event on that day.
- **Google Play build flag.** Building with `-PplayStore=true` turns off the in-app check against GitHub releases, for a Play bundle; `docs/play-store.md` has the steps. This GitHub release is unchanged.

### Changed

- **Unsaved changes.** Closing an edited event, task, journal or contact asks Save or Discard through the action pill, keeps your draft until you decide, and waits for an accepted write before closing. Save controls are a subdued green.
- **The pill morphs.** Long-press, Year, Agenda, day-sheet, day-modal and Range creates now grow out of the add pill instead of switching instantly.
- **Keyboard.** The editor form and its pill rise above the keyboard, so the field you are typing in stays in view. Other sheets and floating cards rest on the keyboard too.
- **Widgets.** Pills are slightly translucent, the footer pill sits at the bottom right in line with the header pill, and the unsaved-changes pill has more room around its title and buttons.

### Fixed

- **Accidental task moves.** A slow or slightly drifting tap on a task could reschedule it (#22). The drag now arms together with the hold-to-open menu and needs twice the touch slop once armed.
- **Range drops.** A moved event no longer jumps back to its old slot and then moves again; it settles directly at the target.
- **Widget size.** Samsung's launcher shrank widgets, so they looked right in the picker and tiny on the home screen. Calino now undoes that scaling, and a long address can no longer squeeze an event's title in the widget's ledger rows.
- **Narrow screens.** On a cover display about 344 dp wide, the bottom pill no longer touches both screen edges, the view dock keeps its add button on screen and Undo keeps its label.
- **Pill steadiness.** Dragging an edited card past the dismiss threshold no longer collapses the pill and grows it back into the question on release.
- **Task nesting.** Overlapping nesting rails keep a consistent shade.

## 0.12.0 — 2026-10-25

Calino 0.12.0 adds JMAP accounts, repeat editing for tasks, countdowns to an event's start and an About card in Settings, and fixes several cases where an edit or the day sheet showed stale or misordered data.

### Added

- **JMAP accounts.** A server that offers JMAP Calendars (tested with Stalwart 0.16) now connects over JMAP: events, recurrence and overrides, reminders, attendees, invitations and replies, moves, deletes, incremental sync and a push hint while the app is open, all through the same cache and offline queue as CalDAV. The account settings show which protocol is in use and can switch back to CalDAV.
- **JMAP contacts.** Address books on a JMAP account are read and edited as JSContact and shown as the same contacts as CardDAV ones.
- **Repeating tasks.** A task's detail now has a Repeat row: edit the rule, make a one-off task repeat, and choose how it ends (never, on a date, or after a number of times). Deleting a repeating task, or a repeating event, asks the same question in the same popup: this one, this and future, or the entire series.
- **Countdown to an event.** Agenda rows and the opened event card show how long until it starts: days and hours up to three days out, whole days beyond, and minutes inside the last two hours. Two switches in Settings turn it off for lists and for cards.
- **End date for all-day events.** The editor can give an all-day event an end date, and saving a multi-day all-day event no longer collapses it to one day (#19).
- **Manual task order.** Tasks synced from Apple Reminders, Nextcloud Tasks or tasks.org keep the order they have there. It breaks ties inside a day, a bucket, a week range and a set of subtasks, and is written back when you edit or complete a task. The sidebar's upcoming tasks follow the same order.
- **About card.** Settings > Advanced shows the installed version and links to the releases page on GitHub.

### Fixed

- **Day sheet order.** The sheet that opens from a day listed events in server order, so 15:00 could sit above 10:00. It now lists all-day events first, then timed ones by start time.
- **Edits stuck behind old data.** After you saved a change to a series, its occurrences could stay hidden, or another client's change (such as an attendee's reply) could stay masked, until the app was restarted. Calino now takes the newer server copy on the next read, for events and contacts (#14).
- **Late tasks.** A task is now late once its time today has passed, not only once its date has, and is coloured to match the Overdue group.
- **Repeating tasks.** A one-off task that becomes a series no longer shows a duplicate first occurrence, and an all-day series now ends on the day you picked in any time zone.
- **Range view.** The done button for a timed task sits centred on its badge instead of hanging below it.
- **Vertical calendar drag.** A long pull from the month used to run on through the week or day view into Agenda or Year. It now moves one view per gesture.
- **Photo import from the camera.** Calino no longer declares the camera permission it never asked for, which could make "Take photo" fail on some devices. The system camera takes the picture, so no permission is needed.
- **"This and following events" on a CalDAV server.** The edit now saves the two halves of the split series as two separate resources, the new series first, instead of putting both UIDs in one resource, which strict servers such as Radicale rejected with 400. Editing a single occurrence or a whole series from a generated occurrence also no longer moves the series' start to the edited occurrence.

### Changed

- JMAP calendars take events only, and the editor hides "Add file" for them, because embedded attachments need blob upload that is not built yet. Vendor `X-` properties are not carried over JMAP.

## 0.11.0 — 2026-10-05

Calino 0.11.0 translates the app into Danish and German, shows multi-day events in the Range header, and makes the Year, Agenda and Month transitions follow your finger.

### Added

- **Danish and German.** The phone and watch apps are translated, including calendar labels, typed dates, editors, reminders, widgets and screen-reader text. Pick a language per app in Android settings. Your calendar data is never translated.
- **Multi-day events in the Range header.** Timed events that span several days now sit in the header across the days they cover, keeping their original times. This is on by default and can be turned off in display settings.
- **Calendar for new tasks.** The new-task editor has a calendar row so a task goes to the calendar you choose instead of always the default one (#13). Saved tasks and subtasks show their calendar read-only.
- **Edge-swipe setting.** A new setting turns the edge swipe to Year and Agenda on or off.

### Changed

- **Year and Agenda follow your finger.** Month contracts into its Year tile as you swipe, and Agenda is revealed through a soft moving edge. Agenda opens on the day you had selected.
- **One day sidebar for Month and Year.** In wide landscape layouts both views share the same sidebar, so switching between them keeps its date, scroll position and collapsed state.
- **Simpler Range header.** A day-count dropdown replaces the old controls, and incomplete tasks are listed first when the header overflows.
- **Smoother navigation pill.** Save feedback is shared between pill controls, actions and labels animate, and previews hand over to the editor without a flash. Surfaces and controls got a visual polish.
- **New-task date row.** The date, due time and a chevron share one line. The chevron reveals Clear due, Add start and This week. A repeat row with no repeat now reads "Don't repeat" instead of being blank.

### Fixed

- **Week-task popup dimming.** The dim now covers the heading and status bar, and fades in and out in step with the popup.
- **Quick week and day swipes.** Vertical swipes that start with a slight upward jitter no longer get taken over by calendar zoom.
- **Multi-day event layout.** Clipping, overlap layout and moves across days are corrected when header placement is turned off.

## 0.10.0 — 2026-10-02

Calino 0.10.0 adds "Sometime this week" tasks: plan a task for the week without picking a day, see it from every Range view, and drag it onto a day when you know when.

### Added

- **Sometime this week tasks.** A task with a start and due date spanning at least three days is a week task. It sits out of the day columns and is gathered in a corner badge in 1-, 3- and 7-day Range, where tapping it opens a popover listing the week's tasks; wide landscape windows dock a strip instead. Add one with the popover's quick composer, or choose More details for the full editor. The task editor offers Start and Due fields with a This week preset.
- **Drag a task onto a day.** Hold a task and drag it to a day header to give it a due date, or into the hour grid to give it a due time. Drop it back on the shelf to return it to the week. Schedule and Move to this week are also in the long-press menu and for screen readers.
- **Reopen a completed task** by tapping its checkbox on the Tasks page.

### Changed

- **Tasks list.** Open week tasks that overlap the current week appear under This week instead of a separate Sometime this week section.
- **Range reserves room for the date bar.** The first hours of the day are no longer hidden underneath it, and the hour column's header line follows the date bar when its height changes.
- **Servers on your own network.** A single-word host such as `nas` is accepted once you give a scheme or a port, and plain HTTP to a server you entered is allowed so self-hosted servers on a private network work without TLS. A bare single word is still rejected as a typo.

## 0.9.0 — 2026-09-30

Calino 0.9.0 adds a Year view, invitations with Accept/Maybe/Decline, proactive sync-problem alerts and a redesigned search sheet.

### Added

- **Year view.** Twelve mini-month tiles shaded by how busy each month is, with week numbers beside the grid. Tap a tile and the month grows out of it; go back and you return to Year. It adapts to phones, tablets and wide screens, where a day agenda sits beside the grid. Year appears after Month in the sidebar and the pill menu.
- **Invitations and RSVP.** On CalDAV servers that support scheduling, events you organize now send invitations, and events you are invited to show the organizer and each guest's response. Accept, Maybe or Decline from the event, for a whole series or a single occurrence. Pending invitations appear in Agenda.
- **Sync problems surface on their own.** The calendar heading dot turns rose when a saved change needs you and amber while changes wait to sync. A one-time alert ("'X' couldn't sync · Review") opens the queued changes, and background sync posts a silent "Sync problems" notification that clears once resolved.
- **Redesigned queued changes.** The card moved to the top of Calendars with a severity header, per-change rows showing calendar, status and details, and Try again, Revert and Retry all actions.
- **Choose which views the pill offers.** A new Pill views setting hides individual views from the pill's menu, dock and swipe. They stay in the sidebar, and Month always stays.
- **New task shortcut.** The launcher gains a New task shortcut, and the shortcuts have new terracotta and cream icons that match the app icon.

### Changed

- **Search sheet redesign.** One pill field carries the filter toggle. The empty state offers Today, Tomorrow, Next week and a date picker, followed by your five most recent searches (kept on the device and clearable from the sheet). Dragging down over a scrolled result list scrolls it back to the top instead of dismissing the sheet.
- **Range date line follows your swipe.** The date under the month title tracks the page you are swiping toward and animates only the parts that change.
- **Step the 3- and 7-day Range one day at a time.** Swiping the weekday bar drags the days with your finger and settles on the nearest day. The hour column stays put while the days move. Screen readers get Previous and Next day actions.
- **Task details match event details.** Tasks get the same masthead, ordering and styling as events, with tappable subtasks, a progress slider with haptic ticks, and tap-to-edit notes. In the side panel, the task card swipes down to dismiss like the event card.
- Side panels pulled down now leave downward instead of off their edge, and attachment rows are laid out as label over name with the type and size at the end.
- The journal's month grid uses the same month calendar as the date picker.
- Pill view toggles in Settings fold into a single row of chips.
- The meeting Join pill is slimmer and the add-description prompt is softer.

### Fixed

- **Rejected changes no longer block the queue.** A change the server refuses as invalid (such as Baikal's 415 response) was retried up to ten times and held up everything behind it. It is now dropped with a clear message, and an unrelated failing change no longer stops the rest from syncing.
- Content the server rejects is automatically resent with normalized line endings, or rebuilt from the server's current copy, before giving up.
- Swiping an item down to dismiss no longer clips its shadow.
- The filter button in the search field no longer flashes a ripple over the pill.

## 0.8.0 — 2026-09-27

Calino 0.8.0 grows event details out of the event you tap, lets you resize events in Range by dragging their end, and redesigns the long-press action menu.

### Added

- **Details grow from the event.** In 3- and 7-day Range and in month view, event details grow out of the tapped event and shrink back into it when closed. Lists and the single-day view keep the slide-up sheet. A new Advanced section in Settings can turn this off.
- **Resize events in Range.** Drag an event's bottom edge to change its length on the quarter-hour grid, with a live end-time label and haptic ticks.
- **Swipe to dismiss pickers.** Date and time pickers close with a downward swipe on their header.

### Changed

- **New long-press menu.** Edit, Duplicate and Share (or Edit, Done and Duplicate for tasks) appear as tiles above the remaining actions, with Delete last. The menu opens under your finger and can be swiped down to dismiss.
- Narrow Range views show longer weekday labels.
- Tap feedback is softer, and calendar controls no longer flash a rectangular highlight.
- The selected day in month view uses the same shade as the week strip, so the selector no longer changes colour when you pull between them.
- The event preview card sizes itself correctly when it has meeting or attachment rows.

### Fixed

- Editing the end of an event that spans several days no longer resets its dates, and the date picker opens on the right date.
- The date picker's month heading stays beside its navigation arrows.
- The Range header no longer replays its scrim animation.

## 0.7.0 — 2026-09-27

Calino 0.7.0 replaces the system date and time dialogs with Calino's own pickers, lets you slide and type event times in place, shows travel time on the timeline, and asks before completing a task with open subtasks.

### Added

- **Calino date and time pickers.** The framework dialogs are replaced by Calino's own cards. The time picker has snapping, looping hour and minute wheels (with AM/PM in 12-hour mode) and follows Calino's 24-hour setting. The date picker is a swipeable month grid that uses your week start, always shows the year, shows week numbers when that setting is on, and swaps to month and year wheels when you tap its heading. Each wheel responds to a swipe anywhere on its side of the card.
- **Month and year from calendar headings.** Tapping a calendar heading opens the month and year picker.
- **Slide and type event times.** Slide an event's clock sideways to move it by quarter hours, or long-press to type its times and dates in place. This works on the event card as well as in the editor; sliding one clock moves only that time, while sliding the rule between them moves both.
- **Travel time on the timeline.** Events with travel time show a faint band in the event's colour before them in the day view and Range. The band is labelled when there is room and opens the event when tapped.
- **Finishing open subtasks.** Completing a task that has open subtasks asks whether to mark them done too, with one undo that reopens them all. New subtasks start with the parent's due date, calendar, category and colour.

### Changed

- The sample calendar is explained by a dismissible notice.
- The recurrence scope choice ("this event" or "all events") is styled as a detail prompt.
- The task list's own completion banner is gone; completing tasks there uses the add pill's undo like every other surface.
- The Wear app uses the Calino launcher icon, and Wear edge complications show the event name alongside its countdown.
- The pill's view menu scrolls when the window is too short to show every row. Markdown headings scale to body text and lists sit closer together.

### Fixed

- Editing one occurrence of a recurring event in the sample calendar no longer affects the whole series.
- The end panel's downward dismiss no longer interrupts scrolling up through its content.

## 0.6.2 — 2026-09-26

Calino 0.6.2 improves event attachments and time zones, and restores due-time and reminder editing in the task detail screen.

### Added

- **Event attachments.** Open inline files from connected calendars, edit attachment links, and attach files to events. Attachment edits preserve files or links added by another client during a concurrent change.
- **Event time zones.** View an event's own clock, edit its time zone, and label hours in a second time zone. A New York time-zone example was added to the fixtures.
- **Android calendar links.** Standard calendar VIEW links now open Calino on the relevant day or an already visible event.

### Changed

- Categories in Settings list the categories in your calendars instead of sample names. Text fields and light and dark colors have been refined.

### Fixed

- **Task editing (#9, #10).** The task detail screen now shows and edits due time and reminders, including on tasks downloaded from CalDAV. The earlier fix handled reading and writing these fields, but this screen still hid the controls.
- Feed recurrence uses the supplied time-zone rules, and a failed feed refresh keeps the last valid subscription data.
- Event attachment changes rebase as individual additions and removals, preserving unrelated server changes.

## 0.6.1 — 2026-09-24

Calino 0.6.1 adds Agenda as an opening view, a search box in Settings and device-only reminders for read-only events, and fixes a round of CalDAV, task and month-view issues.

### Added

- **Agenda as the opening view.** Agenda can now be chosen as the view Calino opens on.

- **Settings search.** Settings are regrouped, and a search field at the top finds any setting by name.

- **Reminders for read-only events.** Events from subscriptions, read-only CalDAV calendars and non-writable imported calendars can now take a reminder from the detail card. The reminder is kept on the device and never written to the event.

### Changed

- **Search grows out of the pill.** Search opens from the add pill's own shape and shrinks back into it when closed, with the pill's glass over a blurred background.

- **Delete confirmation on the pill.** Contacts and journal entries now ask on the pill before deleting, like events and tasks, with a trash icon beside the question.

- **Dark mode cards.** Sheets, floating windows and side panels have a faint outline in dark mode so they stand apart from the page behind them.

- **Month view motion.** The month title stays level while sliding and fades at its edges, and the selected day fades with its page instead of sliding across unrelated dates.

### Fixed

- Nextcloud task due times and repeating reminders are read and written correctly, and task and alarm mapping now follows RFC 5545.
- Newly added calendars on the server are picked up, and incremental sync handles more server responses correctly.
- Stricter handling of server origins, the local cache, recurrences and cross-calendar moves.
- Multi-day events keep one lane across a month week row instead of splitting their bar.
- The event detail list runs to the card's edge instead of being cut off above the pill.
- A repeated Save no longer leaves the pill's progress running, and an overlapping failed write no longer reports Saved.

## 0.6.0 — 2026-09-23

Calino 0.6.0 adds a menu pill for moving between views, background sync for connected accounts, faster private search, and opt-in access for assistants and the phone's own search.

### Added

- **Background sync.** Connected CalDAV and CardDAV accounts refresh in the background, hourly by default. Settings offers 4-hour, 12-hour and 24-hour intervals, or Off. Queued edits are sent before new data is fetched, and reminders and the widget update from the result. Android may delay a sync to save battery.

- **Faster search.** Search for a connected account uses a private on-device index. The index stays inside Calino and is never shown to the system.

- **Menu pill.** The root add pill gains a view button showing the current view's icon. Tap it or swipe up from it to open a view menu (swipe up and release on a view to jump straight there; swipe the menu down to dismiss). Hold it for a dock with every view one tap away and an add button for events, tasks and journal entries. The label keeps its tap-to-add, sideways swipe between views and swipe up to search. Settings → **Menu pill** turns it off to keep the swipe-only pill.

- **Assistant access (experimental).** On Android 16 and newer, Settings → Data → **Let assistants use Calino** lets assistants such as Gemini read your events and tasks, open them in Calino, and prepare new events and tasks in Calino's editor for you to save. Off by default; journals and contacts are never shared, and nothing is saved without your Save.

- **Phone search.** Settings → Data → **Show in phone search** lets the phone's own search, such as Samsung Finder, find your events and tasks. Calino appears in Finder's app list either way, but answers only while this is on (off by default). Everything stays on the phone, and journals and contacts are never included.

### Changed

- **Navigation pill.** The collapsed pill shows just "+ <date>". The extended pill has a divider between the calendar views and Tasks, Journal and Contacts, and swiping right on it opens the sidebar.

- **Wear OS complication.** When an event is in progress, the complication shows its title and counts down the time left. Tasks show as an open ring in the watch agenda, so they are easy to tell apart from events.

- **Android 12 or newer is now required.** Search uses Android's built-in AppSearch instead of a bundled copy, which brings the APK back to about 4.4 MB. The search index is rebuilt after updating and stays private to Calino.

### Fixed

- Background retries of queued edits now report their result correctly.
- The watch app no longer reads its state or sends commands on the UI thread. If no phone accepts a request, the Phone button now shows a message.

## 0.5.0 — 2026-09-22

Calino 0.5.0 adds an experimental Wear OS companion, native Markdown rendering for event descriptions and task notes, and clearer recovery after a rejected task write.

### Added

- **Experimental Wear OS companion.** A paired watch receives a bounded agenda and open-task snapshot from the phone over the local Wear Data Layer. It includes Agenda and Tasks views, record details, a Tile, a complication, and task Complete/Tomorrow actions that the phone validates and applies.
- **Native Markdown in event descriptions and task notes.** Safe web/mail links and GFM task-list checkboxes render in the detail surfaces; checkbox edits use the existing calendar write path.
- **ADB sideload for Wear OS.** The separate `calino-wear-release.apk` is not distributed through Google Play. Connect ADB to a compatible watch and install it with `adb -s <watch-serial> install -r calino-wear-release.apk`.

### Fixed

- Rejected task saves and deletes restore the editor with the draft intact instead of leaving an invisible modal overlay blocking the app.
- An HTTP 404 during a task update no longer claims that the whole calendar disappeared; it identifies the missing calendar-or-task and asks the person to refresh.

### Known limitations

- The Wear OS companion is an experimental personal project made to try Calino with a Pixel Watch. Its future and long-term maintenance are uncertain; the phone remains the only CalDAV client and source of truth.
- The reported Nextcloud task-update 404 can still prevent a task change from syncing; this release fixes the resulting app freeze but has not established why that server returns 404. (#6)
- Calino-local reminders for events in read-only calendars are not yet supported. (#5)

## 0.4.0 — 2026-09-21

### Added

- **Edit opted-in device calendars.** Google, Exchange, and other calendars
  imported from Android's Calendar Provider are writable by default when the
  provider permits it, and writing can be turned off one calendar at a time.
  Their creates, edits, occurrence changes, and deletions
  go directly through the owning provider and never enter Calino's CalDAV
  queue.
- **In-app update notices.** Calino can check its own GitHub releases for a
  newer stable version and open the matching release page. The check sends no
  calendar or account data.

### Fixed

- Device-calendar writes now verify ownership, runtime permission, and stale
  provider state; preserve unsupported reminder rows; reject fields Android
  cannot represent; and apply related event and reminder mutations atomically.
- Recurring device events now handle detached and canceled occurrences without
  offering the unsupported “this and future” scope or silently colliding with
  an exception created by another calendar app.
- Compact-week paging keeps its selected-day handoff continuous during both
  swipe and tap transitions.
- Shared `.ics` files with common non-conforming details import more
  tolerantly without weakening normal calendar parsing.

### Known limitations

- **Android Calendar Provider write-back is still lightly field-tested.** It
  has automated coverage, but has not yet seen much everyday use across the
  range of Google, Exchange, and manufacturer calendar providers. For now,
  keeping an imported calendar's **Allow editing in Calino** toggle off is the
  recommended conservative choice; the calendar will remain visible in
  Calino but read-only.

## 0.3.0 — 2026-09-20

### Fixed

- **Self-hosted DAV servers can use a CA installed by the phone owner.** Calino
  now honors Android's user certificate store as well as its system roots, so
  a private CalDAV or CardDAV server works after its CA certificate is
  deliberately installed on the device. Certificate-chain and hostname
  validation still apply, and release builds continue to reject cleartext
  connections. (#4)

## 0.2.2 — 2026-09-20

### Added

- **A journal month overview.** The All-entries / By-month control is replaced
  by a month scrubber that opens into a month grid, using the calendar's own
  zoom vocabulary. The level never filters the list — a tap scrolls to the
  month instead.
- **An entry can change its day.** The journal editor gained a date chip on the
  Write/Preview line, and a moved entry travels the write path that already
  existed, replacing `DTSTART` on the server's VJOURNAL.
- **Swipe between journal entries.** The read modal pages like the event
  detail does, so the two chevrons in its footer are gone.
- **A markdown toolbar and a preview.** The journal editor has a
  selection-aware toolbar and a Write/Preview control.

### Fixed

- **A repeating task that carries only a due date now shows up.** A VTODO with
  an `RRULE` but no `DTSTART` — what tasks.org and other task clients emit —
  expanded to nothing, and the task vanished from every surface instead of
  merely losing its repeats. One-time tasks were never affected. (#3)
- The journal month grid is clipped while it unrolls. It used to draw straight
  through the handle, the month rule and the list cards beneath it for the
  whole drag.
- The sticky month rule no longer ignores the first visible entry, so an entry
  moved into a new month updates the rule and the scrubber without waiting for
  a scroll.

### Changed

- Journal entry cards carry an accent spine and a word count, and drop the date
  line the date column already states.
- The journal read modal reads as an editorial page: an accent date line, a
  headline title, and words-and-read-time meta between rules.
- The journal month block closes on the same hairline the day group headers
  use elsewhere.
- Event and task card interactions were refined.

## 0.2.1 — 2026-09-19

### Added

- **Show the phone's own calendars.** Settings → Calendars lists the calendars
  other apps on the device already sync — Google, Exchange and any others — and
  a toggle each. An imported calendar is read-only wherever it appears: the app
  that owns a calendar is the one that may change it.
- **An imported calendar is quiet by default.** Whoever owns it is already
  notifying for it, and Calino cannot silence them, so *Also remind me in
  Calino* is the person's deliberate opt-in per calendar rather than two
  notifications for one event.
- **Let other calendar apps see Calino's events.** Opted-in CalDAV calendars are
  projected into Android's `CalendarContract` under a Calino-owned account, so
  the system calendar picker, a watch face, Android Auto or a third-party widget
  can read them, and an edit made in another app is ingested back through
  Calino's own write pipeline. `docs/calendar-provider.md` records the ownership
  rules this follows and the risks the design had to answer by construction.

### Fixed

- A side panel's card draws its whole shadow. The event preview puts each event
  on a pager page, and a pager clips its pages, so the shadow used to end at a
  hard vertical line a few dp out from the card.
- An event swiped out of a side panel fades out at that same edge instead of
  being cut by it and vanishing an edge at a time.
- A modal's status-bar slice now follows a dismissal drag the whole way with the
  scrim below it, rather than clearing in a single frame as the drag begins. The
  scrims no longer ripple when tapped.
- A contact card's list, and the editor's, runs the full height of its card and
  passes under the floating pill, instead of stopping a lane's height short
  against a band of empty card.
- A month cell no longer drops a card to make room for the "+n" line: the line
  is charged as the 14dp of text it is rather than as a whole card.

### Changed

- Creating an event on empty timeline space is a press and hold, not a double
  tap. A scroll or a page swipe that begins on blank space is left alone.
- A multi-day range's add pill reads "New event" rather than naming a day nobody
  picked, and opens a blank editor anchored on the first day on screen.
- The fully expanded month does the same. The tablet split is the exception: its
  month is pinned beside a day pane, so the pill keeps naming that day until the
  pane is collapsed.
- Paging the agenda by month carries the date sideways with the finger, the way
  every other month change in the app does, instead of relabelling once the page
  has settled. An arriving page reports the day its own list is resting on.
- A multi-day run opens the way its days do, unrolling from its first day's card
  across the week. Grid markers and the cards they become now share one swatch,
  so nothing shifts color across the morph.
- The expanded month keeps its selected-day marker only where it means
  something: beside a day pane, driven by that pane's own travel. On a phone the
  marker leaves together with the expansion.
- The top of Contacts is slimmer — no subtitle, a search pill in place of the
  Material box, and a hairline parting the header from the names.
