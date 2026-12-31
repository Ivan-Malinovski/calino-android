# Google Play build

The Play bundle differs from the GitHub APK in one way: the in-app check
against Calino's GitHub releases is off (`R.bool.calino_update_check_enabled`
is false), because Play delivers updates and its policy does not allow steering
people to another update source.

```bash
distrobox enter android-sdk -- bash -lc './gradlew :app:bundleRelease -PplayStore=true'
# app/build/outputs/bundle/release/app-release.aab
```

Without `-PplayStore=true` the flag defaults to the GitHub behaviour, so
`assembleRelease` is unchanged. The bundle is signed with the same release key
(`keystore/`, backed up in Bitwarden; see `HANDOFF.md`).

## Before the first upload

- **Play App Signing.** Upload the existing release key when the app is
  created if people who sideloaded should be able to update from Play. A key
  Google generates cannot update an installed sideloaded build; those users
  would have to uninstall and lose app data. This is chosen once, at creation.
- **Settings > About > Releases** (an uncommitted change when this was written)
  links to GitHub. Hide it in the Play build with the same resource flag.
- Console work that cannot be done from the repo: privacy policy URL, store
  listing and graphics, Data safety form (calendar/contact data goes only to the
  server the person enters; AI photo import goes to the provider they pick),
  content rating, the `SCHEDULE_EXACT_ALARM` declaration (calendar reminders),
  and any closed-testing requirement for the account.

## Android contact birthdays

The phone currently targets SDK 36. For the SDK 37 transition, review the
[Google Play contacts permission declaration](https://support.google.com/googleplay/android-developer/answer/16935362)
effective January 27, 2027. The listed use case of managing all contacts’
birthdays matches Calino's optional read-only birthday calendar. The feature
needs to discover birthdays across the address book and follow changes after
opt-in. A single contact selection cannot supply that view. Include the
in-app disclosure, permission flow and [local data handling](contact-birthdays.md)
in the policy and Data safety review before submission. No declaration has
been submitted from this repository.
