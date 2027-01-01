# Luwte

A calm start screen for Android TV and Google TV. No advertising, no recommendations, no accounts and no tracking: a clock, your own apps and, if you like, a few lines about your home.

*Luwte* is Dutch for shelter from the wind.

![Start screen with a clock, house lines and five apps on black](docs/images/start-black.webp)

| Soft background | All apps | Menu of a tile |
| --- | --- | --- |
| ![Start screen on a soft dark background](docs/images/start-soft.webp) | ![Grid with all installed TV apps](docs/images/all-apps.webp) | ![Menu to open, move or remove a tile](docs/images/tile-menu.webp) |

![Child mode: two apps in colour, the others grey with a lock](docs/images/child-mode.webp)

The screenshots show test data and stand-in app banners.

## What it does

- Shows the apps you choose. Hold OK on a tile to move or remove it, or on an app under *Alle apps* to add it.
- Opens with the Home button. The Google start screen stays installed as a fallback.
- Has a truly black background for OLED and QLED screens, and a soft one.
- Opens HDMI inputs and the TV settings.
- Has a child mode: the TV turns on with only the apps you allow, a code opens the rest. HDMI inputs keep working.
- Stays away from Google TV child profiles, so a child keeps the allowed apps only.

## Without Home Assistant

Works fine. You get the clock, the date and your apps. The panel on the right and the weather line stay empty, and the app makes no network requests.

Luwte is not tied to one house: the repository and the app contain no address or key. You send those to your own TV once, see below.

## Good to know first

- The child mode keeps young children out of other apps. It is not as strict as a Google child profile: apps use your own accounts and there are no time limits.
- The interface is in Dutch only.
- It is a personal project, made for Android 14 and used on one TCL Google TV. Other TVs are not tested.
- There is no ready-made download. You build and sign it yourself and install it with `adb`.
- It uses an accessibility service to handle the Home button. With a child lock it also sees which app is opened. It cannot read what is on the screen.

## Install

You need JDK 17, the Android SDK and a TV with USB or wireless debugging switched on.

    ./gradlew :app:assembleDebug
    adb install -r --user 0 app/build/outputs/apk/debug/app-debug.apk

Switch on the accessibility service. This command replaces other accessibility services; check `settings get secure enabled_accessibility_services` first and join several with `:`.

    adb shell settings put secure enabled_accessibility_services nl.rensjaspers.luwte/nl.rensjaspers.luwte.system.HomeKeyService
    adb shell settings put secure accessibility_enabled 1

[AGENTS.md](AGENTS.md) has the signed build, the extra step for TCL TVs and how it all works. The starting apps are in [default_layout.json](app/src/main/assets/default_layout.json); apps that are not installed are left out.

To go back: `adb uninstall nl.rensjaspers.luwte`.

## Show lines about your home

Luwte fetches one address every 20 seconds while it is visible. Anything that answers with this JSON works, for example a small Home Assistant integration or a script:

```json
{
  "headline": "7° · Cloudy",
  "items": [
    { "level": "alert", "icon": "washer", "title": "Empty the washer", "text": "Done since 10:12" },
    { "level": "info", "icon": "energy", "title": "€ 2.40 of energy today" }
  ]
}
```

Your side decides what appears. Luwte knows no devices: the dishwasher and vacuum in the screenshots are just lines somebody sent. Without lines there is no panel, so send only what matters right now.

- `headline` appears below the date. At most four items are shown.
- `level`: `alert`, `active` or `info`.
- `icon`: `alert`, `washer`, `dishwasher`, `vacuum`, `doorbell`, `energy`, `sun` or `climate`. Others show a house.
- The request carries your key in the header `X-Luwte-Key`. Check it on your side.

Tell the TV where to look:

    adb shell am broadcast -n nl.rensjaspers.luwte/.system.ConnectionReceiver --es url http://<address>/<path> --es key <your key>

The key travels over plain HTTP unless you use an `https` address, so make one key just for this.

## Licence

[MIT](LICENSE). The font Nunito has its own licence, the [SIL Open Font License](licenses/Nunito-OFL.txt).
