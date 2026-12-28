# Easy Vanilla Villagers 1.0.0

Smarter villager AI and behavior for Minecraft 26.4.x.

Easy Vanilla Villagers 1.0.0 is the first Fabric release of this mod for Minecraft 26.4.1. Villagers stay near their homes and jobs, nearby unemployed villagers claim available workstations, and players can inspect villager details in-game.

The mod runs in solo worlds, LAN worlds, and dedicated servers. Solo play needs the mod in the local instance. Dedicated servers can run it while vanilla clients join. A local install also appears in Mod Menu.

## Highlights

- No-Roam AI keeps villagers from wandering away while work, sleep, and bell meetings stay intact.
- Newly available workstations go to the nearest eligible unemployed villager.
- Inspection works through chat, commands, sneak-right-click, and a vanilla dialog overlay.
- Operators can toggle No-Roam AI without restarting the world.
- Solo worlds, LAN worlds, and dedicated servers are supported.
- Solo play loads the mod from the local instance.
- Local installs appear in Mod Menu and can edit solo-world and LAN-world config there.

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

If the mod is installed on the client with Mod Menu, open Easy Vanilla Villagers from the mods list to change these options. Saving applies them to a local singleplayer or LAN world. Dedicated servers keep using the server config file.

## Compatibility

| | |
| --- | --- |
| Minecraft | 26.4.x |
| Loader | Fabric |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | Required wherever the mod is installed |
| Java | 25 or newer |
| Environment | Client and server |
| Solo worlds | Supported; install the mod in the local instance |
| LAN worlds | Supported |
| Dedicated servers | Supported |
| Clients | Vanilla clients can join a dedicated server; solo play needs the local install |
| Mod ID | `villagerai` |
| File | `easy-vanilla-villagers-1.0.0.jar` |
| License | MIT |

## Installation

### Solo worlds

1. Install Minecraft 26.4.1.
2. Install Fabric Loader 0.20.1 or newer.
3. Place Fabric API 0.170.1+26.4.1 or a compatible 26.4.x build in the instance `mods/` folder.
4. Place `easy-vanilla-villagers-1.0.0.jar` in that same `mods/` folder.
5. Launch the game and open a singleplayer world.

### Dedicated server or LAN host

Install Fabric Loader, Fabric API, and this mod on the host. Players can connect with a vanilla client. They install Easy Vanilla Villagers when they host a solo or LAN world, or when they want the Mod Menu config screen.

## Upgrade notes

This release targets Minecraft 26.4.x on Fabric and replaces the earlier 26.3 Villager AI jar. Worlds using the old client overlay should use `/evv`, `/evv gui`, or sneak-right-click for inspection. The config file path remains `config/villagerai.json`.

Full history is in [CHANGELOG.md](CHANGELOG.md).
