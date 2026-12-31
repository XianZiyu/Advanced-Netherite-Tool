# Advanced Netherite Tool

An addon mod for [Advanced Netherite](https://github.com/Autovw/AdvancedNetherite) that adds 13 new mount armors: horse armor, wolf armor, and nautilus armor in four Advanced Netherite tiers (Netherite-Iron, Netherite-Gold, Netherite-Emerald, and Netherite-Diamond).

## Requirements

- Minecraft **26.4.1**
- **NeoForge** 26.4.1.5-beta or compatible
- **Advanced Netherite** 2.4.5+ (required)
- JEI is optional; an optional recipe display plugin is included

## Items

All items are added to the **Advanced Netherite** creative tab in registration order.

### Horse Armor

| Item | Abilities |
| --- | --- |
| Netherite-Iron Horse Armor | Walk on water |
| Netherite-Gold Horse Armor | Walk on lava; immune to fire damage |
| Netherite-Emerald Horse Armor | Fully charged jumps; triple jump; immune to fall damage |
| Netherite-Diamond Horse Armor | All of the above abilities |

### Wolf Armor

| Item | Abilities |
| --- | --- |
| Netherite Wolf Armor | Base armor |
| Netherite-Iron Wolf Armor | Pacifies Phantoms; negates damage of 1 or less |
| Netherite-Gold Wolf Armor | Pacifies Piglins; immune to fire damage |
| Netherite-Emerald Wolf Armor | Pacifies Endermen; immune to magic damage |
| Netherite-Diamond Wolf Armor | All wolf armor abilities; durability loss per hit is fixed at 1 |

### Nautilus Armor

| Item | Abilities |
| --- | --- |
| Netherite-Iron Nautilus Armor | Pacifies Drowned; reflects thrown tridents while ridden |
| Netherite-Gold Nautilus Armor | Pacifies Guardians near the rider; rider is immune to Mining Fatigue |
| Netherite-Emerald Nautilus Armor | Removes dash cooldown; +50% swim and dash speed |
| Netherite-Diamond Nautilus Armor | All nautilus armor abilities |

Hold **Shift** while hovering over an item to view tooltip ability details (can be disabled in the client config).

## Crafting

All mount armors are made in a **Smithing Table** using the vanilla Netherite Upgrade Smithing Template:

- Vanilla horse armor / nautilus armor + the matching Advanced Netherite upgrade material
- Vanilla wolf armor + netherite material to make Netherite Wolf Armor, then upgrade tier by tier
- Each tier can be upgraded to the next tier with the matching Advanced Netherite upgrade item

Wolf armors can be repaired in an anvil with the matching tier material; one material repairs the armor to full durability.

## Installation

1. Install NeoForge for Minecraft 26.4.1.
2. Put Advanced Netherite and `advanced_netherite_tool-1.0.0.jar` into the `mods` folder.
3. Launch the game.

Works on both client and dedicated server.

## Source, Issues, and License

- Source: https://github.com/XianZiyu/Advanced-Netherite-Tool
- Issues: https://github.com/XianZiyu/Advanced-Netherite-Tool/issues
- License: **GNU General Public License v3.0** (`LICENSE`)

This addon is based on Advanced Netherite by Autovw. Textures are recolored derivatives of Advanced Netherite assets and are distributed under the same GPL-3.0 license.
