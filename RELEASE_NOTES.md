# Easy Vanilla Villagers 1.0.0

Smarter villager AI and behavior for Minecraft 26.4.x.

Easy Vanilla Villagers 1.0.0 is the first Fabric release of this mod for Minecraft 26.4.1. Villagers stay near their homes and jobs, nearby unemployed villagers claim available workstations, and players can inspect villager details in-game. The mod runs on the server. Vanilla clients can join.

## Highlights

- No-Roam AI keeps villagers from wandering away while work, sleep, and bell meetings stay intact.
- Newly available workstations go to the nearest eligible unemployed villager.
- Inspection works through chat, commands, sneak-right-click, and a vanilla dialog overlay.
- Operators can toggle No-Roam AI without restarting the world.
- Dedicated servers, LAN worlds, and singleplayer are supported.

## Villager AI

When No-Roam is enabled, idle, work, meet, rest, and baby play routines drop the wander behaviors that send villagers away from the village. Panic, raid, and hide behavior stay vanilla, so villagers can still flee danger.

Each activity can be tuned in `config/villagerai.json`:

- Idle roaming
- Work roaming
- Bell and meeting roaming
- Rest roaming
- Baby roaming

## Workstation assignment

Workstations placed by players and workstations generated in village structures are assigned to the nearest eligible unemployed villager within 48 blocks. Babies and nitwits cannot take jobs. If a closer eligible villager should own a station, a novice with no XP can be released from that claim so the closer villager can take it.

## Inspection and schedule

Look at a villager and inspect:

- Profession and career level
- Experience points
- Baby or adult status
- Assigned workstation, bed, and meeting bell coordinates
- Current AI activity, such as WORK, MEET, REST, or IDLE
- Current walking target and distance
- Active villager AI mode

Open the overlay with `/evv gui` or by sneak-right-clicking a villager. `/evv calendar` shows the daily schedule, current world time, day count, and mod settings.

## Commands

`/evv`, `/villagerstats`, and `/villagerStats` are equivalent.

| Command | Result |
| --- | --- |
| `/evv` | Inspect the targeted villager, or show the daily schedule if none is found. |
| `/evv status` | Show targeted villager information. Falls back to a nearby villager within 16 blocks. |
| `/evv calendar` | Show the daily schedule and current mod settings. |
| `/evv gui` | Open the vanilla dialog overlay for the looked-at villager, or the schedule if none is in view. |
| `/evv toggle-roam` | Toggle No-Roam AI. Requires operator permission level 2. |

## Configuration

The mod writes `config/villagerai.json` on first start. All options default to `true`. Missing keys keep those defaults.

```json
{
  "disableRoaming": true,
  "disableWorkRoaming": true,
  "disableBellRoaming": true,
  "disableRestRoaming": true,
  "disableBabyRoaming": true,
  "assignNearestVillager": true
}
```

`/evv toggle-roam` updates `disableRoaming` immediately and refreshes loaded villagers. Other config edits take effect after a server or world restart.

## Compatibility

| | |
| --- | --- |
| Minecraft | 26.4.x |
| Loader | Fabric |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | Required on the server |
| Java | 25 or newer |
| Environment | Server |
| Clients | Vanilla clients supported |
| Mod ID | `villagerai` |
| File | `easy-vanilla-villagers-1.0.0.jar` |
| License | MIT |

## Installation

1. Install Minecraft 26.4.1.
2. Install Fabric Loader 0.20.1 or newer.
3. Place Fabric API 0.170.1+26.4.1 or a compatible 26.4.x build in `mods/`.
4. Place `easy-vanilla-villagers-1.0.0.jar` in `mods/`.
5. Start the server or world once to generate `config/villagerai.json`.

Players can connect with a vanilla client. They install Easy Vanilla Villagers only if they host the world themselves.

## Upgrade notes

This release targets Minecraft 26.4.x on Fabric and replaces the earlier 26.3 Villager AI jar. Worlds using the old client overlay should use `/evv`, `/evv gui`, or sneak-right-click for inspection. The config file path remains `config/villagerai.json`.

Full history is in [CHANGELOG.md](CHANGELOG.md).
