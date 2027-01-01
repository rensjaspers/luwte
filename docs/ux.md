# Luwte: UX design

Luwte ("shelter from the wind") is a private start screen for one family's Android TV.

## What the user asked for

- A launcher that is calm, respects their time and shows useful things. No advertising.
- The most important information from Home Assistant.
- The apps the family uses: mainly Jellyfin, then Spotify, sometimes Netflix, Videoland and Disney+. Set up in advance, easy to change later.
- Children only use the apps their parents allow. The account chooser of the TV stays as it is.
- An option for a truly black background, so an OLED or QLED screen stays dark.

## Rules

- Nothing on the screen asks for attention unless something at home needs it. No recommendations, no posters or previews, no sound, no moving background. Tiles show only the banner of the app itself.
- All interface text is Dutch and readable from 3 m.
- Exactly one thing has focus: white outline or white fill. Lists do not wrap.
- OK does the obvious thing. Holding OK (0.6 s) opens a menu and never also triggers OK. The menu key does the same.
- Back goes one step back and never leaves the start screen. Home always returns to the first tile.

## Start screen

Clock, date and weather on the left. On the right at most four lines about the house, most urgent first; the rest stays hidden. Amber means someone has to do something, green means something is running, grey is information. No lines: no panel.
Below: five tiles at a time, then Alle apps, Bronnen (only when the TV has HDMI inputs) and Instellingen.
Holding OK on a tile: move it, take it off, or choose which app it opens when there are several. The first tile prefers Kijkkast and uses the Jellyfin app until Kijkkast is installed.
Alle apps lists every TV app. Holding OK puts one on the start screen or takes it off.

## Home key

Short press opens Luwte. Holding it opens the quick panel of the TV, or the TV settings when the TV refuses that (the TCL does).
Instellingen contains the profile chooser (only when the TV has other profiles), the TV settings, the black background (on by default), the Google start screen and a switch for the Home key. After "Google-startscherm openen" Luwte stays away until the next press on Home.

## Profiles

The TV asks who is watching, as before. After an adult was chosen the screen is black for about a second and then Luwte appears; the Google start screen is not shown in between. After a long standby the TV asks again, and Luwte never covers that question. In a child profile Luwte never appears: the child gets the start screen of Google with the allowed apps, and Home stays there. Leaving it asks for the parent code.
