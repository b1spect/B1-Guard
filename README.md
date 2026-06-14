# B1-Guard

B1-Guard is a private, high-performance anti-cheat plugin for Minecraft servers (Paper/Spigot 1.20+). 
Built heavily around packet-level listening via ProtocolLib, it aims to catch advanced combat and movement clients while keeping CPU usage minimal.

## Features
- **Packet-Level Combat Checks:** Advanced KillAura, Reach (with proper hitbox math), and FastBow detections.
- **Strict Movement Processors:** Elytra+, Spider, Fly, Velocity, and NoSlow checks.
- **Statistical Profiling:** Silent X-Ray monitoring to catch greedy miners without the performance hit of obfuscation.
- **GUI Control Panel:** Full inventory interface (`/b1guard gui`) for monitoring and managing players.

## Dependencies
- **ProtocolLib 5+** (Required)
- **PaperMC** (Highly Recommended for async operations)

## Commands
- `/b1guard gui` - Open the admin control panel.
- `/b1guard info` - View plugin version and loaded checks.
- `/b1guard alerts` - Toggle cheat alerts on/off.
- `/b1guard ban <player>` - Ban a player.
- `/b1guard unban <player>` - Unban a player.

## Permissions
- `b1guard.admin` - Access to `/b1guard` commands and GUI.
- `b1guard.alerts` - Receive cheat alerts (OPs have this by default).
- `b1guard.bypass` - Bypass all anti-cheat checks.

## Installation
1. Install ProtocolLib into your `plugins` folder.
2. Drop `B1-Guard.jar` into your `plugins` folder.
3. Restart the server.

> **Note:** This is a private anti-cheat engine. Not recommended for public redistribution without source access.

---
**Author:** b1spect
