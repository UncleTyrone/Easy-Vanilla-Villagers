# Changelog

All notable changes to Easy Vanilla Villagers are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-28

First public release of Easy Vanilla Villagers for Minecraft 26.4.x on Fabric.

This build ports the original Villager AI 1.0.0 feature set to 26.4.1, runs on the server, and keeps vanilla clients able to join. The mod id remains `villagerai`. The display name is Easy Vanilla Villagers.

### Added

- No-Roam villager AI that removes aimless wandering while keeping work, sleep, bell meetings, trading, breeding, panic, and raid behavior.
- Per-activity roaming controls for idle, work, bell meetings, rest, and baby play.
- Nearest-villager workstation assignment for player-placed and naturally generated job sites within 48 blocks.
- Job-site search that prefers the closest eligible unemployed adult villager and skips babies and nitwits.
- `config/villagerai.json` with six options, all defaulting to enabled:
  - `disableRoaming`
  - `disableWorkRoaming`
  - `disableBellRoaming`
  - `disableRestRoaming`
  - `disableBabyRoaming`
  - `assignNearestVillager`
- Inspection commands `/villagerstats`, `/villagerStats`, and `/evv`, including `status`, `calendar`, `gui`, and `toggle-roam`.
- Chat inspection covering profession, career level, XP, baby or adult status, workstation, bed, meeting bell, AI activity, walk target, and current AI mode.
- Daily schedule view with world time, day count, adult routines, and current mod settings.
- Vanilla dialog overlay for villager stats and the daily schedule, opened with `/evv gui` or sneak-right-click on a villager.
- Operator toggle for No-Roam AI at permission level 2, with an immediate refresh of loaded villagers.
- Dedicated server, LAN, and singleplayer support through the integrated or dedicated server.
- Fabric API requirement on the server only.

### Changed

- Targeted Minecraft 26.4.1, Fabric Loader 0.20.1, Fabric API 0.170.1+26.4.1, and Java 25.
- Set the mod environment to server so clients can join with a vanilla install.
- Replaced the client Press V overlay with chat output and vanilla dialogs that work for unmodded clients.
- Displayed profession names in readable form, such as Farmer, in inspection output.
- Treated missing config keys as enabled so incomplete `villagerai.json` files keep the default behavior.

### Fixed

- Released claimed job-site POI tickets when a closer eligible villager takes a workstation from a novice with no XP.
- Cleared walk targets and refreshed brains after workstation reassignment so the previous claimant stops pathing to the stolen job site.

### Compatibility

- Minecraft: 26.4.x
- Loader: Fabric
- Fabric Loader: 0.20.1 or newer
- Fabric API: required on the server
- Java: 25 or newer
- Environment: server
- Clients: vanilla clients supported
- License: MIT

### Notes

- `/evv toggle-roam` updates `disableRoaming` immediately. Other config edits take effect after a server or world restart.
- This release is Fabric only.
- Install `easy-vanilla-villagers-1.0.0.jar` together with Fabric API on the server or singleplayer instance.
