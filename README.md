# Critical & Lepus Tracker (Fabric 1.21.11, client-side)

- Item named "Critical" in your main hand: every hit on a player counts 1..10, shows 10/10 for a moment, then resets.
- Item named "Lepus": right-click use starts a 15 second timer (shows READY when done).
- Counter and timer reset when you join/leave a server.
- Press K (rebind in Controls) for the settings menu: toggles, position, size, color, font style, reset button.
- Names, max hits and timer length can also be edited in config/critlepus.json.

## Build the jar with no setup (GitHub)
1. Make a free GitHub repo and upload everything in this folder (keep the .github folder).
2. Open the Actions tab, run "build" (it also runs on every upload).
3. Download the "critlepus-jar" artifact, unzip it, put the .jar in .minecraft/mods (needs Fabric + Fabric API).
