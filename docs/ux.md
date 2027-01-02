# Luwte: UX design

Luwte ("shelter from the wind") is a private start screen for one family's Android TV.

## What the user asked for

- A launcher that is calm, respects their time and shows useful things. No advertising.
- The most important information from Home Assistant.
- The apps the family uses: mainly Jellyfin, then Spotify, sometimes Netflix, Videoland and Disney+. Set up in advance, easy to change later.
- Children only use the apps their parents allow, without a separate TV profile. They may switch the HDMI input. The TV always turns on in child mode; a code opens the rest.
- An option for a truly black background, so an OLED or QLED screen stays dark.

## Rules

- Nothing on the screen asks for attention unless something at home needs it. No recommendations, no posters or previews, no sound, no moving background. Tiles show only the banner of the app itself.
- All interface text is Dutch and readable from 3 m.
- Exactly one thing has focus: white outline or white fill. Lists do not wrap.
- OK does the obvious thing. Holding OK (0.6 s) opens a menu and never also triggers OK. The menu key does the same.
- Back goes one step back and never leaves the start screen. Home always returns to the first tile.

## Menus

A menu is one card: the options on the left, and on the right what the focused option does. Only that text changes while moving, so nothing jumps.
The explanation sits beside the options because below them seven options no longer fit on the screen. It says what happens, what stays the same and how to get back.
A switch shows "Aan" or "Uit" and explains both. A check mark is only for the chosen one of several. Bronnen has no explanation: the name of the input says enough.
Google is only named where the profiles are really from Google; its start screen is "Startscherm van de tv".

## Start screen

Clock, date and weather on the left. On the right at most four lines about the house, most urgent first; the rest stays hidden. Amber means someone has to do something, green means something is running, grey is information. No lines: no panel.
Below: five tiles at a time, then Alle apps, Bronnen (only when the TV has HDMI inputs) and Instellingen.
Holding OK on a tile: move it, take it off, or choose which app it opens when there are several. The first tile prefers Kijkkast and uses the Jellyfin app until Kijkkast is installed.
Alle apps lists every TV app. Holding OK puts one on the start screen or takes it off.

## Home key

Short press opens Luwte. Holding it opens the quick panel of the TV, or the TV settings when the TV refuses that (the TCL does).
Instellingen contains the profile chooser (only when the TV has other profiles), the TV settings, the black background (on by default), the start screen of the TV and a switch for the Home key. After "Startscherm van de tv openen" Luwte stays away until the next press on Home.

## Remotes on a phone

A remote on a phone or in Home Assistant can open an app by name, like OK on a tile. It does nothing while the TV asks who is watching, in a Google child profile, or until Luwte has seen that an adult is watching; after an update that takes one press on Home, or with a code set turning the TV off and on once. In child mode an app that is not allowed is replaced by the start screen with "Kinderslot is actief".

## Child mode

Off until an adult sets a code of four digits under Instellingen. From then on the TV turns on in child mode, and stays in it until somebody enters the code. It returns when the TV turns off or with "Kindermodus" next to Instellingen.
In child mode the allowed apps come first and the other tiles are grey with a small lock in the corner. OK on a grey tile asks for the code and then opens that app. Below the tiles are only Bronnen and Ontgrendelen: no Alle apps, no Instellingen, no menus, no moving.
An app that opens in another way, such as with a shortcut button or by voice, is replaced by the start screen with the line "Kinderslot is actief". Nothing on the start screen names parts of the TV that the family does not know, such as the Google start screen.
Holding OK on an app shows "Mag in kindermodus" when unlocked.
The code is entered on a keypad with the arrow keys or with the number keys of the remote. After four digits it is checked at once. After five wrong codes it takes a minute before the next try.

## Profiles

This is about the profiles of Google, which the child mode makes unnecessary. With a code set, Luwte skips the question who is watching; "Ander Google-profiel kiezen" still opens it. Without a code the TV asks as before. After an adult was chosen the screen is black for about a second and then Luwte appears; the Google start screen is not shown in between. After a long standby the TV asks again, and Luwte never covers that question. In a child profile Luwte never appears: the child gets the start screen of Google with the allowed apps, and Home stays there. Leaving it asks for the parent code.
