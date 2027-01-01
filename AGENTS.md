# Luwte

Private start screen for one family's Android TV (Google TV, Android 14). Kotlin and Compose for TV.
The UX rules are in `docs/ux.md`. Change that file together with the behaviour.

## Structure

- `domain`: pure Kotlin, no Android, no display text. Unit tested.
- `data`: installed apps, artwork, TV inputs, the Home Assistant feed and local settings.
- `system`: the Home key and opening other screens.
- `ui`: presenters (state and remote keys) and Compose screens.

The whole app is one focus target. `RemoteInput` turns key events into `RemotePress`, `LauncherViewModel` routes them.
Do not add focusable composables.

`default_layout.json` holds the starting tiles. A tile lists packages in order of preference; the first installed one is used.
Changes made on the TV are stored on the TV and win over that file.

## How it replaces the Google start screen

Google TV gives its own launcher a higher priority than any installed app, so choosing another default has no effect.
Disabling the Google launcher works, but also removes its quick panel, and leaves the TV without a start screen when the
replacement breaks. Luwte therefore leaves the Google launcher in place:

- `HomeKeyService` is an accessibility service that handles the Home key and opens Luwte when the Google start screen appears,
  for example after a restart or through a virtual remote. It only receives window events of the Google launcher and cannot read screens.
- `TakeoverGuard` stops after three starts that never came up, so a broken version leaves the Google start screen usable.
  Opening Luwte successfully resets this.

The setting survives restarts and app updates. A system update can switch it off; repeat the install steps then.

## Home Assistant

Luwte shows what `GET /api/luwte` returns and has no other access. The `luwte` integration and `packages/luwte.yaml` in the
Home Assistant configuration repository decide which lines appear. Adding or changing a line needs no new app version.
Levels: `alert`, `active`, `info`. Icon names are in `HouseStyle`.
The address and key are sent to the TV once and are not part of the app or this repository. The receiver requires the `DUMP` permission, which adb has and normal apps cannot get.
The feed travels over plain HTTP on the home network, like the rest of Home Assistant there. The key only opens those lines.

## Build and test

Needs JDK 17, the Android SDK (platform 37.2) and a `local.properties`:

    sdk.dir=...
    luwte.keystore=...            # release builds only
    luwte.keystorePassword=...    # release builds only

    ./gradlew :app:testDebugUnitTest :app:lintDebug
    ./gradlew :app:assembleRelease

Keep using the same keystore, otherwise the TV refuses the update.
`input keyevent 3` skips the key filter and only tests the fallback. Use the `uinput` shell command to imitate a real remote.

## Install on the TV

    adb install -r app/build/outputs/apk/release/app-release.apk
    adb shell settings get secure enabled_accessibility_services      # keep other services: separate them with ":"
    adb shell settings put secure enabled_accessibility_services nl.rensjaspers.luwte/nl.rensjaspers.luwte.system.HomeKeyService
    adb shell settings put secure accessibility_enabled 1
    adb shell am broadcast -n nl.rensjaspers.luwte/.system.ConnectionReceiver --es url http://<home-assistant>:8123/api/luwte --es key <key>

## Going back

On the TV: Instellingen, then "Home-knop opent Luwte". Or remove it completely:

    adb uninstall nl.rensjaspers.luwte

The Google start screen returns at once. Nothing else on the TV was changed.
