# RAMA • Sarayu
One Android app, API 26+, Java and Android framework only. Open this directory in Android Studio with JDK 17, Android SDK 35. Run with Android Studio or use gradlew.bat assembleDebug on Windows. The supplied test APK uses its own temporary signing key. A locally signed build needs a fresh install. Uninstalling erases counters, so choose your build before starting long-term use.

1. In RAMA tap Sky for automatic or fixed colours. Choose Apply live wallpaper and confirm the destination with Android. Keep the top of Home clear. If enabled on the lock screen, custom text will be public there too.
2. Tap Add Mala and confirm, or long press Home and choose Widgets > RAMA. Drag above your existing dock and resize. Tap the ring for one chant, the name to switch and totals to open RAMA. All widget instances share state.
3. Leave the verse empty for four rotating excerpts. Wallpaper refreshes once a minute while visible. Clock ranges are 04:00 dawn, 06:00 day, 17:00 evening and 19:30 night in local time. No astronomical calculations. Drik Panchang opens externally.
4. Mala totals use local completion date and a Monday week. Partial malas carry over. Date updates may be delayed by Android until interaction. Haptics may be limited by the system in the background. Tap the in-app ring for faster sessions.
5. To remove, choose a different wallpaper first and drag the widget to Remove. No launcher change needed.

Sky.java draws the river, State.java holds palettes selection, verse and counting logic, Mala.java implements the widget, Main.java is the setup screen. No internet permission, trackers, backup or analytics. Verify at 107, 108, 109 and after mode changes on your handset.

## Version 1.1
- Under Shortcut bar, tap each of four slots to assign an installed launcher app. Long press to reset. Choose app icons or initials, circular or rounded frames, or no frame. Use Add shortcut bar to Home to pin this optional widget. It leaves Moto's dock and navigation controls in place.
- Choose Temple gold, Saffron, Cream or Tulsi. The wallpaper meter wraps the Tilak with a battery arc, optionally showing percentage. Daytime uses a dark ink for contrast. Updates on visibility and roughly once per minute. Hide the verse independently.
- Open full-screen Jap from RAMA, the fourth default shortcut or the Naam Jap Quick Settings tile. Swipe from an edge to briefly reveal system bars, or tap Finish session. The ring shares counts with the existing Mala widget. Android may require unlock.
- Moto Launcher and Android retain control of system icons and buttons. No accessibility service, overlay or root access required.
- GitHub Actions creates a debug APK with a temporary signing key. Android requires the same signing certificate to update. Uninstalling clears local counts.

## RAMA 2.0
Choose Apply live wallpaper in RAMA. Android decides whether it can be shared with the lock screen. Visual effects appear on visible wallpaper only. No overlay service or accessibility permission is used.

- Battery halo → 108 beads maps battery percentage to a 108-point arc. Charging glow animates the Tilak. The optional camera pill shows battery and status. Choose one of three vertical positions to fit the device.
- Notification edge lighting → Test on Home. For real alerts, select apps, enable pulses and grant notification access separately. Android grants broad notification visibility. RAMA only checks the source package and ongoing flag on posted notifications. No notification payload is stored. Revoke access in Android notification settings when finished.
- Shortcut bar → Icon style → Line art uses custom glyphs in the RAMA widget. Unrecognized apps fall back to initials.
- Monthly calendar shows completed malas for the selected mantra. Tap a date for both counters.
- Guru Vani → Choose recording opens the system audio picker. Select one file at a time, play or pause in RAMA, the pinned widget or system media controls. Paused sessions stop after five minutes. Forget recording releases the saved file permission and leaves the original intact.
- Festival previews stay selected until Automatic or Off. Saved dates follow the phone's local date. Edit dates for local practice and future years. These are visual themes, not fasting advice. The 2027 presets use [Indore Ekadashi dates](https://www.kalpanchang.in/vrat/ekadashi/indore/2027) with the listed Vaishnava alternatives and Drik Panchang's [Ram Navami](https://www.drikpanchang.com/dashavatara/rama-navami/rama-navami-date-time.html) and [Hanuman Jayanti](https://www.drikpanchang.com/festivals/hanuman-jayanti/hanuman-jayanti-date-time.html) dates for North India.

Run the standalone checks with JDK 17 from the repository root.

```sh
javac -d build/checks app/src/main/java/in/satwik/rama/Festival.java checks/CalendarCheck.java
java -ea -cp build/checks in.satwik.rama.CalendarCheck
```
