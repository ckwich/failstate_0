# Sci-Fi Loot, Crafting, and Class Overhaul Technical Map

This is a report-only audit of the current Shattered Pixel Dungeon codebase in `C:\Dev\Failstate_0`. It maps the systems that must change to support a sci-fi overhaul centered on new class identities, loot categories, equipment, crafting/salvage, rewards, economy, world fiction, and UI. No implementation changes are included here.

Engram note: this thread exposed Engram source-intake and graph tools rather than a named live `map_codebase` command. I used Engram to check for existing project context and will preserve this source-derived map back into Engram as a codebase-map draft after validation.

## Architecture Snapshot

The repo is a multi-module Gradle/libGDX project:

- `settings.gradle`: includes `:SPD-classes`, `:core`, `:android`, `:ios`, `:desktop`, and `:services` modules.
- `build.gradle`: defines app identity with `appName = 'Shattered Pixel Dungeon'`, `appPackageName = 'com.shatteredpixel.shatteredpixeldungeon'`, and version variables.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon`: platform-independent game code.
- `core/src/main/assets`: sprites, splashes, music, sounds, interface sheets, and localized message resources.
- `docs/recommended-changes.md`: upstream fork guidance for app name, package name, version, icons/title screen, credits, updates, news, and translation cleanup.

The overhaul is not a narrow item reskin. The current game model has class names, fantasy item categories, alchemy recipes, badges, catalog entries, level regions, quest rewards, save data, spritesheets, and message keys interlocked through enums and static class arrays.

## Core Dependency Map

```mermaid
flowchart TD
    Product["Product identity and platform modules"] --> Bootstrap["Dungeon bootstrap, saves, version compatibility"]
    Bootstrap --> ClassSpine["HeroClass, HeroSubClass, Talent, abilities"]
    Bootstrap --> LootSpine["Generator.Category, LimitedDrops, level item placement"]
    ClassSpine --> Equipment["Belongings and equipment item classes"]
    Equipment --> Combat["Hero, weapons, armor, wands, rings, artifacts, buffs"]
    LootSpine --> Drops["Mob drops, rooms, shops, quest rewards, plants/high grass"]
    LootSpine --> Crafting["Recipe, AlchemyScene, QuickRecipe, energize/salvage"]
    Equipment --> Crafting
    Drops --> Economy["Gold, shops, prices, trade windows"]
    ClassSpine --> Meta["Badges, rankings, journal, hero select UI"]
    LootSpine --> Meta
    Combat --> Meta
    Product --> Assets["Assets, sprites, splashes, messages"]
    ClassSpine --> Assets
    LootSpine --> Assets
    World["Levels, regions, mobs, quests, traps, plants"] --> Drops
    World --> Assets
```

## Systems That Must Change

### 1. Product Identity, Packaging, and Services

Change surface:

- `build.gradle`: `appName`, `appPackageName`, `appVersionCode`, `appVersionName`.
- `android/build.gradle`, `desktop/build.gradle`, `ios`: platform packaging, namespaces, app identifiers, asset packaging, update/news service wiring.
- `docs/recommended-changes.md`: upstream explicitly calls out identity, version compatibility, icons/title, credits, update notifications, news feed, and translations.
- `services/updates/*` and `services/news/*`: current release/news providers are Shattered-specific unless disabled or redirected.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/ShatteredPixelDungeon.java`: version compatibility and bundle aliases are initialized early.

Why it matters:

- Desktop saves use app identity as part of the save directory contract.
- Resetting version codes can accidentally trigger old compatibility branches.
- Update/news links and title/credit/supporter flows will still advertise Shattered unless intentionally changed.

Overhaul decision needed:

- Decide whether this fork preserves old Shattered saves or intentionally creates a new incompatible save namespace. A sci-fi class/item overhaul is deep enough that a new save namespace is cleaner unless migration is explicitly required.

### 2. Save Bootstrap, Run State, and Compatibility

Change surface:

- `Dungeon.java`: run initialization, selected class bootstrap, seed/depth/branch/gold/energy state, limited drop state, quest state, special/secret room state, statistics, notes, generator deck state.
- `GamesInProgress.java`: `MAX_SLOTS = HeroClass.values().length`, selected class, per-slot metadata, hero class/subclass display.
- `Hero.java`: stores/restores `HeroClass`, `HeroSubClass`, `ArmorAbility`, talents, STR, level, exp, belongings, attack/defense state.
- `Belongings.java`: stores/restores concrete slot names: weapon, armor, artifact, misc, ring, second weapon.
- `Generator.java`: stores/restores category probabilities and has compatibility logic for old artifact arrays.
- `Badges.java`, `Catalog.java`, `Bestiary.java`, `Document.java`, `Notes.java`, `Journal.java`: persistent meta progression stores classes, enums, discovered catalog entries, lore pages, badge state, and bestiary entries.

Why it matters:

- Enum renames and deleted item classes will break existing bundles unless aliases/conversions are provided.
- Category deck state is serialized by category names and class-array lengths.
- Journal/catalog/bestiary save data stores Java class references and only restores if current categories know those classes.

Overhaul decision needed:

- Choose one compatibility policy before renaming anything:
  - New game namespace, no old save migration.
  - Soft migration where old fantasy classes/items convert to sci-fi placeholders.
  - Full compatibility, which is much more expensive and will require aliases, enum mapping, item replacement, catalog migration, and badge migration.

### 3. Hero Classes, Subclasses, Talents, and Ability Progression

Change surface:

- `actors/hero/HeroClass.java`: enum values, subclass pairs, starter kit, mastery badge, armor abilities, spritesheet, splash art, unlock state, unlock message.
- `actors/hero/HeroSubClass.java`: enum values, title/description, subclass icons.
- `actors/hero/Talent.java`: giant hardcoded talent enum plus `initClassTalents`, `initSubclassTalents`, `initArmorTalents`, talent save/restore, renamed/removed talent compatibility.
- `actors/hero/Hero.java`: class/subclass/armor ability fields; default class; stat model; talent availability; hardcoded class/subclass combat hooks.
- `actors/hero/abilities/*`: ability packages are organized by current class names: warrior, mage, rogue, huntress, duelist, cleric.
- `items/TengusMask.java` and `windows/WndChooseSubclass.java`: second-boss subclass unlock flow.
- `items/KingsCrown.java`, `items/armor/ClassArmor.java`, and `windows/WndChooseAbility.java`: fourth-boss armor ability flow.
- `Badges.java`: class unlock badges, mastery badges, first-boss/victory all-class badges, third-boss all-subclass badges.
- `scenes/HeroSelectScene.java`: hero selection iterates `HeroClass.values()`, manages random class selection, lock state, existing games, and selected-class UI.
- `ui/HeroIcon.java`, `sprites/HeroSprite.java`, `Assets.Sprites`, `Assets.Splashes`: visual class/subclass/ability identity.
- `core/src/main/assets/messages/actors/actors.properties`, `items.properties`, `windows.properties`, `scenes.properties`, `ui.properties`: class, subclass, ability, talent, and unlock text.

Why it matters:

- Current classes are not data-driven. They are Java enum constants with switch statements and starter items embedded in code.
- Talent tiers map directly to current fantasy classes and subclasses.
- Existing class count controls save slots.
- Armor abilities are not generic ultimate skills; they are wired to class armor, boss reward flow, charge UI, and talent tier four.

Minimum sci-fi design contract before coding:

- New class list and unlock model.
- New subclass/specialization list, or replacement for subclass flow.
- New tier progression structure.
- New starter kits and tutorial assumptions.
- New ability unlock source, if Tengu mask/crown fantasy boss rewards are removed.
- Migration stance for existing `HeroClass`, `HeroSubClass`, and `Talent` names in saves and badges.

### 4. Equipment Slots, Item Base Contracts, and Taxonomy

Change surface:

- `items/Item.java`: common item state, level/cursed/identified state, quantity, uniqueness, randomization, `value()`, `energyVal()`, actions, execution, bundle persistence.
- `actors/hero/Belongings.java`: fixed equipment slots and backpack ownership.
- `items/weapon`, `items/armor`, `items/wands`, `items/rings`, `items/artifacts`, `items/trinkets`: current equipment families and effect APIs.
- `items/KindOfWeapon.java`, `items/KindofMisc.java`, `items/EquipableItem.java`: type hierarchy used by inventory, combat, crafting, and shops.
- `items/bags/*`: inventory storage categories: scroll holder, potion bandolier, magical holster, velvet pouch.
- `items/armor/Armor.java`: armor tiers, glyphs/curses, augment, seal, STR requirement, defense/evasion/speed hooks.
- `items/weapon/Weapon.java` and `items/weapon/melee/MeleeWeapon.java`: tiers, enchantments/curses, augment, STR requirement, melee abilities, duelist/champion hooks.
- `items/wands/Wand.java`, `items/rings/Ring.java`, `items/artifacts/Artifact.java`, `items/trinkets/Trinket.java`: identification handlers, charge systems, uniqueness, passive buffs, recipe hooks.
- `items/ItemStatusHandler.java`: anonymous item labels and known/unknown status for potions, scrolls, rings, and related categories.

Why it matters:

- A sci-fi loot overhaul probably needs new item families such as firearms, melee tools, powered armor, cybernetics, modules, drones, consumables, ammo, crafting components, relic tech, and fabrication schematics.
- The current slot model assumes weapon/armor/ring/artifact/misc/second weapon. If the new design has guns plus melee, armor plus implant, active gadget plus passive module, or ammo, `Belongings` and many UI selectors must change.
- The current identification/cursing/upgrading model is fantasy-specific but mechanically powerful; decide which concepts survive under sci-fi names, which are replaced, and which are deleted.

Minimum sci-fi design contract before coding:

- Equipment slot model.
- Item families and tier progression.
- Upgrade, rarity, mod, curse/malfunction, identify/scan, and salvage rules.
- Which old base classes are retained under new names versus replaced with new abstractions.

### 5. Item Generation, Loot Tables, and Guaranteed Drops

Change surface:

- `items/Generator.java`: central hardcoded category enum and class arrays.
  - Current categories include trinket, weapon, five melee tiers, armor, missile, five missile tiers, wand, ring, artifact, food, potion, seed, scroll, stone, and gold.
  - `floorSetTierProbs` controls depth-tier distribution.
  - `random`, `randomUsingDefaults`, `randomArmor`, `randomWeapon`, `randomMissile`, `randomArtifact` are used throughout levels, shops, quests, and rewards.
  - Deck probabilities are serialized in save files.
- `Dungeon.LimitedDrops`: guaranteed per-run drops: strength potions, upgrade scrolls, arcane stylus, enchantment/int stones, trinket catalyst, lab rooms, health drops, enemy equipment drops, bags, lore docs.
- `levels/Level.java`: level creation adds guaranteed food/upgrade/strength/enchant/trinket items and initializes mob rotation.
- `levels/RegularLevel.java`: random item count, heap type/chest/mimic wrapping, guaranteed spawned items, Dried Rose petals, talent ration drops, lore pages, ebony mimic, hidden loot.
- `actors/mobs/Mob.java`: death drop gate, overlevel suppression, `loot`, `lootChance`, `createLoot`, Ring of Wealth bonus drops, Lucky enchantment, Shard of Oblivion, Soul Eater talent.
- Individual mobs in `actors/mobs`: many set `loot`, `lootChance`, or override `createLoot`.
- `levels/features/HighGrass.java`, `plants/*`: grass/plant harvesting supplies seeds, dew, stones, and talent/trinket bonuses.
- `items/rings/RingOfWealth.java`, `items/weapon/enchantments/Lucky.java`, `items/artifacts/MasterThievesArmband.java`, `items/trinkets/*`: loot probability and reward modifiers.
- `levels/rooms/*`: special and secret rooms place category-specific rewards.

Why it matters:

- Loot is spread across one central generator plus many direct code paths.
- Guaranteed progression items are currently potions/scrolls/stylus/stones/trinket catalysts; a sci-fi overhaul needs new equivalents or a redesigned progression economy.
- Loot-affecting talents/items will become invalid if old categories disappear.

Minimum sci-fi design contract before coding:

- New generator categories and tier curves.
- New guaranteed-drop economy.
- New "critical path" upgrade resources.
- Mob/room/chest/shop/quest reward rules.
- Whether old deck-based generation is retained.

### 6. Crafting, Salvage, Fabrication, and Blacksmithing

Change surface:

- `items/Recipe.java`: hardcoded recipe registry for one-, two-, and three-ingredient recipes.
- `scenes/AlchemyScene.java`: three input slots, three output buttons, energy display, recipe lookup, combine flow, toolkit discount, save/journal/badge updates.
- `ui/QuickRecipe.java`: manual alchemy guide pages, each page constructed from current potion/scroll/stone/food/bomb/brew/elixir/spell recipes.
- `windows/WndEnergizeItem.java`: item-to-energy conversion, trinket rules, alchemy scene integration.
- `items/EnergyCrystal.java`: alchemy energy item identity.
- `items/LiquidMetal.java` and `items/ArcaneResin.java`: current equipment repair/upgrade crafting materials.
- `items/trinkets/TrinketCatalyst.java` and `items/trinkets/Trinket.java`: trinket rolling/upgrading as recipe-driven late systems.
- `items/artifacts/AlchemistsToolkit.java`: crafting discount/integration.
- `actors/mobs/npcs/Blacksmith.java`: quest/favor state, reward generation, class-specific dialog, pickaxe/dark gold quest loop.
- `windows/WndBlacksmith.java`: reforge, harden, upgrade, smith, and cashout UI.

Why it matters:

- "Crafting" is currently alchemy, not modular fabrication. It assumes fantasy ingredients and a fixed three-slot recipe UI.
- Salvage already exists mechanically through `energyVal()` and energizing, but it is alchemy-flavored and not a full component economy.
- Blacksmithing is a second crafting/reward system with separate favor currency and reward generation.

Minimum sci-fi design contract before coding:

- Decide whether alchemy becomes fabrication or is replaced by a new scene.
- Define salvage outputs and component tiers.
- Define recipe schema and whether recipes remain Java classes.
- Define whether blacksmith becomes an engineer/fabricator vendor, or disappears.
- Decide how crafting contributes to badges, journal, shops, and score.

### 7. Shops, Currency, Prices, and Trade UI

Change surface:

- `items/Gold.java`: currency item, pickup increments `Dungeon.gold`, validates gold badges.
- `Dungeon.gold`: run currency state.
- `ui/CurrencyIndicator.java`: HUD gold display.
- `levels/rooms/special/ShopRoom.java`: shop stock by depth, hardcoded bags, potions, scrolls, rations, bombs, Ankh, augmentation stone, rare wand/ring/artifact/stylus, hourglass sandbags.
- `actors/mobs/npcs/Shopkeeper.java`: shopkeeper behavior, `sellPrice(item) = item.value() * 5 * (Dungeon.depth / 5 + 1)`, sell selector, buyback history, stored buyback items.
- `windows/WndTradeItem.java`: buying/selling windows, gold transfers, buyback, shop heap behavior.
- `items/Heap.java`: `FOR_SALE` heap type and displayed sale price.
- `Statistics.goldCollected`, `Badges.validateGoldCollected`, scoring windows: economy contributes to meta progression and score.

Why it matters:

- Shops currently sell fantasy critical-path utility items and storage bags.
- A sci-fi economy may need credits, scrap, faction scrip, black-market stock, ammo vendors, schematics, repair kits, or fabrication components.
- Pricing is depth-scaled globally and derived from `Item.value()`, so new rarity/economy rules need a central pricing policy.

Minimum sci-fi design contract before coding:

- New currency name and item identity.
- Which resources are spendable versus craft-only.
- New shop stock tables and price policy.
- Buyback and sale restrictions for crafted/modded/unique items.

### 8. World Regions, Levels, Mobs, Quests, and Narrative Rewards

Change surface:

- `Dungeon.newLevel()`: maps depth/branch to level classes and fantasy regions.
- `levels/*`: level types, builders, painters, rooms, traps, terrain features.
- `actors/mobs/MobSpawner.java`: hardcoded depth-to-mob rotations and rare mob additions.
- `actors/mobs/*`: enemy stat blocks, loot, special abilities, sprites, bestiary entries.
- Bosses and boss reward items:
  - Tengu -> subclass unlock through `TengusMask`.
  - Dwarf King -> armor ability unlock through `KingsCrown`.
  - Amulet/Yog victory/ascent flow.
- Quest NPCs:
  - `Ghost`, `Wandmaker`, `Blacksmith`, `Imp` quest state is saved in `Dungeon`.
  - Quest rewards often call `Generator` categories and fantasy item classes.
- `journal/Document.java`, `journal/Notes.java`, `journal/Bestiary.java`: region documents, landmarks, lore pages, enemy catalog.
- `core/src/main/assets/messages/levels`, `journal`, `actors`: region/quest/mob lore text.

Why it matters:

- The current five-region dungeon fiction is sewn into region art, documents, mobs, shops, bosses, and reward gates.
- You cannot make classes and loot sci-fi without deciding what replaces sewers/prison/caves/city/halls, Tengu mask, king crown, amulet, wandmaker, blacksmith, plants, traps, and fantasy mobs.

Minimum sci-fi design contract before coding:

- Region list and depth layout.
- Enemy faction/biome progression.
- Boss reward equivalents for subclass and ultimate unlocks.
- Quest NPC replacements and reward tables.
- Lore document structure and journal page names.

### 9. UI, Assets, Sprites, Localization, and Player-Facing Text

Change surface:

- `Assets.java`: central asset path constants for interfaces, splashes, sprites, sounds, music, environment tiles.
- `sprites/ItemSpriteSheet.java`: item sprite indices, icon overlays.
- `sprites/HeroSprite.java`: hero spritesheet loading and avatars.
- `ui/HeroIcon.java`: subclass and ability icons from `interfaces/hero_icons.png`.
- `ui/Icons.java`: UI icons and hero item icons.
- `scenes/HeroSelectScene.java`: class select UI, hero splash/name/description/lock state/random selection.
- `windows/WndHeroInfo.java`, `WndInfoSubclass.java`, `WndInfoArmorAbility.java`, `WndInfoTalent.java`, `WndHero.java`, `WndRanking.java`, `WndJournal.java`, `WndUpgrade.java`, `WndTradeItem.java`, `WndBlacksmith.java`: class, item, crafting, upgrade, journal, and scoring displays.
- `core/src/main/assets/messages/*/*.properties`: all names/descriptions/tutorial text/ranking death text/discovery hints/journal body text.
- `core/src/main/assets/splashes`, `sprites`, `interfaces`, `environment`, `music`, `sounds`: visual/audio identity.

Why it matters:

- Most game text is message-key based, which is good, but the keys mirror Java class names. Deleting or renaming classes will orphan message entries.
- Several guides and info windows are manually composed, especially the alchemy guide.
- The asset sheets are index-based; new item/class art is not just file replacement if sprite constants change.

Minimum sci-fi design contract before coding:

- Naming scheme for new Java classes and message keys.
- Asset sheet replacement plan for items/classes/tiles/UI icons.
- Text replacement coverage plan: class, talents, items, journal, mobs, quests, shops, tutorial, rankings, badges, challenges, update/news.

### 10. Meta Progression, Badges, Catalogs, Rankings, and Statistics

Change surface:

- `Badges.java`: class/subclass/mastery/unlock/victory/boss/crafting/gold/catalog badges.
- `journal/Catalog.java`: static catalog item groups built from `Generator.Category` arrays plus many hardcoded consumable/equipment groups.
- `journal/Bestiary.java`: static enemy/trap/plant/NPC groups and class conversions.
- `journal/Document.java`: guide/lore documents and page unlocking.
- `Rankings`, score windows, `Statistics.java`: score categories include depth, hero level, gold/treasure, exploration, bosses, quests, enemies slain, food, crafted items, upgrades, etc.

Why it matters:

- The catalog and badges will leak fantasy taxonomy even if gameplay compiles.
- Current completion badges are tied to "all weapons", "all armor", "all wands", "all rings", "all artifacts", "all potions", "all scrolls".
- Bestiary and lore documents are explicit fantasy lists.

Minimum sci-fi design contract before coding:

- New achievement/badge taxonomy.
- New catalog group names and completion rules.
- New bestiary categories.
- New score category labels and economy contribution.
- Migration/reset policy for old badge and journal progress.

## High-Risk Hardcoded Junctions

These are the places most likely to break compile, saves, or gameplay if changed casually:

- `HeroClass` enum names and switch statements.
- `HeroSubClass` enum names.
- `Talent` enum names plus tier initialization and save restore.
- `Badges.Badge` constants and class/subclass badge maps.
- `Generator.Category` names, class arrays, probabilities, and persisted deck state.
- `Belongings` equipment slot fields and bundle keys.
- `Item` base persistence and `value()` / `energyVal()` economy hooks.
- `Catalog` and `Bestiary` static class lists.
- `AlchemyScene` plus `Recipe` plus `QuickRecipe` consistency.
- `ShopRoom.generateItems()` and `Shopkeeper.sellPrice()`.
- `MobSpawner.standardMobRotation()` and individual `Mob.loot` settings.
- `Dungeon.LimitedDrops` and guaranteed item checks.
- `ClassArmor.upgrade()`, `TengusMask.choose()`, `KingsCrown.upgradeArmor()`.
- Asset constants and sprite-sheet indices in `Assets`, `ItemSpriteSheet`, `HeroIcon`, and `HeroSprite`.
- Message keys in `.properties` files that are derived from package/class names.

## Recommended Change Sequence

1. Fork identity and compatibility policy.
   - Change app/package/save namespace first.
   - Decide whether old saves/meta are unsupported, migrated, or preserved.
   - Disable or redirect Shattered updates/news.

2. Define the sci-fi domain model before code edits.
   - Classes/specializations.
   - Equipment slots.
   - Item families and tiers.
   - Upgrade/mod/malfunction/scan/salvage vocabulary.
   - Crafting resources and recipe model.
   - Region/enemy/faction layout.

3. Replace the class spine in one vertical slice.
   - `HeroClass`, `HeroSubClass`, starter kits, talents, class UI, badges, sprites, messages.
   - Keep old class count or intentionally handle save slot changes.
   - Validate hero select, new game, save/load, talent unlock, subclass/ultimate unlock.

4. Replace item taxonomy and generator decks.
   - New `Generator.Category` structure and category arrays.
   - New catalog groups and item status handlers.
   - New item sprite constants and messages.
   - Validate random item generation, catalog display, save/load, and item info.

5. Replace loot source rules.
   - Guaranteed drops in `Dungeon`/`Level`.
   - `RegularLevel.createItems()`.
   - Mob drops and reward modifiers.
   - Room/chest/mimic reward pools.
   - Validate depth progression, chests, mobs, and rare loot modifiers.

6. Convert alchemy/blacksmith into fabrication/salvage.
   - `Recipe`, `AlchemyScene`, `QuickRecipe`, `WndEnergizeItem`, energy/materials.
   - Blacksmith quest/reward flow if retained as engineer/fabricator.
   - Validate recipe lookup, crafting cost, salvage, repeat crafting, journal guide, badges.

7. Convert shops and economy.
   - Currency, value policy, stock tables, bag/storage replacements, trade UI strings.
   - Validate buying, selling, buyback, shop heap labels, HUD currency, score/gold badges.

8. Convert world and narrative.
   - Level regions, mob rotations, bosses, quests, traps, plants, lore docs, intro/victory/ascent.
   - Validate new-game floor creation, region transitions, boss rewards, journal pages, bestiary.

9. Full presentation pass.
   - Assets, messages, splashes, title screen, credits, supporter/news/update hooks, translated resources.
   - Validate no visible Shattered/fantasy text remains except required credits/license references.

## Suggested Validation Gates

Because this repo has no obvious local unit-test directories in `core`, `android`, `desktop`, or `SPD-classes`, validation needs to be smoke-test heavy:

- `.\gradlew.bat :core:classes --console=plain`
- `.\gradlew.bat desktop:debug --console=plain`
- New game for every class.
- Save/load after creating a run, after picking specialization, after choosing ultimate/armor ability, after crafting, and after visiting a shop.
- Generate and enter every main region/boss floor.
- Force random loot for every generator category.
- Open catalog, bestiary, badges, journal, hero info, talents, crafting guide, item info, shop, upgrade, and rankings windows.
- Search pass for old fantasy terms after each major migration.

## Audit Bottom Line

The overhaul should start by treating classes, loot, crafting, and world fiction as one connected spine. The smallest durable first implementation slice is not "add a sci-fi item"; it is "establish the new identity/save policy and a single coherent sci-fi class/item/crafting taxonomy, then migrate the hardcoded class and generator spines around it."

The codebase is workable for a deep fork, but it is enum/static-array heavy. The fastest safe path is a sequence of narrow vertical migrations with compile and runtime smoke checks after each one.
