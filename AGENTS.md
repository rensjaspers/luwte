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
  for example after a restart or through a virtual remote. It receives window events of the Google launcher only, or of all
  apps while a child lock is set. It cannot read screens.
- `TakeoverGuard` stops after three starts that never came up, so a broken version leaves the Google start screen usable.
  Opening Luwte successfully resets this.

## Child lock

Luwte has its own child lock, so a family can stay in one TV profile and still reach the HDMI inputs. It is off until somebody sets a code.

- `ChildLock` holds the rules. It locks when the screen goes off and when the app or the TV starts. Five wrong codes block it for a minute.
  Only a salted hash of the code is stored. `default_child_apps.json` holds the apps that are allowed at first.
- `LockKeeper` opens Luwte again when a blocked app comes to the front, also through a shortcut button or the assistant. It also checks
  the front app when the screen goes off or on, because an app that was already open gives no new event.
- `AppGate` blocks whatever can be started as an app, the TV settings and the Google launcher. Packages that handle HDMI inputs are never
  blocked. Other windows, such as the volume bar, the screensaver and the assistant, cannot be started as an app and stay allowed.
- With a lock Luwte also replaces a profile chooser that Google opens by itself. "Ander Google-profiel kiezen" still works.

It is weaker than a Google child profile. Apps run under the accounts of the adult, a blocked app can be visible for a moment before Luwte
returns, and Google's time limits do not apply. When Luwte fails to start three times or "Home-knop opent Luwte" is off, the lock does not
work either: a broken version must never make the TV unusable. Whoever has adb access can remove it.

## Child profiles

Google TV runs a child profile as a separate Android profile next to the owner. Its start screen, allowed apps, time limits and
the parent code belong to Google, so Luwte stays away completely while such a profile is active:

- `ViewerGuard` only lets Luwte take the Home key after the Google home screen of an adult was seen. It starts closed, closes when the
  profile chooser opens or a child profile starts.
- `SystemProfiles` sees a child when another profile runs or when Google has suspended Luwte. That also holds right after a restart.
- `ViewerWatcher` waits before it trusts the Google home screen: Google shows that screen briefly before it opens the chooser
  (up to 0.25 s later) and before it starts the chosen child profile (0.43 s later). 0.7 s for a known adult, 1.2 s after a choice,
  2.5 s just after a restart. `HomeCheck` holds the rules. Opening an app cancels the wait; for that the service receives window
  events of all apps while it waits.
- `HomeCover` hides the Google home screen behind plain black during that wait. It already appears when OK is pressed in the chooser,
  because the window event of the Google home arrives about 0.3 s after it is visible. It never covers a child's start screen for longer
  than three seconds and always removes itself.
- After a long standby Google asks again who is watching. Without a child lock Luwte must not cover that: `MainActivity` opens the chooser again whenever
  it is in front while a choice is pending.
- Google suspends every app that is not allowed, Luwte included. Luwte must not be installed inside the child profiles.

Without other profiles on the TV none of this applies.

## What survives

The setting survives restarts and app updates. A system update can switch it off; repeat the install steps then.

## Home Assistant

Luwte shows what `GET /api/luwte` returns and has no other access. The `luwte` integration and `packages/luwte.yaml` in the
Home Assistant configuration repository decide which lines appear. Adding or changing a line needs no new app version.
Levels: `alert`, `active`, `info`. Icon names are in `HouseStyle`.
The address and key are sent to the TV once and are not part of the app or this repository. The receiver requires the `DUMP` permission, which adb has and normal apps cannot get.
The feed travels over plain HTTP on the home network, like the rest of Home Assistant there. The key only opens those lines.

## Opening apps by name

Remotes such as the Android TV Remote integration of Home Assistant ask for an app with `market://launch?id=<package>`.
Without an app that handles this link the TV ignores the request. `AppLinkActivity` handles it and opens the app like a tile does.
It has no `BROWSABLE` category, so a web page cannot use it, and it only works when `ViewerGuard` knows that an adult is watching. A blocked app is replaced by `LockKeeper`, as with a shortcut button.

    adb shell am start -a android.intent.action.VIEW -d 'market://launch?id=com.netflix.ninja'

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

    adb install -r --user 0 app/build/outputs/apk/release/app-release.apk
    adb shell cmd appops set nl.rensjaspers.luwte AUTO_START allow    # TCL only
    adb shell cmd appops write-settings
    adb shell settings get secure enabled_accessibility_services      # keep other services: separate them with ":"
    adb shell settings put secure enabled_accessibility_services nl.rensjaspers.luwte/nl.rensjaspers.luwte.system.HomeKeyService
    adb shell settings put secure accessibility_enabled 1
    adb shell am broadcast -n nl.rensjaspers.luwte/.system.ConnectionReceiver --es url http://<home-assistant>:8123/api/luwte --es key <key>

TCL blocks services of installed apps after a restart and after a child profile unless `AUTO_START` is allowed. Android saves that
choice only after a while, so without `write-settings` a quick restart loses it. The log says `[TclAppBoot]:forbid bind service`.
After installing, test a restart and a switch to a child profile and back.

## Going back

On the TV: Instellingen, then "Home-knop opent Luwte". Or remove it completely:

    adb uninstall nl.rensjaspers.luwte

The Google start screen returns at once. Nothing else on the TV was changed.

## Public repository

This repository is public. Keep home network addresses, names, keys, screenshots of a real TV and details about the household out of
commits, pull requests and documentation. Use test data for screenshots.
