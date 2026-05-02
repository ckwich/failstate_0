# Failstate 0 Core Identity And Gameplay Pillars

Date: 2026-04-29
Status: Approved design direction
Scope: Design only. No implementation changes.

## Summary

Failstate 0 is a turn-based extraction roguelike prequel to Failstate. It uses the Shattered Pixel Dungeon codebase as a starting point, but its identity is extraction-first and buildcraft-rich rather than a fantasy dungeon descent.

The player selects a named operator/class, chooses a base-built gear loadout, deploys into a large sector-based hostile site, searches under turn pressure, mutates weapons with temporary run mods, banks limited loot through risky capsules, and decides when to extract before the alert/swarm state overtakes the mission.

The game should teach the world and systems that lead into the larger Failstate project, but the primary appeal is the gameplay loop: looting, pressure, build evolution, tactical positioning, and the greed/fear decision of whether to keep pushing.

## Core Pillars

1. Extraction pressure is the center.
   Every mission should repeatedly ask whether the player should keep searching, detour for a reward, bank loot, or leave.

2. Turns make looting dangerous.
   Searching lockers, cutting crates, scanning desks, revealing items, installing run mods, reloading, hacking, launching capsules, and placing defenses all consume turn ticks.

3. Build identity has three layers.
   Operators define the tactical bias, permanent gear crafting defines the build lane, and temporary run mods create the current run's chaos.

4. The station is the long-term character sheet.
   The abandoned space station supplies base building, unlocks, crafting, resource sinks, keystone projects, and narrative context.

5. Combat is turn-based tactical survivor combat.
   Failstate 0 should lean into ranged combat, manual and automatic weapon behavior, cooldowns, reloads, line-of-fire, deployables, turrets, temporary walls, mines, decoys, and swarm control.

6. Narrative supports mechanics.
   Operators and station sectors can have backstory, logs, and short assessment dialogue, but the design should avoid turning the game into a lore delivery vehicle before the loop is excellent.

## Design Spine

```mermaid
flowchart TD
    Station["Abandoned Space Station"] --> Loadout["Choose Operator And Loadout"]
    Loadout --> Mission["Deploy To Sector-Based Mission Site"]
    Mission --> Search["Search Lootable Objects"]
    Search --> Pressure["Alert And Swarm Escalation"]
    Search --> Mods["Temporary Weapon Mod Mutations"]
    Search --> Loot["Unsecured Loot"]
    Loot --> Capsule["Optional Capsule Banking"]
    Loot --> Extract["Extract"]
    Capsule --> Station
    Extract --> Station
    Pressure --> Combat["Tactical Survivor Combat"]
    Combat --> Search
    Station --> Projects["Base Projects And Keystone Unlocks"]
    Projects --> MissionPool["Expanded Mission Pool"]
    MissionPool --> Mission
```

## Standard Run Loop

A run begins at the station:

1. Pick a named operator/class.
2. Choose a gear loadout from available crafted and discovered equipment.
3. Select a mission site or operation type.
4. Deploy into a large sector-based map.
5. Explore the critical route and optional branches.
6. Spend turns to search, reveal loot, fight, reload, hack, craft, install temporary mods, and place defenses.
7. Manage the alert/swarm meter.
8. Bank select loot through fixed or deployable capsules when worth the risk.
9. Extract with the remaining loot, or fail and lose unsecured mission gains.
10. Return to the station to spend resources, advance projects, craft gear, and unlock new options.

The run should not feel like a straight 25-floor descent. It should feel like one operation site with sectors, objectives, branches, pressure, and extraction choices.

## Opening Arc And Starfighter Gate

The player begins in a damaged escape pod and navigates to an airlock on the derelict station. This opening sequence is the controlled tutorial space. It should teach movement, active weapon use, passive weapon ticks, early enemies, basic loot search, the first temporary weapon mod, the first passive skill point, abilities, and gear slots in small playable beats.

The tutorial ends when the player secures a foothold room on the station. This room becomes the first base space: partially powered, barely safe, and full of damaged systems that need extracted resources before they can be repaired. It should include a station map that shows inaccessible sectors so the player can see the shape of future base progression.

A short narrative scene should then identify the station's immediate needs rather than opening the full extraction game all at once. The early game should briefly create the illusion that Failstate 0 is a station-base survival and repair game. The player clears nearby sectors, restores starter services, and learns to think of the station as the long-term progression board before the scope expands.

External missions should only become possible after one tutorial mission plus three internal station-sector clears:

1. Escape Pod To Foothold
   The tutorial path from damaged pod to station airlock, ending with the first safe room, basic project board, and sector map.

2. Life Support / Hab
   The first internal station clear. The player restores breathable, stable station infrastructure, learns base repair, broad resource collection, and the value of choosing runs around station needs. This should reinforce the base-builder illusion.

3. Armory
   The second internal station clear. The player opens the Armory, making loadout identity, ammo handling, weapon swapping, and weapon-focused upgrades available before the broader extraction game begins.

4. Hangar / Starfighter Nav
   The first major keystone operation. The player fights through a more dangerous alien-infested station route to the Hangar, reaches the docked starfighter, discovers that the ship's `Nav Module` is missing, opens a new branch to recover it, installs it in the ship, and brings the navigation/scanning system online.

Once the Hangar / Starfighter Nav service is recovered, the game opens into the broader extraction loop with external mission options, random run choices, and targeted resource farming.

## Station And Base Progression

The base is a small abandoned space station. The tutorial starts with reaching the station from the escape pod, clearing the first viable foothold room, restoring enough essential systems to survive, and establishing the station as home.

The station is both the meta-progression board and the long-term fiction anchor. Repaired sectors can include command, fabrication, armory, medbay, comms, hangar, research, containment, reactor, habitation, hydroponics, and black-box archive.

The Armory should be an early internal station clear rather than a keystone service. It should unlock before external missions so loadout identity, ammo handling, weapon swapping, and weapon-focused upgrades are available for the main loop. The Fabricator Bay remains the real crafting keystone.

Base projects come in three categories:

1. Basic projects
   Spend extracted resources to restore services, unlock crafting options, improve station functions, or add modest power.

2. Timed projects
   Spend resources and complete after a number of run attempts, so the station feels active while the player keeps operating.

3. Keystone projects
   Reveal special missions, objectives, resources, or operation types. Completing the keystone objective permanently expands the mission pool, crafting economy, enemy ecology, operator/loadout options, or station capabilities.

Not every station upgrade should require hand-authored special content. Keystone projects are the exception used for major progression gates.

Short station assessment logs or dialogue snippets should appear when clearing or restoring sectors. These should be compact, flavorful, and tied to mechanical needs or unlocks.

### Station Resource Economy Direction

The station economy should use a hybrid salvage-processing model. Missions should produce physical salvage items first; the station should turn those items into broad resources, direct project progress, analysis results, or stored future utility after extraction.

The first pass should bias toward a small set of broad processed resource families. Mission sites, sectors, and lootable object types should clearly signal what kinds of salvage they tend to provide. A run can advertise a dominant salvage package, while individual lootables stay readable: crates and machinery skew industrial, terminals and servers skew data/electronics, med and lab spaces skew biomed/research salvage, and reactor or power spaces skew energy components.

Keystone projects can introduce specialist resources when the new resource unlocks meaningful gameplay or a new mission type. Routine station repairs should usually draw from the broad families instead of inventing a bespoke currency for every subsystem.

Field loot should have size, value, tags, condition, and processing options. At base, extracted salvage can usually be installed into a matching project, dismantled into broad resources, analyzed for data or blueprints, stored for later, or reserved for crafting. A bulky `O2 Scrubber Cartridge` should feel different from a pocketable `Cracked Terminal Board` because it consumes inventory or capsule space, creates a stronger greed decision, and can solve different station problems.

Failstate 0 should not use cash as a default economy layer. The lost-in-space fantasy works better if early station decisions are about survival logistics: what to install, what to break down, what to analyze, what to hoard, and what to risk carrying home. If the player later needs a resource-balancing relief valve, it should be a crafted or unlocked `Market Beacon` / trade beacon that calls a passing trade ship for barter. That trade event should require station infrastructure such as Hangar or Comms, cost power or signal resources, create risk or time pressure, and swap excess salvage/resources for needed salvage/resources rather than introducing normal shopping.

Resource friction should come from run choice, route risk, alert pressure, item size, capsule decisions, processing choices, and extraction timing, not from a long list of nearly identical currencies.

### First Station Resource Families

The first station economy should start with seven broad processed resource families. They should be mechanically distinct, readable through loot placement, and broad enough that individual loot objects do not need their own bespoke currencies. The player normally finds named salvage items in the field; these families describe the station-side output, project need, or analysis result.

1. Scrap Alloy
   Structural metal, casing, plating, rails, brackets, sealed panels, and general repair mass. It is the base construction material for doors, bulkheads, benches, weapon frames, turret mounts, and station reinforcement.

2. Circuitry
   Control boards, sensor packs, wiring, actuators, terminal guts, drone parts, targeting parts, and damaged electronics. It is the main logic/control resource for station systems, weapon upgrades, scanners, turrets, and automation.

3. Power Cells
   Batteries, capacitors, fuel cells, emergency generators, charge packs, and power regulators. It gates active systems, timed projects, high-output gear, doors, lighting, life-support systems, and ship/station power routing.

4. Biomed Supplies
   Filters, sealants, oxygen scrubbers, sterile packs, med compounds, nutrient gel, and viable hydroponic materials. It supports Life Support, Hab, Medbay, wound recovery, survival consumables, and later biological crafting.

5. Data Cores
   Firmware keys, nav fragments, local maps, encrypted logs, schematic data, access records, and machine profiles. It unlocks scans, blueprints, route previews, passive-tree expansion hooks, and research/crafting knowledge rather than raw construction.

6. Tactical Materiel
   Ammunition packs, weapon parts, pressure canisters, grenades, armor plates, trigger assemblies, sights, and combat harness pieces. It supports Armory work, ammo reserves, weapon maintenance, weapon-family unlocks, and combat deployables.

7. Xeno Samples
   Alien tissue, chitin, venom sacs, fungal mass, neural residue, and quarantine samples. This should be rare and dangerous in the opening arc. It becomes a real economy pillar only after Containment / Xenobiology or Research Lab systems can do something meaningful with it.

The opening arc should emphasize salvage that processes into Scrap Alloy, Circuitry, Power Cells, Biomed Supplies, and Tactical Materiel. Data Cores appear lightly through terminals, access records, and the Hangar/Nav objective. Xeno Samples can appear as risky optional loot or narrative texture, but they should not become a required early repair currency.

### First Station Sector Model

The station board should reveal function before full complexity. Early sectors teach that every repaired room changes the next run, while later sectors show that some services need named recovery components and special missions.

| Sector/System | Progression role | Primary resource needs | Completion type | First unlocks |
| --- | --- | --- | --- | --- |
| Escape Pod / Airlock | Tutorial start and entry path | None as station costs | Tutorial mission | Movement, basic combat, manual pulse rifle, first loot search, shoulder turret pickup, first temporary weapon mod, first passive point |
| Foothold / Command Nook | First safe base room | Scrap Alloy, Circuitry, Power Cells | Tutorial reward plus basic repairs | Stash, project board, sector map, emergency lights, damaged system readouts, first repair choices |
| Life Support / Hab | First internal clear | Biomed Supplies, Power Cells, Circuitry, Scrap Alloy | Early internal clear plus basic/timed repairs | Breathable/stable station area, bunks, safer recovery fiction, first timed repair, broader resource-needs tutorial |
| Armory | Second internal clear | Tactical Materiel, Scrap Alloy, Circuitry, Power Cells | Early internal clear plus basic repairs | Loadout editing, ammo reserve, weapon swapping, weapon maintenance, weapon-focused upgrade hooks |
| Hangar / Starfighter Nav | First keystone and external-loop gate | `Nav Module`, Power Cells, Circuitry, Scrap Alloy, Data Cores | Keystone recovery mission | External mission list, random mission choices, targeted resource farming, starfighter navigation/scanning fiction |
| Fabricator Bay | First crafting keystone after the loop opens | `Fabricator Matrix`, Scrap Alloy, Circuitry, Power Cells, Data Cores | Keystone recovery mission | Weapon chassis crafting, station parts, deployables, first durable gear-crafting decisions |
| Comms / Scanner Array | Early targeting keystone | `Signal Lens` or `Scanner Mast`, Circuitry, Data Cores, Power Cells | Keystone recovery mission | Mission previews, resource-targeted scanning, special-site leads, better routing information |
| Medbay / Autodoc | Midgame survival service | `Autodoc Core`, Biomed Supplies, Circuitry, Power Cells | Keystone recovery mission | Faster wound recovery, injury treatment, medical consumables, recovery-focused projects |
| Reactor / Power Grid | Midgame station-capacity service | `Reactor Regulator`, Power Cells, Scrap Alloy, Circuitry | Keystone recovery mission | More simultaneous active sectors, high-power projects, project queue expansion, stronger station infrastructure |
| Research Lab | Midgame buildcraft knowledge service | `Analysis Mainframe`, Data Cores, Circuitry, Biomed Supplies, Xeno Samples | Keystone recovery mission | Blueprint analysis, mod compatibility research, damage-type conversion work, advanced crafting decisions |
| Capsule Launch System | Midgame extraction-security service | `Launch Spool` or `Beacon Uplink`, Scrap Alloy, Power Cells, Circuitry, Data Cores | Keystone recovery mission | Crafted deployable capsules, capsule upgrades, better loot lock-in options |
| Black-Box Archive | Late or expansion-facing progression/lore service | `Archive Kernel`, Data Cores, Power Cells, Circuitry | Keystone recovery mission | Expanded passive-tree paths, subclass leads, station history, old-world logs |
| Containment / Xenobiology | Late or expansion-facing weird-science service | `Containment Vessel`, Xeno Samples, Biomed Supplies, Circuitry, Power Cells | Keystone recovery mission | Mutagens, alien-material crafting, Bioticist/Psion-adjacent systems, alien-risk upgrades |

The first four playable station beats should stay deliberately legible:

1. Foothold asks for small amounts of Scrap Alloy, Circuitry, and Power Cells so the player sees damaged systems turn into base functions.
2. Life Support / Hab makes Biomed Supplies matter and introduces the idea that some repairs can take one or more runs to finish.
3. Armory makes Tactical Materiel matter and turns the Marine's combat kit into a managed loadout instead of fixed tutorial equipment.
4. Hangar / Starfighter Nav introduces the first named recovery component, `Nav Module`, and proves that keystone missions permanently expand the run menu.

Opening resources should be paid into projects, not carried as detailed stacks the player manually sorts during a run. Field loot should remain flavorful and specific; extracted salvage should usually be processed at the base into broad station resources, direct project installation, analysis output, or storage.

### Keystone Services And Recovery Components

Keystone services should unlock major station capabilities and should require a unique recovery component gathered from a special mission tied to that service. Broad resources repair, upgrade, and maintain services; unique recovery components prove the player completed the keystone operation.

Each keystone service should require one unique mission component plus normal repair resources. For example, restoring the Medbay/Autodoc might require `Autodoc Core` plus broad medical, industrial, electronics, or power resources. The unique component should be a named objective item, not a generic stackable material.

The current keystone service set is:

1. Hangar / Starfighter Nav
   Unlocks external mission selection, random run options, and broader resource farming. Special mission component: `Nav Module`, recovered from the newly opened avionics branch of the docked starfighter mission.

2. Fabricator Bay
   Unlocks real gear crafting, weapon chassis crafting, deployables, and station parts. Special mission component: `Fabricator Matrix`, recovered from an industrial or maintenance sector.

3. Comms / Scanner Array
   Unlocks resource-targeted mission scanning, mission previews, special-site discovery, and keystone leads. Special mission component: `Signal Lens` or `Scanner Mast`, recovered from a comms exterior, antenna, or signal-control mission.

4. Reactor / Power Grid
   Unlocks more active station sectors, timed projects, high-power upgrades, and station capacity. Special mission component: `Reactor Regulator`, recovered from a hazardous reactor annex.

5. Medbay / Autodoc
   Unlocks faster wound recovery, injury treatment, recovery consumables, and medical project support. Special mission component: `Autodoc Core`, recovered from a sealed medical bay.

6. Research Lab
   Unlocks blueprint analysis, mod compatibility research, damage-type conversions, and advanced crafting decisions. Special mission component: `Analysis Mainframe`, recovered from a lab or server sector.

7. Capsule Launch System
   Unlocks crafted deployable capsules and capsule upgrades. Special mission component: `Launch Spool` or `Beacon Uplink`, recovered from cargo, escape, or emergency launch systems.

8. Black-Box Archive
   Unlocks expanded passive-tree paths, subclass branches, station history, and old-world logs. Special mission component: `Archive Kernel`, recovered from a corrupted data vault.

9. Containment / Xenobiology
   Unlocks mutagens, alien-material crafting, Bioticist/Psion-adjacent systems, and alien-risk upgrades. Special mission component: `Containment Vessel`, recovered from a quarantine or infestation mission.

Progression should treat Hangar / Starfighter Nav, Fabricator Bay, and Comms / Scanner Array as early keystone services because they make the core loop work: choose runs, craft gear, and farm toward specific needs.

Reactor / Power Grid, Medbay / Autodoc, Capsule Launch System, and Research Lab should be midgame keystone services. They deepen survival, buildcraft, extraction decisions, and station power.

Black-Box Archive and Containment / Xenobiology should be late or expansion-facing keystone services. They can unlock deeper passive-tree branches, subclasses, weird science, mutagens, and heavier narrative hooks after the core loop is proven.

## Operators And Class Structure

Operators replace generic fantasy classes. Each operator is a named character/archetype with a lightweight backstory, a strong tactical identity, a primary progression tree, and subclass/specialization branches.

Operators should be selected first. Gear loadouts come afterward and can change as new weapon types and equipment are crafted or discovered.

Class design should start from clear archetypes and strong verbs, not from clever hybrid concepts. Names and backstory come after the mechanical class identity is readable. The current long-term archetype set is:

1. Marine: tactical weapons expert; ammo, overwatch, suppression.
2. Engineer: gear/crafting specialist; turrets, drones, mod bonuses.
3. Ghost: stealth infiltrator; cloak, backstab, hacking, traps.
4. Bioticist: body-mod survivalist; mutagens, regen, toxins, adaptation.
5. Psion: weird-science caster; telekinesis, fear, mind spikes.
6. Exo-Pilot: heavy suit operator; armor modes, heat, knockback.
7. Drone Shepherd: companion controller; multiple drones, commands, upgrades.

The first operator/class should be Marine. Marine is the tutorial baseline because tactical weapon use, ammo, overwatch, suppression, reload pressure, and positioning teach the combat language before the player is asked to manage more unusual mechanics. Engineer is a strong candidate for the first major unlock because it introduces the crafting/deployable promise after the baseline loop is understood.

Marine's first-slice starter weapons should be a manual pulse rifle and an automatic shoulder-mounted turret. The pulse rifle teaches aimed shots, ammo, reloads, suppression, and overwatch. The shoulder turret teaches passive weapon ticks without introducing companion-control behavior. The turret should be found in the first room as part of the looting tutorial so the player learns that searching world objects can directly change their build.

Drones should not be starter equipment. They should remain special gear with real companion behavior, commands, upgrades, and class identity hooks instead of being treated as a generic passive weapon.

Marine's first active ability should be Overwatch. Overwatch spends a turn to mark a cone, line, or arc. Until the Marine's next turn, the pulse rifle fires a free extra reaction shot at the first enemy that enters or acts inside that zone. This must not replace, consume, or automate the Marine's next targeted attack; it is an additional reaction attack layered on top of normal manual firing.

Marine's first passive-tree theme should be Fire Discipline. Fire Discipline emphasizes ammo efficiency, reload tempo, Overwatch improvements, suppression bonuses, and pulse-rifle control. It should make the Marine feel more precise and tactically prepared without drifting into exotic mechanics before the combat baseline is established.

Each operator defines:

1. Starting tactical bias, such as precision, drones, suppression, hacking, mobility, structures, sustain, salvage, stealth, or alert control.
2. A permanent primary tree that supports the operator's core playstyle.
3. Subclass or specialization branches that unlock later through station progression, keystone milestones, or run achievements.
4. Loadout permissions or affinities for weapon families, armor rigs, gadgets, deployables, or crafted gear.
5. In-run mod synergies that make the operator exploit certain temporary mutations especially well.

Operator trees should be larger and more permanent than Shattered Pixel Dungeon's current per-run talent rows. The target is an ARPG-style passive tree that is deep enough to support defined paths, lockouts, and playstyle commitments, but not intimidating like a giant passive galaxy.

Permanent operator trees should include:

1. Early identity nodes.
2. Branch paths for distinct playstyles.
3. Choice or lockout nodes where one route closes another.
4. Gear synergy nodes that deepen weapon chassis choices.
5. Utility and survival nodes affecting looting, capsules, stealth, alert control, deployables, extraction, or station economy.
6. Subclass branches that unlock later.

Permanent operator progression defines what kind of build the player wants. Temporary run mods define what shape that build takes today.

## Gear, Weapon Crafting, And Run Mods

Gear identity has two layers: permanent base-built gear and temporary run mutations.

### Permanent Base-Built Gear

Weapons and gear are crafted, upgraded, and specialized at the station. A weapon chassis can gain affixes, mod slots, compatibility tags, damage-type conversions, firing-pattern commitments, and behavior-defining upgrades.

Crafting decisions are permanent. Rebuilding in another direction requires crafting or finding a new chassis rather than endlessly respeccing the same perfect item.

Examples:

1. A passive lightning weapon starts with projectile quantity and chain quantity compatibility. A rare multi-affix crafted version might permanently convert damage to fire, cold, or poison, opening different incremental damage mod families.
2. A targeted sniper rifle can be permanently crafted toward a cone pattern for area coverage or a straight-line pattern for increased single-target performance.

### Temporary Run Mutations

During missions, the player finds run-only weapon mods that mutate equipped weapons. These are inspired by survivor-like games and should be immediately exciting.

Possible run mods include projectile count, chain count, ricochet, cone fire, beam splitting, status spread, reload procs, turret link effects, defensive triggers, swarm-clearing pulses, target priority changes, cooldown reductions, and capsule/loot interactions.

Run mods are mostly temporary and are lost at the end of a run or on failure.

### Permanent Loot From Runs

The primary permanent gear reward should usually be blueprints, schematics, chassis frames, rare components, and compatibility data rather than fully evaluated random gear drops.

Random-affix gear drops are undecided and not part of the core pillar. They can be revisited later if the crafting loop needs more surprise.

## Mission Sites, Sectors, And Lootable World Objects

Failstate 0 maps should be mission sites made of sectors. They need room for traversal, detours, containers, defensive play, enemy routing, capsule stations, and optional objectives.

Sites can include offices, labs, maintenance tunnels, cargo bays, habitation blocks, medical decks, reactor annexes, comms rooms, tram depots, hydroponics, security posts, derelict ship interiors, foundries, transit stations, and black-box archives.

Maps should be substantially larger than current Shattered Pixel Dungeon floors. If implemented as one map, a target of roughly four times the current floor footprint is a useful starting point. If implemented as multiple generated levels or chunks, the player-facing fiction should still feel like one operation site.

Each mission should have:

1. A clear critical route from entrance to exfil.
2. Optional branches toward richer loot, capsules, special objectives, locked sectors, elite threats, hidden rooms, or keystone objectives.
3. Deep branches with rare salvage, blueprints, boss-like threats, swarm pressure, and extraction complications.

The world needs many searchable objects that do not exist as primary Shattered mechanics today: lockers, desks, crates, terminals, med cabinets, weapon racks, server stacks, corpse bags, supply bins, collapsed drones, sealed containers, and station machinery.

Searching objects consumes turns and may raise alert depending on the method, object, sector, and operator/gear choices. Search results should usually be physical salvage items with size, tags, condition, and base-processing options rather than direct resource numbers.

## Alert, Swarms, And Mission Variants

The default pressure system is an alert/swarm meter. It rises from turn ticks, loud weapons, forced doors, hacking failures, noisy container searches, capsule launches, enemy calls, alarms, and lingering too long.

As alert rises, missions can change through:

1. More patrols.
2. Larger swarm packs.
3. Tougher enemy variants.
4. Blocked or compromised routes.
5. Ambush spawns.
6. Extraction pressure.
7. Environmental failures.

Players should manage alert through operator talents, stealth actions, hacking, route choice, silent weapons, decoys, jammers, deployables, and leaving earlier.

High-risk/high-reward missions can use adjustable alert thresholds. Special mission variants can bend or replace the default pressure model:

1. Base defense: survive or annihilate invaders.
2. Reactor instability: strict countdown or escalating hazards.
3. Quarantine: contamination pressure.
4. Salvage rush: high loot with fast escalation.
5. Recovery op: secure one bulky objective.
6. Capsule holdout: defend a capsule launch.

### Life Support / Hab Mission Design

The first non-tutorial mission should be `Life Support / Hab`, framed as a controlled systems restart rather than a pure combat clear. The mission teaches that station sectors are not just dungeons: they are damaged facilities that create base unlocks, resource needs, and future project work.

The core objective is to leave the Foothold, push through a sealed but unstable Life Support/Hab sector, reach the scrubber control room, restart the atmosphere loop, and extract back to Foothold. Restarting the scrubbers should create a one-time alert bump because pumps, fans, lights, and vents come online. After the restart, the player can leave immediately or risk optional branches for more salvage.

The first proof-of-concept layout can be about the size of a current Shattered map, shaped as a compact loop:

`Foothold Access -> Maintenance Corridor -> Hab Commons -> Filter Bay -> Scrubber Control -> Return Route`

Optional branches should teach the new salvage model:

1. Battery closet
   Contains bulky `Emergency Capacitor` or smaller `Charge Pack Cluster` salvage. These process into Power Cells or install into early power projects.

2. Med lockers
   Contain `Sterile Foam Canister`, `Med-Seal Kit`, `Filter Membrane Pack`, or `Sealed Nutrient Brick` salvage. These process into Biomed Supplies or install into Life Support/Hab projects.

3. Hab bunks
   Contain lower-value mixed salvage such as `Insulated Blanket Roll`, `Personal Tool Pouch`, `Ration Brick`, or `Damaged Locker Panel`. These are low-risk, turn-cost searches that teach small-item extraction value.

4. Utility crawlspace
   Contains `Pipe Coupling Bundle`, `Service Wiring Spool`, `Cracked Terminal Board`, and `Valve Actuator`. It can also unlock a shortcut back toward Foothold if the player spends turns and accepts noise risk.

5. Overgrown hydroponic alcove
   Contains richer Biomed salvage and the first hint of Xeno Samples through optional items like `Resin-Fouled Root Mass` or `Quarantine Sample Vial`. These should be risky, optional, and not required for early projects.

The first alert/swarm pressure rules should be readable and conservative:

1. Turn ticks slowly raise alert.
2. Noisy searches, forced doors, and machinery restarts raise alert faster.
3. Low alert uses small wandering pests and isolated larvae.
4. Medium alert starts vent spawns near searched rooms and behind the player.
5. High alert contests the return route, encouraging pulse-rifle positioning, shoulder-turret value, and Overwatch use.

The enemy and hazard set should support Marine baseline combat:

1. Small fast melee alien
   Teaches spacing, kiting, and why free turret shots matter.

2. Slow corrosive spitter
   Appears near filter tanks or hydroponics. Teaches target priority and manual ranged attacks.

3. Vent crawler pack
   Appears through alert escalation. Teaches that lingering and noisy searching change the map.

4. Steam vent / damaged fan hazard
   Cycles on turn timing or blocks a corridor until the player waits, reroutes, or accepts damage/noise risk.

Success means the scrubber loop is restarted and the player extracts. Life Support/Hab becomes available on the station board, breathable station space expands, and the first timed repair project unlocks.

Partial success means the player extracts with salvage but does not restart the scrubbers. The salvage is kept, but Life Support/Hab remains locked and the mission can be attempted again.

Failure means unsecured loot and temporary run mods are lost. Default injury and recovery rules can apply later when that system exists, but the mission design should already support that future result.

The first timed repair project should be `Stabilize Hab Ring`: a one-run project that uses Biomed Supplies, Power Cells, and Circuitry, with optional direct installation from items like `O2 Scrubber Cartridge`, `Sterile Foam Canister`, or `Emergency Capacitor`. Completing it should make the station feel more habitable and justify the next internal clear toward the Armory.

Station assessment text should be short, functional, and tied to the unlock. Working draft:

> Atmosphere loop is breathing again, barely. Hab seals are torn and the filters are fouled, but this gives us room to sleep without a helmet.

### Armory Mission Design

The second internal mission should be `Armory`, framed as security reclamation rather than a loot-room grab. The mission unlocks loadout identity, but it should also introduce the first real infiltration layer: locked doors, locked containers, access panels, malfunctioning turrets, and quiet-versus-loud route decisions.

The core objective is to leave the stabilized Hab/Foothold, reach the Armory control room, restore local access, recover enough usable weapon systems to make the station service functional, and extract. The player should feel like they are cracking open a damaged security wing, not just clearing another alien nest.

The first proof-of-concept layout can stay about the size of a current Shattered map, shaped as a guarded branch loop:

`Hab Access -> Security Vestibule -> Barracks Lockers -> Firing Lane -> Armory Cage -> Control Room -> Return Route`

Optional branches should teach tactical salvage, access choices, and security pressure:

1. Ammo cage
   Contains bulky `Sealed Ammo Crate`, compact `Magazine Bundle`, `Propellant Canister`, or `Spent Brass Bin`. These process into Tactical Materiel, Scrap Alloy, or ammo-reserve projects. Opening the cage should require an `Access Wafer`, access-panel bypass, noisy breach, or a longer quiet pry.

2. Weapon racks
   Contain `Pulse Emitter Housing`, `Damaged Sidearm Frame`, `Targeting Optic`, `Weapon Harness`, or `Barrel Liner`. Weapon racks should be high-value, turn-expensive searches with noise risk, making the player decide whether the extra salvage is worth the alert spike.

3. Maintenance bench
   Contains `Turret Servo Pack`, `Cleaning Kit`, `Trigger Assembly`, `Capacitor Feed`, or `Armor Plate Offcut`. This branch supports the first weapon-maintenance fiction and can include a locked tool drawer that rewards quiet bypass.

4. Security office
   Contains `Access Wafer`, `Old Patrol Routes`, `Cracked Security Board`, and `Encrypted Duty Log`. This is the best stealth/infiltration branch: it can disable one turret arc, open one locked container without noise, or reveal a safer return route.

5. Breached storage alcove
   Contains richer Tactical Materiel and the first stronger hint that the Hangar route is badly infested. It should be exposed to alien pressure, near a malfunctioning turret lane, and tempting enough that leaving it behind feels like a real choice.

Locks should use a simple first-slice rule set:

1. Quiet bypass costs several turn ticks and can require an `Access Wafer`, tool salvage, or a future hacking/toolkit hook.
2. Forced entry opens immediately or quickly, but creates noise and raises alert.
3. Shooting a lock is allowed for some containers, but it is loud, may damage fragile contents, and can wake nearby enemies.
4. Some doors should be lockable from the player's side, creating temporary control options against pursuing swarms.

Malfunctioning turrets should be environmental security hazards, not companion drones. They should have clear facing lanes or warning states, fire on anything in their arc, and be exploitable by careful movement. The player can avoid them, time their movement, lure aliens through them, shut one down from the security office, or destroy one loudly. This introduces stealth and systems play without turning the Marine into an infiltrator class.

The alert and swarm pressure should build on Life Support / Hab:

1. Turn ticks and searches raise alert slowly.
2. Noisy breaches, gunfire into locks, turret destruction, and rack searches raise alert faster.
3. Low alert uses isolated melee aliens and ambient turret-lane pressure.
4. Medium alert adds vent spawns near searched containers and behind the player.
5. High alert can drop security shutters, activate a return-route turret lane, or spawn a pack near the Armory Cage.

The enemy and hazard set should teach ranged positioning and control:

1. Small fast melee alien
   Pressures the player into using door control, turret lanes, and Overwatch.

2. Armored breach variant
   Appears near the Armory Cage. It is tougher but predictable, encouraging suppression, line control, and manual pulse-rifle focus fire.

3. Corrosive spitter
   Appears near the breached storage alcove. It discourages camping behind one door and makes the optional branch riskier.

4. Damaged sentry node
   Covers a lane, container cluster, or return shortcut. It can help or hurt depending on route choice.

Success means Armory access is restored and the player extracts. The station board unlocks loadout editing, weapon swapping between discovered or crafted weapon families, ammo reserve handling, basic weapon maintenance, and weapon-focused upgrade hooks.

Partial success means the player extracts with salvage but does not restore Armory control. Salvage is kept, but loadout editing and the Armory station service remain locked until the mission objective is completed.

Failure means unsecured loot and temporary run mods are lost. The mission can be attempted again, and the security layout can justify changed turret states or a slightly more dangerous return path if the player made a lot of noise before failing.

The first Armory project should be `Restore Loadout Locker`: a basic project using Tactical Materiel, Scrap Alloy, Circuitry, and optional direct installation from items like `Weapon Harness`, `Cracked Security Board`, or `Access Wafer`. Completing it makes equipment selection feel like a repaired station service instead of a free menu.

Station assessment text should point toward the Hangar as the next major gate. Working draft:

> Armory access is ours. Most of the good stock is wrecked or missing, but the racks, lockers, and ammo press give us enough to choose how we leave the station next time. The Hangar still looks ugly.

### Hangar / Starfighter Nav Mission Design

The third internal mission should be `Hangar / Starfighter Nav`, framed as the first true keystone operation. It should be the moment the opening arc stops pretending to be only a station-repair game and reveals the broader extraction loop.

The mission's key trick is that reaching the starfighter is not enough. The player fights to the ship, powers enough of it to inspect the cockpit, discovers that the `Nav Module` is missing, then has to push through a newly opened branch to recover the module and bring it back. The `Nav Module` is the first special recovery component: it is not a normal processed resource, not salvage to dismantle, and not a generic Data Core. It is a named keystone component that permanently unlocks a new station capability.

The core objective is to leave the repaired Armory/Hab side of the station, fight through the infested Hangar access route, reach the docked starfighter, discover the missing navigation module, recover the `Nav Module` from a newly opened branch, return to the ship, install it, and choose the first external mission lead by desired salvage/resource type.

The first proof-of-concept layout can stay close to current Shattered map size, but should feel more like a two-act operation than a straight clear:

`Armory Gate -> Cargo Tram Hall -> Hangar Overlook -> Docking Gantry -> Starfighter Cockpit -> Avionics Branch -> Nav Module Cache -> Return To Starfighter`

The critical path should be readable:

1. Fight to the Hangar
   The player advances through a more heavily infested route than Life Support or Armory. The level should show that the infestation is concentrated around movement infrastructure: cargo doors, gantries, vents, tram rails, and docking seals.

2. Reach the starfighter
   The ship is visible before it is usable. The player should get the emotional beat of "there it is" before the system denies full access.

3. Discover the missing module
   Interacting with the cockpit or nav cradle should reveal that the navigation system can boot, but the `Nav Module` has been removed or torn out. This should open an otherwise sealed avionics/security branch and raise alert because the ship's diagnostics, lights, and bay systems wake up.

4. Recover the `Nav Module`
   The newly opened branch is a focused recovery route. The module should be bulky or fragile enough to matter, but not so cumbersome that the first keystone becomes inventory management misery.

5. Return and install
   Bringing the module back to the starfighter should create the first real return-leg pressure. The player is carrying the thing that opens the game; swarms should make that feel earned.

6. Choose the first external lead
   Once the module is installed, the starfighter nav/scanner UI should show a small set of destination leads biased toward different broad resource needs. This is the first version of "choose location to get desired resources."

Optional branches should reinforce ship repair and resource targeting:

1. Cargo manifest terminal
   Contains `Dock Manifest Shard`, `Route Cache`, or `Old Transponder Log`. These lightly teach Data Cores and can preview which first external leads skew toward Scrap Alloy, Circuitry, Power Cells, Biomed Supplies, or Tactical Materiel.

2. Fuel service alcove
   Contains `Fuel Cell Rack`, `Power Coupler`, `Coolant Hose`, or `Charge Regulator`. These support Power Cells and ship-repair fiction.

3. EVA locker
   Contains `Sealant Patch Kit`, `Vac Suit Plate`, `Mag Boot Clamp`, or `Emergency Beacon`. These support Scrap Alloy, Biomed Supplies, and later external mission survival hooks.

4. Drone/maintenance bay
   Contains `Servo Armature`, `Docking Clamp Gear`, `Sensor Gimbal`, or `Burnt Control Board`. These support Circuitry and future deployable/crafting hooks without turning drones into starter companions.

5. Infested cargo pocket
   Contains high-value mixed salvage and optional early Xeno Samples. It should sit off the clean route and become much riskier after the cockpit diagnostic wakes the bay.

The `Nav Module` recovery branch should feel like the first special-resource lesson:

1. The module is a unique keystone component, not a stackable resource.
2. It occupies a mission-objective slot or bulky carry state rather than normal salvage space.
3. It cannot be dismantled, traded, or used for another project.
4. It must be returned to the starfighter, not merely extracted to the station stash.
5. If the player extracts after finding the ship but before installing the module, any normal extracted salvage is kept, but the Hangar / Starfighter Nav service remains locked.

The alert and swarm pressure should be the strongest opening-arc escalation:

1. Turn ticks and searches raise alert as before.
2. Opening cargo doors, waking ship diagnostics, forcing hangar shutters, and removing the `Nav Module` raise alert in clear jumps.
3. Low alert uses familiar melee aliens and lane pressure.
4. Medium alert adds vent/cargo-spawn packs and enemies cutting across gantries.
5. High alert should threaten the return to the starfighter with a focused swarm, blocked side passage, or temporary hazard at the docking gantry.

The enemy and hazard set should widen the combat language without overloading the first slice:

1. Small fast melee alien
   Still teaches spacing and shoulder-turret value.

2. Armored breach variant
   Guards the Docking Gantry or Nav Module Cache and rewards manual focus fire.

3. Leaper or pouncer variant
   First appears in the Hangar where long sightlines, railings, and cargo lanes give it readable attack setup. It pressures the player to reposition rather than simply kite backward.

4. Vent crawler pack
   Appears after diagnostics or module removal, making the return leg feel different from the approach.

5. Hangar hazards
   Cargo door crushers, sparking docking clamps, decompression warning tiles, fuel leaks, and broken gantry gaps can shape movement without becoming a full environmental-puzzle mission.

Success means the `Nav Module` is installed in the starfighter and the player extracts or completes the mission from the ship. The station board unlocks Hangar / Starfighter Nav, external mission selection, random destination leads, targeted salvage/resource farming, and the first fiction that the station can reach beyond itself.

Partial success has two useful states. If the player reaches the starfighter but does not recover the module, the ship is discovered and the avionics branch can remain known/open on retry. If the player recovers normal salvage but does not install the `Nav Module`, the salvage is kept on extraction, but external missions remain locked.

Failure means unsecured loot and temporary run mods are lost. If the player dies after discovering the missing module, the mission can restart with the ship known but the module still unrecovered. If the player dies while carrying the module, the module is not banked; the recovery branch must be challenged again.

The immediate post-mission choice should be a small destination set, not the full external game all at once. It should hand the player a few unstable, resource-biased leads, then let later station services improve lead quality, preview risk, add more choices, and reveal special sites. For the first unlock, the important lesson is simple: the player can now choose missions based on what the station needs.

The first Hangar project should be `Install Nav Module`: a keystone completion that uses the recovered `Nav Module` plus Power Cells, Circuitry, Scrap Alloy, and optional direct installation from items like `Dock Manifest Shard`, `Power Coupler`, or `Sensor Gimbal`. In the mission fiction, this happens at the starfighter; on the station board, it marks Hangar / Starfighter Nav as restored.

Station assessment text should explicitly signal that the real loop has opened. Working draft:

> The ship can see past the station now. The map is ugly, incomplete, and full of bad choices, which makes it the best news we have had since impact.

### Shattered-Backed Mission Generation Contract

After Hangar / Starfighter Nav is restored, external runs should be generated destination leads rather than a numbered sequence of bespoke missions. Failstate 0 should use as much of Shattered Pixel Dungeon's existing level-generation pipeline as possible: a mission profile selects a builder, assembles a room pool, paints the map, then applies mission-specific loot, fixtures, hazards, enemies, objectives, and alert/swarm pressure. The launch goal is to constrain and reskin the proven `RegularLevel` room/build/paint flow before replacing it.

The core invariant is: every generated mission has a clear critical path from insertion to objective/exfil, but that path does not have to be straight. Maze-like missions are allowed when the route shape still guarantees a readable path through the map and optional branches remain distinguishable from required progress.

The first implementation-facing vocabulary should be:

1. Mission Profile
   The generated contract shown to the player. It combines site theme, reward bias, danger band, route shape, optional objective hints, capsule chance, and special-find chance.

2. Site Theme
   The durable content recipe. Examples include Industrial Wreckage, Emergency Power Relay, Quarantine Med-Bay Fragment, Signal Cache, Cargo Drift, and Security Node. A site theme owns weighted room pools, fixtures, salvage tags, enemies, hazards, and pressure rules.

3. Route Shape
   The builder family and graph constraints. Route shape is gameplay structure, not narrative order.

4. Feature Pool
   Optional branches, side rooms, locked containers, security panels, capsule stations, bulky salvage pockets, rare blueprint finds, log entries, and environmental complications that can be inserted into a mission profile.

5. Reward Bias
   The broad resource reason to choose the lead. This remains estimate-based rather than exact-payout-based.

6. Pressure Model
   The alert/swarm/hazard behavior for the run. It defines what raises pressure and what the map does at low, medium, and high pressure.

The existing Shattered builders map cleanly to first-pass Failstate route shapes:

| Route shape | Shattered reuse target | Failstate use |
| --- | --- | --- |
| Linear Route | `LineBuilder` | Short, readable missions where the main decision is how many side fixtures to loot before extracting. |
| Branching Route | `BranchesBuilder` | Default external mission shape: clear main route with optional branches for loot, capsules, locked rooms, and objectives. |
| Loop Route | `LoopBuilder` | Missions where reaching a deep point opens or reveals a safer return path, useful for extraction tension. |
| Figure-Eight Route | `FigureEightBuilder` | Missions with two competing wings around a central objective or exfil decision. |
| Grid / Maze Route | `GridBuilder` | Maze-like facilities, wreck interiors, or security sectors; must still guarantee insertion/objective/exfil connectivity and avoid hiding the critical path behind pure confusion. |

This lets us keep the first proof of concept close to Shattered's existing seams: subclass or adapt `RegularLevel`, override builder/profile selection, feed it Failstate room pools, then progressively replace fantasy room content with station/wreck equivalents. Entrance and exit can remain internal engine concepts while the UI presents them as insertion and exfil.

### External Mission Selection And Resource Targeting

The first repeatable external loop should begin as a three-lead navigation screen, not a full star map. The player has repaired the starfighter enough to reach nearby debris, derelict fragments, and station-adjacent hazards, but they are still operating with bad sensors, limited fuel, and incomplete charts.

Each lead should show useful estimates rather than exact payouts:

1. Site type and working name
   The player should understand the fiction of the site before choosing it: wreckage, relay, med-bay fragment, cargo drift, signal cache, and so on.

2. Dominant salvage family
   The main reason to go there. Opening leads should point toward Scrap Alloy, Power Cells, or Biomed Supplies.

3. Secondary salvage family
   A meaningful supporting reward that keeps imperfect choices useful. Opening leads should commonly pair Scrap Alloy with Circuitry, Power Cells with Circuitry, and Biomed Supplies with Data Cores or rare Xeno Sample hints.

4. Danger band
   A broad risk estimate such as low, standard, high, or unstable. This should remain readable, not spreadsheet-heavy.

5. Route shape
   A readable structural hint such as linear, branching, loop, figure-eight, or maze/grid. This tells the player what kind of navigation problem they are accepting without revealing the exact map.

6. Map pressure style
   The main thing that makes the site tense: lighter combat, environmental hazards, infection pressure, narrow routes, turret/security pressure, or swarm-prone open spaces.

7. Optional objective hint
   A short clue that the site contains a valuable branch, such as a bulky machine part, sealed freight hold, relay restart, medical storage, or sample case.

8. Fixed capsule chance
   Whether the site may contain a fixed loot capsule location, and whether that capsule is likely to be on-path, off-path, or deep in an optional branch.

9. Special find chance
   A broad note that the site may contain blueprints, project components, rare salvage, lore logs, or other nonstandard finds.

Station projects can be pinned before launch. A pinned project should highlight leads that are likely to produce useful salvage, but it should not guarantee exact results. The important player decision is, "Which bad option best serves what I am trying to build?"

Leads should rotate or expire after deployment. Early on, this can be simple: after a mission launches, the unchosen leads degrade or refresh, and the chosen lead is consumed. Later station services can preserve leads, improve scouting accuracy, increase lead count, reveal hidden branches, or bias searches toward a needed resource family.

External mission failure should feel harsher than internal station-sector failure because the player is now leaving home. Unsecured loot and temporary mods are lost, the deployed lead expires or degrades, timed station projects tick forward, and the operator may be wounded or benched. Capsuled loot still survives. Partial scanned intel may survive as a small consolation, especially if the player reached an objective, scanned a branch, or saw a special container before failing.

The starter batch of external lead themes should be:

1. Industrial Wreckage
   Dominant salvage is Scrap Alloy, with Circuitry as the common secondary family. The site is a broken freighter, cargo spine, machine bay, or station-service wreck. It should have the lowest combat pressure of the starter pool, but bulky loot, noisy containers, collapsed paths, and salvage-size decisions should make extraction tense. Optional objectives can include a bulky machine part, sealed freight hold, or heavy salvage crate that strains inventory and route planning.

2. Emergency Power Relay
   Dominant salvage is Power Cells, with Circuitry as the common secondary family. The site is an unstable relay node or battery platform with live conduits, arcing panels, hot floors, damaged capacitors, and restartable equipment. Combat can be moderate, but the hazards should make positioning matter. The signature optional objective is restarting a relay node for bonus Power Cells while causing an alert spike, noise burst, or timed hazard escalation.

3. Quarantine Med-Bay Fragment
   Dominant salvage is Biomed Supplies, with Data Cores and early Xeno Sample hints as secondary finds. The site is contaminated medical wreckage with sealed storage, quarantine doors, infected bodies, hazardous samples, and stronger enemy pressure. It should be riskier than the rest of the starter pool. Optional objectives can include a sealed medical storage room, dangerous sample case, or corrupted patient archive that previews later Research Lab and Medbay needs.

These are theme profiles, not fixed mission numbers. A generated opening navigation screen may offer any three unstable leads weighted toward the station's current needs, with Industrial Wreckage, Emergency Power Relay, and Quarantine Med-Bay Fragment as the intended starter pool. Later services like Scanner Array, Fabricator Bay, Market Beacon, Research Lab, and Capsule Launch System should modify this loop instead of replacing it. Scanner Array improves choice and preview quality. Fabricator Bay turns found blueprints and salvage into deeper gear options. Market Beacon gives a costly barter relief valve for surplus resources. Research Lab makes rare samples meaningful. Capsule Launch System gives players more tools for banking value mid-run.

### Industrial Wreckage Site Theme Profile

Industrial Wreckage is a repeatable site theme, not a single authored first mission. It covers broken freighters, cargo spines, machine bays, station-service wrecks, and torn industrial modules found near the abandoned station. The theme should prove the external loop without asking the player to parse the full mission ecosystem yet: the player is outside the home structure, the starfighter is the only reliable way back, and every noisy salvage action risks waking up something in the metal.

The first implementation of this theme should bias toward a broken freighter-spine profile because it has the cleanest teaching shape: a readable critical route, one possible return loop, and a few tempting branches that make the player weigh inventory space, alert pressure, and extraction timing. Later generated versions can use branch-heavy cargo layouts, looped machine decks, or grid/maze service compartments without changing the theme identity.

Preferred route shapes:

1. Branching Route
   Best default. The critical path runs through Docking Clamp, Breach Corridor, Cargo Spine, Machine Bay, and exfil, while branches hold bulky salvage, locked freight, capsule chances, and optional finds.

2. Loop Route
   Strong when the deepest room unlocks an Aft Service Lock or maintenance bypass back toward the Docking Clamp. This teaches extraction-route control without adding a second free exit.

3. Linear Route
   Useful for low-danger, short-haul versions where the main decision is whether to keep harvesting slow/bulky fixtures before walking back out.

4. Grid / Maze Route
   Use sparingly at first for cramped service compartments or tangled cargo stacks. It should still expose a solvable main route and reserve confusing dead-end texture for optional branches.

Core room and feature pool:

1. Docking Clamp
   Insertion and exfil zone. The starfighter clamps to a torn service hatch. Early loot is light and safe enough to reinforce that external missions are not instantly lethal.

2. Breach Corridor
   First narrow combat space. A collapsed hallway, cracked panels, and small loot fixtures introduce the idea that external sites are navigable wrecks rather than dungeon floors.

3. Cargo Spine
   The main mid-map lane. It should contain stacked cargo, broken loaders, sealed crates, and alternate sight lines so the player starts thinking about ranged lanes, cover, and noisy looting.

4. Machine Bay
   The deepest common salvage zone. This is where the mission pressure peaks through heavier fixtures, more salvage choices, and the first real chance of overcommitting.

5. Aft Service Lock
   A route shortcut, pressure valve, or return-loop unlock. It should not be a second free exit at first.

6. Sealed Freight Hold
   A Circuitry-heavy side room with cargo scanners, control boxes, and medium-value salvage. It can be opened with a found access token, security-panel bypass, or loud forced entry. Forced entry should spike noise or alert, making stealth and tool choices matter without requiring a full stealth system yet.

7. Machine Part Bay
   A small branch off the Machine Bay with one bulky high-value salvage item, working name `Industrial Actuator`. Carrying it should meaningfully strain inventory or movement planning. The point is not a mandatory quest objective; it is the first clear "I can probably get rich if I survive the walk back" temptation.

8. Collapsed Crew Nook
   A low-risk narrative and light-loot pocket. It can contain a short log, personal locker, med tin, or damaged handheld. This should give the external world texture without turning the first repeatable mission into a story branch.

Primary salvage should be Scrap Alloy. Common fixtures include hull plates, loader arms, cargo braces, torn conduit, machine housings, and heavy scrap crates. These should often be bulky or slow to harvest, so Scrap Alloy feels physically different from picking up small loot.

Secondary salvage should be Circuitry. Sources include cracked control boxes, cargo scanner boards, loader logic cores, door controllers, cable junctions, and damaged sensor packs. Circuitry should be lighter and easier to carry than Scrap Alloy but less abundant.

Example field items for the first pass:

1. `Hull Plate Bundle`
   Bulky Scrap Alloy salvage from torn hull sections.

2. `Loader Servo`
   Medium Scrap Alloy / Circuitry salvage from broken cargo machinery.

3. `Cracked Scanner Board`
   Circuitry salvage from freight scanners and control boxes.

4. `Cable Spool`
   Light Circuitry-adjacent salvage, useful as an early flexible item.

5. `Industrial Actuator`
   Bulky optional-objective salvage from Machine Part Bay, high value but hard to extract.

6. `Sealed Freight Canister`
   Medium sealed container from the Freight Hold, opened or processed at base for mixed Scrap Alloy and Circuitry.

Looting pressure should teach that revealing and harvesting items spends turn ticks. Small containers are quick. Heavy fixtures take longer, create noise, or both. The player should be able to leave with a modest haul quickly, but the best value should sit behind time-consuming salvage, locked containers, or bulky carry decisions.

Alert and swarm behavior should be simple in this first external mission. Industrial Wreckage has a low baseline danger band, but noise raises pressure. Forced doors, heavy salvage extraction, broken machinery, and optional-objective pickup should add alert. At low alert, enemies patrol or wake slowly. At mid alert, vents and side halls produce small reinforcements. At high alert, the mission starts pushing the player back toward exfil through repeated small waves rather than a single boss event.

Enemies should be lighter than Hangar but more persistent:

1. Scavenger Dronebug
   Small fast melee alien that moves through cargo lanes and punishes standing still while looting.

2. Hull Crawler
   Ambush enemy that can emerge from vents, ceiling gaps, or torn hull seams after noise events.

3. Nesting Worker
   Tougher machine-bay enemy with modest armor or knockback resistance. It should make the deepest room feel different without becoming a miniboss.

4. Loose Security Drone
   Rare optional enemy near the Sealed Freight Hold. It previews later security and hacking play without making Industrial Wreckage an Armory repeat.

Hazards should be readable and tactical rather than puzzle-heavy: sparking panels, unstable cargo stacks, exposed floor gaps, magnetic crane sweeps, and damaged pressure doors. A few hazards can be used against enemies, but the first pass should prioritize clear combat/loot decisions over elaborate environmental solving.

Capsule placement should be off the safest path. The best first layout puts a fixed capsule station either inside the Sealed Freight Hold or just beyond Machine Part Bay. Banking loot should require a detour, a noise risk, or a short holdout. The capsule should have limited capacity, making the first question practical: send back the bulky score, the compact Circuitry, or a balanced bundle?

Success means the operator extracts with salvage and the station processes it into Scrap Alloy, Circuitry, and possibly progress against pinned station projects. Partial success is valid: a small early haul still teaches the loop. Failure consumes or degrades the lead, loses unsecured loot and temporary mods, may wound or bench the operator, and advances timed station projects. Capsuled loot survives, and scanned intel from branches can remain as a light consolation.

Station assessment after first successful Industrial Wreckage extraction should emphasize the loop, not a giant story beat. Working draft:

> The wreck is picked clean enough to matter. Not clean, not safe, not finished, but enough. The station has metal in its stores now, and that means tomorrow has options.

## Loot Security, Capsules, And Failure

Loot has three states:

1. Unsecured
   Carried in the operator pack. Lost on mission failure.

2. Capsuled
   Banked mid-run through a fixed capsule station or crafted deployable capsule. Safe even if the operator fails afterward, but capacity is limited and use is risky.

3. Extracted
   Brought home through exfil. Full value and no capsule limitations, but the player had to survive with it.

Fixed capsule stations are map opportunities: rare, limited, off the safest path, and often near danger.

Deployable capsules are mid-game crafted items unlocked through station progression. They are expensive, limited-capacity, loud, and strategically powerful.

On failure, the player loses unsecured loot and all temporary run mods. Time may advance, base projects may tick, partial intel may survive, and the operator may be wounded or unavailable rather than permanently dead.

Hardcore mode can add permanent death, harsher gear loss, or stricter recovery rules for players who want that pressure.

## Implications For The Current Codebase

The existing codebase should be used aggressively where it already solves reusable roguelike problems, but the new identity should still be treated as a deep redesign rather than a reskin. The first mission-generation implementation should favor adapting Shattered's `RegularLevel`, room, builder, painter, mob-placement, item-placement, and save/load seams over inventing a clean-room external-mission generator.

Important source constraints from the mapping pass:

1. Package/app identity, visible product text, credits, news/update services, and save namespace need an intentional Failstate 0 reset.
2. Existing saves and global journal/meta state should be treated as incompatible.
3. `HeroClass`, `HeroSubClass`, `Talent`, class armor abilities, hero select, save slots, badges, and class visuals are tightly coupled to the fantasy class model.
4. The current talent UI is tier-row based and not enough for permanent ARPG-style operator trees.
5. `Belongings` and equipment slots assume the current weapon/armor/artifact/ring/misc model.
6. `Generator`, item categories, limited drops, shops, alchemy, and blacksmithing are fantasy-specific and will need a new gear/crafting taxonomy.
7. Current levels are floor/descent-oriented, but `RegularLevel` already assembles rooms, chooses a builder, connects the graph, and paints the result. Failstate 0 should first adapt this pipeline into mission profiles with clear critical routes, optional branches, exfil points, containers, and alert/swarm spawning.
8. Existing sprite sheets, item atlas IDs, messages, catalog, bestiary, journal, and about/support scenes are visible identity surfaces that must be replaced or rewritten with license-compliant credits preserved.

## Non-Goals For The First Implementation Plan

1. Do not implement random-affix gear drops as a core system yet.
2. Do not attempt old Shattered save compatibility.
3. Do not write long narrative branches before the loop is proven.
4. Do not build every station sector as bespoke content up front.
5. Do not expand the current talent rows by brute force and call it an ARPG tree.
6. Do not treat operator names and lore as a substitute for mechanical class identity.

## Resolved First-Slice Constraints

1. The first playable slice only needs one operator.
   That first operator should be Marine. The long-term vision is that the player selects an initial operator/class, then unlocks the ability to try others through gameplay.

2. Subclasses are unique per operator.
   They should not be shared class labels. A subclass should be a decisive branch in that operator's permanent passive tree.

3. The first station economy should use a hybrid salvage-processing model.
   Resources should be broad enough to keep lootable complexity manageable, but distinct enough that players can choose runs to farm a specific station need. Field loot should be physical salvage items with size, tags, condition, and processing options; broad resources are station-side outputs or project needs. The first broad resource families are Scrap Alloy, Circuitry, Power Cells, Biomed Supplies, Data Cores, Tactical Materiel, and Xeno Samples. Scrap Alloy, Circuitry, Power Cells, Biomed Supplies, and Tactical Materiel carry the opening station arc; Data Cores appear lightly through terminals and Hangar/Nav work; Xeno Samples remain rare until later services can use them cleanly.
   Keystone services should require one unique recovery component from a special mission plus normal broad resources. Early keystone services are Hangar / Starfighter Nav, Fabricator Bay, and Comms / Scanner Array; midgame keystones are Reactor / Power Grid, Medbay / Autodoc, Capsule Launch System, and Research Lab; late or expansion-facing keystones are Black-Box Archive and Containment / Xenobiology.

4. There should be no default cash economy.
   The Tarkov influence is physical loot value, not money. Later resource-balancing should come through a crafted or unlocked `Market Beacon` / trade beacon that calls a passing ship for barter under risk, cost, and station-infrastructure requirements.

5. The opening should use one tutorial mission plus three internal station-sector clears before external missions are possible.
   The player starts in an escape pod, reaches a station airlock, learns core systems, secures a foothold room, clears and opens Life Support / Hab, clears and opens the Armory, then clears and opens the Hangar / Starfighter Nav keystone. This should briefly create the illusion that the game is only a station-base survival and repair loop before the Hangar expands it into external extraction missions.

6. Life Support / Hab should be the first non-tutorial mission.
   It should be a controlled systems restart: the player leaves Foothold, reaches scrubber control, restarts the atmosphere loop, and extracts. Optional branches teach physical salvage items, size/value tradeoffs, alert pressure, and base processing through items like `O2 Scrubber Cartridge`, `Emergency Capacitor`, `Sterile Foam Canister`, `Cracked Terminal Board`, and risky early xeno hints.

7. The Armory should be an early internal station clear, not a keystone service.
   It should support loadout identity, ammo handling, weapon swapping, and weapon-focused upgrades before the external mission loop begins. It is also the first place to teach locked doors, locked containers, security-panel bypasses, malfunctioning turret lanes, and quiet-versus-loud infiltration choices. Fabricator Bay is the real crafting keystone.

8. The Hangar / Starfighter Nav mission is the external-extraction gate.
   The player fights through an alien-infested station route to the docked starfighter, discovers the ship's `Nav Module` is missing, fights through a newly opened branch to recover it, installs it in the ship, and brings the navigation system online. Securing the ship opens random external mission options and targeted resource farming.

9. Manual and automatic weapons should be distinct families.
   Players should be able to equip two weapons, and the chosen pair should strongly inform build identity. Marine's first-slice pair is manual pulse rifle plus automatic shoulder-mounted turret.

10. The shoulder-mounted turret should be found in the first room.
   It teaches looting behavior and passive weapon ticks without making drones feel like disposable starter equipment.

11. Marine's first active ability should be Overwatch.
   Overwatch spends a turn to mark a cone, line, or arc, then grants a free extra pulse-rifle reaction shot against the first enemy that enters or acts in the zone before the Marine's next turn. It must not convert the Marine's next targeted attack into an automatic attack.

12. Marine's first passive-tree theme should be Fire Discipline.
   Fire Discipline should emphasize ammo efficiency, reload tempo, Overwatch improvements, suppression bonuses, and pulse-rifle control while keeping the first operator grounded in tactical weapon mastery.

13. The proof-of-concept mission map can be about the size of a current Shattered Pixel Dungeon map.
   This is a scope control for the PoC, not a reversal of the long-term goal for larger sector-based mission sites.

14. Default operator injury should temporarily bench an operator for one to three runs.
   There should also be pressure against using the same operator indefinitely. The current working idea is a growing consecutive-use pressure meter, currently unnamed, where repeated use of the same operator makes missions incrementally harder or more dangerous.

15. Deployable capsules should require a real commitment.
    They should involve a launch holdout, a noise burst, and a delayed pickup/launch window rather than being a frictionless inventory save.

16. The first external mission selector should start with three unstable generated destination leads.
    Each lead should advertise estimates rather than exact payouts: site type, dominant and secondary salvage families, danger band, route shape, map pressure style, optional objective hint, fixed capsule chance, and special find chance. The opening theme pool should include Industrial Wreckage, Emergency Power Relay, and Quarantine Med-Bay Fragment.

17. External missions should be built around a clear critical path, but the path does not have to be straight.
    Linear, branching, loop, figure-eight, and grid/maze route shapes should map to existing Shattered builders where possible. The implementation should prove insertion/objective/exfil connectivity, then attach optional branches for loot, capsules, locked rooms, hazards, and secondary objectives.

18. Industrial Wreckage should be the first fully designed external site theme.
    The first pass should bias toward a broken freighter-spine profile with Docking Clamp, Breach Corridor, Cargo Spine, Machine Bay, Aft Service Lock, and optional return-loop extraction pressure. It should emphasize Scrap Alloy, secondary Circuitry, bulky salvage decisions, noisy fixture harvesting, a Sealed Freight Hold, a Machine Part Bay with an `Industrial Actuator`, and an off-path fixed capsule opportunity.

## Remaining Open Questions

1. What exact numeric costs, reward amounts, salvage sizes, and processing ratios should the first station projects use?
2. What should the consecutive-operator-use pressure meter be called, and how should it interact with injury recovery?
3. How large should deployable capsule capacity be relative to normal inventory?
4. When should the `Market Beacon` / trade beacon unlock, and what risk/cost should each barter call require?

## Next Recommended Design Slice

Turn the mission-generation contract into an implementation plan:

1. Define the smallest `MissionProfile` / `SiteTheme` data shape needed for the first external proof of concept.
2. Identify the lowest-risk code seam for adapting `RegularLevel` into an external mission level.
3. Map route shapes to existing Shattered builders and decide which builder is first-slice default.
4. Define how insertion/exfil should be represented while old entrance/exit internals still exist.
5. Define how site themes feed room pools, loot fixtures, pressure events, enemy tables, and capsule opportunities.
6. Define a validation path that proves generated missions have insertion/objective/exfil connectivity.
7. Keep Emergency Power Relay and Quarantine Med-Bay Fragment as site-theme follow-ups, not fixed second and third missions.

This slice should turn the design into a low-risk implementation plan that keeps Failstate 0 shipping on top of Shattered's existing generation machinery.
