# B1-Guard v2.0 — Changelog

## Major Changes

### Core Systems
- **Complete architecture rewrite** — Clean, maintainable code without templates
- **Smart Violation Level (VL) system** — Decay mechanism prevents false positives
- **Ping compensation** — More accurate detection accounting for player latency
- **Grace Period** — New players protected from penalties during first seconds after join
- **Adaptive thresholds** — Configurable sensitivity for each check type

### Features
- **Extended logging** — Detailed action logs with timestamps
- **Discord integration** — Webhook notifications for bans
- **Permission system** — Flexible roles for admins and moderators
- **GUI dashboard** — Visual interface for player statistics
- **Performance profiler** — Built-in CPU usage monitoring

### Commands
- `/b1guard info <player>` — View player violation data
- `/b1guard alerts` — Toggle cheat alerts
- `/b1guard reload` — Reload configuration
- `/b1guard ban <player>` — Manual ban
- `/b1guard unban <player>` — Unban player
- `/b1guard gui` — Open visual dashboard
- `/b1guard debug <player>` — Toggle debug mode
- `/b1guard stats` — Server statistics
- `/b1guard version` — Plugin version

### Checks

**Movement:** Fly, Speed, Timer, NoFall, Jesus, NoSlow, Step, Phase, Velocity, ElytraFly, InventoryMove, BadPackets

**Combat:** KillAura, Aimbot, AutoClicker, FastBow

**World:** Scaffold, Nuker, FastPlace, MiningProfiler

**Player:** Inventory

### Performance
- Optimized calculations — Reduced object creation
- Async packet processing (experimental)
- Distance-based checks (configurable radius)
- Real-time load profiling

### Technical Details
- Minecraft: 1.20.4 (compatible with 1.17+)
- Dependencies: ProtocolLib 5.3.0+
- Java: 17+
- Size: ~72 KB
- License: Open Source

---

## Version History

### v2.0 (Release)
- Complete anti-cheat core rewrite
- VL decay system implementation
- Ping compensation
- Grace Period for new players
- Per-check configuration settings
- Discord webhook integration
- Enhanced logging system
- GUI monitoring panel
- Admin commands suite
- Performance optimizations
- Fixed false positives
- Removed all template code traces

### v1.0 (Previous)
- Basic check implementation
- Simple violation system
- Minimal configuration

---

## Installation

1. Download `B1-Guard-2.0.jar`
2. Place in server `plugins` folder
3. Install [ProtocolLib](https://www.spigotmc.org/resources/protocollib.1997/)
4. Restart server
5. Configure `config.yml`

---

Made with passion for the Minecraft community.  
Don't resell, just enjoy!

— b1spect
