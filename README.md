# Easy Vanilla Villagers

Smarter villager AI and behavior for Minecraft solo worlds, LAN worlds, and dedicated servers.

Easy Vanilla Villagers improves vanilla villager AI, movement, and workstation management. Villagers stay near their homes and jobs, nearby unemployed villagers claim available workstations, and players can inspect villager details in-game.

This mod runs in solo worlds. Install it in the local Fabric instance, then open a singleplayer world. The same jar also runs on LAN hosts and dedicated servers. Vanilla clients can join a server that has the mod. A local client install is required for solo play, and it also adds Mod Menu listing plus a config screen.

Village management stays predictable: villagers keep working, sleeping, and meeting at the bell, while aimless wandering and distant job claims are brought under control.

## Features

### Smart Villager AI: No-Roaming Behavior

- Stops villagers from aimlessly wandering away from their village.
- Keeps villagers near assigned workstations and homes.
- Preserves essential vanilla routines, including working, sleeping, and meeting at the village bell.
- Lets operators toggle No-Roam AI without restarting the world.
- Reduces villagers getting lost in caves, ravines, and other dangerous areas.

When No-Roam is enabled, idle, work, meet, rest, and baby play routines drop the wander behaviors that send villagers away. Panic, raid, and hide behavior stay vanilla, so villagers can still flee danger.

Each activity can be tuned separately in the config:

- Idle roaming
- Work roaming
- Bell / meeting roaming
- Rest roaming
- Baby roaming

### Intelligent Villager Workstation Assignment

- Assigns newly available workstations to the nearest eligible unemployed villager.
- Covers workstations placed by players and workstations generated in village structures.
- Stops distant villagers from claiming nearby job sites.
- Makes professions and village job management more predictable.

Assignment scans within 48 blocks. Babies and nitwits cannot take jobs. If a nearer eligible villager should own a station, a novice with no XP can be released from that claim so the closer villager can take it.

### Villager Information and AI Inspection

Inspect villagers in real time with chat output or a vanilla dialog overlay. Solo worlds use the local install. Players joining a dedicated server can use these views without installing the mod.

When looking at a villager, you can see:

- Profession and career level
- Experience points (XP)
- Baby or adult status
- Assigned workstation coordinates
- Assigned bed and village meeting bell coordinates
- Current AI activity, such as WORK, MEET, REST, or IDLE
- Current walking target and distance
- Active villager AI mode

Open the overlay by sneak-right-clicking a villager, or by running `/evv gui` while looking at one.

### Villager Daily Schedule

View how vanilla villagers organize their day:

- Morning and leisure activities
- Working hours and workstation restocking
- Village meeting and gossip time
- Evening activities
- Sleeping and resting schedules
- Current Minecraft world time and day count

Adult schedule:

| Time | Ticks | Activity |
| --- | --- | --- |
| 06:00 - 08:00 | 10 - 2000 | IDLE: wake up and morning leisure |
| 08:00 - 15:00 | 2000 - 9000 | WORK: working at the workstation |
| 15:00 - 17:00 | 9000 - 11000 | MEET: gathering at the village bell |
| 17:00 - 18:00 | 11000 - 12000 | IDLE: evening leisure |
| 18:00 - 06:00 | 12000 - 24000 | REST: sleeping in bed |

Baby villagers use the vanilla baby schedule, including PLAY periods.

### Configurable Villager Behavior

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

| Key | Effect when `true` |
| --- | --- |
| `disableRoaming` | Master switch for No-Roam AI. When `false`, villagers use vanilla wandering. |
| `disableWorkRoaming` | Removes extra wandering during WORK. Requires `disableRoaming`. |
| `disableBellRoaming` | Removes extra wandering during MEET. Requires `disableRoaming`. |
| `disableRestRoaming` | Removes extra wandering during REST. Requires `disableRoaming`. |
| `disableBabyRoaming` | Removes extra wandering during baby PLAY. Requires `disableRoaming`. |
| `assignNearestVillager` | Nearest eligible villager claims job sites on place, world generation, and job search. |

Edit the file, then restart the server or world to load most changes. `/evv toggle-roam` updates `disableRoaming` immediately and refreshes loaded villagers.

If this mod is installed on the client, Mod Menu lists Easy Vanilla Villagers and opens a config screen for the same options. Saving from Mod Menu writes `config/villagerai.json` and applies the new settings to a local singleplayer or LAN world. Dedicated servers keep using the server config file. Mod Menu is optional.

### Solo Worlds, LAN, and Dedicated Servers

- Solo worlds are supported. Put the mod in the local instance `mods` folder and open a singleplayer world.
- LAN worlds and dedicated servers are supported with the same jar.
- Villager AI and workstation assignment run on the world host: the integrated server in solo play, or the dedicated server in multiplayer.
- Vanilla clients can join a dedicated server with nothing installed.
- In solo play, the local install is what loads the mod. That install also appears in Mod Menu and can be configured there.
- Inspection uses chat and vanilla dialogs, so joining players do not need a client overlay mod.
- Fabric API is required wherever the mod is installed.

## Commands

`/evv`, `/villagerstats`, and `/villagerStats` are equivalent.

| Command | Result |
| --- | --- |
| `/evv` | Inspect the targeted villager, or show the daily schedule if none is found. |
| `/evv status` | Show targeted villager information. Falls back to a nearby villager within 16 blocks. |
| `/evv calendar` | Show the daily schedule and current mod settings. |
| `/evv gui` | Open the vanilla dialog overlay for the looked-at villager, or the schedule if none is in view. |
| `/evv toggle-roam` | Toggle No-Roam AI. Requires operator permission level 2. |

Targeting uses the villager in the crosshair within 12 blocks. Status lookup can also use the nearest villager within 16 blocks.

Sneak-right-click a villager to open that villager's stats dialog.

## Installation

### Solo worlds

1. Install Minecraft 26.4.1.
2. Install Fabric Loader 0.20.1 or newer.
3. Place Fabric API 0.170.1+26.4.1 or a compatible 26.4.x build in the instance `mods/` folder.
4. Place `easy-vanilla-villagers-1.0.0.jar` in that same `mods/` folder.
5. Launch the game and open a singleplayer world. The first start generates `config/villagerai.json`.

Solo play uses the integrated server inside the client. The mod must be installed locally for a solo world to load it.

If Mod Menu is also installed, Easy Vanilla Villagers appears in the mods list with a config button. Use that screen to change solo-world settings without editing the JSON file by hand.

### Dedicated server or LAN host

1. Install Minecraft 26.4.1.
2. Install Fabric Loader 0.20.1 or newer.
3. Place Fabric API 0.170.1+26.4.1 or a compatible 26.4.x build in `mods/`.
4. Place `easy-vanilla-villagers-1.0.0.jar` in `mods/`.
5. Start the server once to generate `config/villagerai.json`.

Players can connect with a vanilla client or any client that can join the Fabric server. They do not need Easy Vanilla Villagers.

## Compatibility

| | |
| --- | --- |
| Minecraft | 26.4.x (`~26.4`) |
| Loader | Fabric |
| Fabric Loader | 0.20.1+ |
| Fabric API | Required wherever the mod is installed |
| Java | 25+ |
| Environment | Client and server |
| Solo worlds | Supported; install the mod in the local instance |
| LAN worlds | Supported |
| Dedicated servers | Supported |
| Clients | Vanilla clients can join a dedicated server; solo play needs the local install |
| Mod ID | `villagerai` |
| Version | 1.0.0 |
| License | MIT |

## Building from source

Requirements: JDK 25.

```bat
gradlew.bat build
```

The mod JAR is written to `build/libs/easy-vanilla-villagers-1.0.0.jar`.

To launch a local client for solo-world testing:

```bat
gradlew.bat runClient
```

To launch a local dedicated server for testing:

```bat
gradlew.bat runServer
```

## Why Easy Vanilla Villagers?

Trading halls, survival villages, profession setups, and large village builds all depend on villagers staying where they belong and taking the jobs next to them. Easy Vanilla Villagers keeps vanilla routines intact while making movement, job claims, and villager status easier to manage and inspect.

## Changelog

Release history is in [CHANGELOG.md](CHANGELOG.md). The 1.0.0 notes are in [RELEASE_NOTES.md](RELEASE_NOTES.md).

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
