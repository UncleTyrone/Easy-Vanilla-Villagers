# Changelog

All notable changes to Easy Vanilla Villagers are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-28

First public release of Easy Vanilla Villagers for Minecraft 26.4.x on Fabric.

This build ports the original Villager AI 1.0.0 feature set to 26.4.1. It runs in solo worlds, LAN worlds, and dedicated servers, and vanilla clients can join a server that has the mod. The mod id remains `villagerai`. The display name is Easy Vanilla Villagers.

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
- Solo world, LAN, and dedicated server support through the integrated or dedicated server.
- Fabric API requirement wherever the mod is installed.
- Local client install that loads the mod for solo worlds, lists it in Mod Menu, and provides a config screen for solo and LAN worlds.

### Changed

- Targeted Minecraft 26.4.1, Fabric Loader 0.20.1, Fabric API 0.170.1+26.4.1, and Java 25.
- Load on both client and server so solo worlds can run the mod and a local install appears in Mod Menu, while vanilla clients can still join a dedicated server that has the mod.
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
- Fabric API: required wherever the mod is installed
- Java: 25 or newer
- Environment: client and server
- Solo worlds: supported with a local install
- LAN worlds: supported
- Dedicated servers: supported
- Clients: vanilla clients can join a dedicated server; solo play needs the local install
- License: MIT

### Notes

- `/evv toggle-roam` updates `disableRoaming` immediately. Other config edits take effect after a server or world restart.
- This release is Fabric only.
- Solo worlds need `easy-vanilla-villagers-1.0.0.jar` and Fabric API in the local instance `mods` folder.
- Dedicated servers need the same files on the server. Joining players can use a vanilla client.
- When installed locally with Mod Menu, the config screen edits settings for solo worlds and LAN worlds hosted on that client.
