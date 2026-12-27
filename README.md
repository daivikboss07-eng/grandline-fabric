# GrandLine Adventures (Fabric 1.21.11)

An original One Piece-inspired Fabric mod project for **Minecraft 1.21.11** (official Mojang mappings, Java 21, Fabric Loader 0.18.2, Fabric API 0.141.7+1.21.11).

> Built from scratch with original code and procedural pixel-art icons—no proprietary assets or code from other mods are included.

## Features
- **4 Devil Fruits** (with water/Seastone weakness when submerged):
  - **Flare-Flare Fruit** — *Fire Fist*, *Flame Pillar*, *Flare Dash*
  - **Stretch-Stretch Fruit** — *Rubber Pistol*, *Rocket Launch*, *Gatling Flurry*
  - **Tremor-Tremor Fruit** — *Shockwave Punch*, *Sea Quake*, *Air Crack*
  - **Frost-Frost Fruit** — *Ice Saber*, *Glacier Path*, *Frost Nova*
- **Sea-Prism Elixir** — clears your current Devil Fruit power
- **Haki System** — Armament (`H`), Observation (`J`), and Supreme King burst (`G`)
- **2 Signature Blades** — Sea-King Cutlass & Admiral's Saber (right-click energy slash)
- **Belly & Bounty Progression** — earn Belly & Bounty on kills, or deposit Belly Coins
- **Factions** — Pirate, Marine, Bounty Hunter, Civilian
- **Client HUD Overlay** — displays Devil Fruit, active technique, cooldown, energy bar, Belly, Bounty, and Haki badges
- **Commands**:
  - `/grandline status`
  - `/grandline faction <pirate|marine|bounty_hunter|civilian>`
  - `/grandline fruit <flame|rubber|quake|ice|none>` (OP level 2)
  - `/grandline belly add <amount>` (OP level 2)
  - `/grandline bounty add <amount>` (OP level 2)

## Keybinds
| Key | Action |
|-----|--------|
| `Z` | Use selected technique |
| `R` | Cycle Devil Fruit / combat technique |
| `H` | Toggle Armament Haki |
| `J` | Toggle Observation Haki |
| `G` | Trigger Supreme King Haki |

## How to Build the `.jar`
1. Install **JDK 21** and extract this zip folder.
2. Open the folder in **IntelliJ IDEA** (recommended) or run Gradle locally in the project directory:
   - If you have Gradle 9+ installed: `gradle build`
   - Or run `gradle wrapper` once to generate `gradlew`/`gradlew.bat`, then `./gradlew build`.
3. Your compiled mod jar will appear in `build/libs/grandline-fabric-1.0.0.jar`.
4. Drop it into your Minecraft `mods/` folder alongside **Fabric Loader 0.18.1+** and **Fabric API 0.141.7+1.21.11**.
