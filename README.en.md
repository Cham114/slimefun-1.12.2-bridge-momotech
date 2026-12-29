[简体中文](README.md) | [English](README.en.md)

# MomoTech (1.12.2 Bridge port)

MomoTech is a large Slimefun technology addon. This repository provides a Slimefun 1.12.2 Bridge port for Paper/Spigot 1.12.2 and Java 8, rewriting the parts of the original addon that were feasible to port. **This is a partial port, not a full-equivalent port**: it registers 263 entries in total (260 original IDs + 3 adaptation entries), including 84 machines/devices (storage included). Recipe dependencies, per-entry behavior, differences, and known gaps are documented in [PORT.md](PORT.md). Legacy CSCoreLib menu compatibility is built into the core, so no external CS-CoreLib plugin is needed.

## Features

### Base content (87 entries)

- Empty, NONE, primal matter α/β, uncontrollable empty, 50 tiers of compressed cobblestone, 9 minerals × 3 tiers of compressed mineral blocks (diamond, netherite, coal, emerald, quartz, redstone, iron, gold, lapis), the Chenmose keepsake, and 4 base devices.
- Crafted with the enhanced crafting table, ancient altar, and magic workbench. Items that are drops or machine outputs use source icons and hints instead of receiving free recipes.

### All-in-one machines (16 entries)

- The all-in-one machine core plus 15 unpowered automatic machines: stone, directional cobblestone, compressed cobblestone, sand, glass, fishing, flint, chest, string, spider eye, ice, prismarine, stone block, carbon, and ore dust. Each machine has its own output rates and random pools (for example, directional cobblestone 8, compressed cobblestone 64, and a six-of-nine roll for ore dust).

### Quantum and eternal content (15 entries)

- Quantum, entangled quantum, quantum box (ender chest), box opener, two pickaxes, quantum cleaner, random quantum generator, random quantum, bottle o' enchanting, eternal miner, eternal particles, eternal singularity, enhanced empty generator, and saturation talisman.
- The eternal miner stores progress and the next-round requirement per block; 12 eternal particles can be compressed into a singularity; the enhanced empty generator produces 64 empty items per slime tick without input.

### Electromagnetism (5 entries)

- Coil, iron core, electromagnet, magnetizer, and magnet.
- The machines connect to the core's `EnergyNet` and `ChargableBlock`, with 1,000,000 J capacity and 200 J consumed per slime tick; they pause when power runs out or output is blocked. The magnetizer turns plain iron blocks into magnets in three steps.

### Numbers, rules, and batch production

- Numbers and BUGs: digital constructor, symbol generator, particle constructor, incrementer, ordinary number combinator, the six BUGs, quantity constructor, and more. The digital constructor and symbol generator consume 2000 J to produce digits or symbols; the particle constructor acts as a 5000 J grid capacitor and produces a proton or composite depending on whether the settled charge is prime or composite; `FINAL_ENERGY_GENERATOR` (1 J/t) can adjust power on a small grid.
- The quantity constructor checks when the first 45 slots are full and slot 49 is empty, and only produces a whole-tray combination when every slot holds exactly 64. **If any slot does not hold 64, the entire tray is still consumed and a quantity plugin is rolled with a 1/2001 chance**; never fill valuable materials slot by slot while it is running.
- Rule industry: rule constructor, rule miners/ore blocks, ten simulated farms, ten rule pulverizers, light/dark machines, energy quantum generator, final ingot machine, alloy machine, and more. Batch machines consume 15,000 J per run; the rule constructor completes the same recipe in 1 tick. The energy quantum generator produces 1,000,000 J per tick and can charge quantum items or convert 32 radioactive charged ingots into entangled quantum.
- Other endgame devices include entropy-reversing cobblestone, triple ore, 50x compressed cobblestone, uncontrollable empty, and the final capacitor (2 billion J capacity).

### Endgame and replication

- The command block generator produces only non-executable paper vouchers `TOKEN_1/2/3`; it does not issue executable command blocks.
- Random copier: fill 36 slots with 36 templates that differ in both type and amount, then insert γ for a 10% chance of a random copy. `FINAL_COPIER` takes entangled quantum to copy one template (for example, a plain diamond); failed lottery attempts consume γ, while the template is kept.
- The letter constructor generates letters, digits, and underscores; `ID_PUTTER` appends an ID character by character, and `ID_CHANGER` produces the matching standard item when given a fully written ID.
- Replication allows only this addon's enabled, visible standard templates by default; the copier also accepts plain metadata-free vanilla items. It rejects block-entity metadata, shulker boxes, command blocks, and non-standard NBT, and never copies container contents. In `config.yml`, `allow-external-items` defaults to `false` and `copier-blacklist` defaults to empty; review the economy and special-item impact before enabling external items.

## Requirements

- Paper or Spigot 1.12.2
- Java 8
- A Slimefun 1.12.2 Bridge core from the same release family as this port
- No external CS-CoreLib plugin: legacy CSCoreLib menu compatibility is built into the core, and this addon opens and persists its menus through the core's `BlockMenuPreset` / `BlockMenu`
- No original MomoTech or GuizhanLib runtime, and no other third-party runtime dependencies

## Installation

1. Put the Slimefun 1.12.2 Bridge core jar and the built `MomoTech-Bridge.1.jar` into the server's `plugins/` directory.
2. Do not install it alongside the original MomoTech or another incompatible port that uses the same `MOMOTECH_` item IDs; keep only one when IDs clash.
3. Enable `URID.enable-tickers: true` in the core configuration (required; the machines rely on synchronous `BlockTicker`).
4. Restart the server and confirm that items and menus load normally.

## Build from source

```bash
git clone https://github.com/Cham114/slimefun-1.12.2-bridge.git slimefun-work
git clone <this repository's URL> slimefun-work/addons/MomoTech
cd slimefun-work/core && python build.py --addons --test
```

- The build produces `slimefun-work/core/dist/MomoTech-Bridge.1.jar`, with the core jar in the same directory.
- `build.py --addons` compiles every addon under `addons/`; if this addon is the only one present, it builds the core plus this addon.
- The build machine needs JDK 8 and Python 3.

## Survival-start and regression checklist

1. In survival, breaking blocks with a wooden pickaxe drops `MOMOTECH_EMPTY_SHELL` with a 9/101 chance when the break event is not cancelled; follow [PORT.md](PORT.md) to craft the first through third tiers of compressed cobblestone, the ancient altar product `MOMOTECH_NONE`, and `MOMOTECH_NONE_GENERATOR`, `MOMOTECH_CREATIVE_ITEM_GENERATOR`, `MOMOTECH_UNCONTROLLABLE_EMPTY_`, and `MOMOTECH_EMPTY_SHELL_GENERATOR`.
2. Try `MOMOTECH_STONE_GENERATOR_I` and `MOMOTECH_MAGNETIZE` (iron block in slot 10, `MOMOTECH_REAL_MAGNET` from slot 16); check all-in-one output rates, output-full shutdown, and power-loss pauses.
3. Check the quantum chain: right-click quantum at overworld Y≥250 and confirm that one is consumed and entangled quantum drops; then check the box opener, random quantum generator, and the slot layout and per-block progress of the eternal miner.
4. Check cargo input/output, chunk unload/reload, break-drop recovery, and menu data after a server restart.
5. Focus regression on ancient-altar `localizedName` detection, legacy ChestMenu clicks/dragging, synchronous tickers, and restart persistence. The quantity constructor consumes the whole tray, so do not use valuable materials while testing.

## Repository structure

- `PORT.md` — full port notes, per-entry behavior, differences, and known gaps.
- `src/main/java/port/momotech/` — 9 Java 8 source files: plugin entry point, machine menus/processing, all-in-one machines, quantum, electromagnetism, numbers, rules, and replication.
- `src/main/resources/plugin.yml` — plugin descriptor: name `MomoTech`, version `9-legacy.2`, dependency `Slimefun`.
- `src/main/resources/advanced.txt` — second-round content and recipe dependency data, read at startup.
- `src/main/resources/config.yml` — defaults for the copier's external-item switch and blacklist.
- This repository has no standalone build script; it is built by the core's `build.py`.

## Scope and limitations

This port is still incomplete. It does not include the rule pickaxe, dedicated armor, some tool/listener effects, geographical mining, some ore/template/mob devices, wood/plants, salt ore, uranium purification, repair, teleportation, and more; there is no self-update, research system, or full original item-group/recipe preview page, and modern saves or PDC data are not migrated directly.

- 1.12 has no RGB, modern heads, or modern textures: compressed netherite uses a nether star instead of an ingot, lapis uses dye data 4, machines use stable solid blocks, the stone random pool omits deepslate, and tools are downgraded to diamond; when the old core lacks `ENERGIZED_CAPACITOR`, `CARBONADO_EDGED_CAPACITOR` is used instead. Names, colors, lore, and groups are simplified.
- Old worlds have no negative height. The original Y≥520 and Y=-64 cross-world drops, forced death, and permanent attribute changes are replaced by survivable interactions; random quantum and entangled quantum no longer kill on right-click or change attributes, the quantum pickaxe gives a short speed boost, and the cleaner removes only the relevant potion effects; random quantum moves per slime tick and no longer clears unrelated player items.
- Puzzles do not consume failed materials and do not overwrite full output; slot comparison uses the old `isSimilar`; stone storage additionally accepts cargo. Machine durations follow the old core's slime tick and are not guaranteed to match modern wall-clock speeds; the old EnergyNet int limit applies per network, so split very large endgame power setups.
- Validation recorded in [PORT.md](PORT.md) is mainly static checks of the original archive, interface signatures, and registration paths, and does not cover every in-game behavior. Verify core compatibility on a test server with the checklist above before deployment.

## Links

- [Slimefun 1.12.2 Bridge core](https://github.com/Cham114/slimefun-1.12.2-bridge)
- [PORT.md](PORT.md) — full port notes and known gaps
