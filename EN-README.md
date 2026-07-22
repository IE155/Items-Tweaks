![title](images/tite.png)

[![Fabric](https://img.shields.io/badge/Fabric-supported-orange.svg)](https://fabricmc.net)
[![MC](https://img.shields.io/badge/MC-1.21.11-brightgreen.svg)](https://minecraft.wiki/w/Java_Edition_1.21.11)
![Mod](https://img.shields.io/badge/Mod-1.6-blue.svg)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
![Static Badge](https://img.shields.io/badge/build-passing-brightgreen)

[![Chinese README](https://img.shields.io/badge/README-%E4%B8%AD%E6%96%87-red.svg)](README.md)
[![English README](https://img.shields.io/badge/README-English-blue.svg)](EN-README.md)

# Items Tweaks

## Introduction

Items Tweaks is a Minecraft Fabric mod that adds many item adjustments and gameplay mechanics. It enhances the vanilla experience through new item interactions, custom tools, and automation features.

Logs retain their vanilla block behavior and are not affected by any additional gravity mechanic.

---

## Support

> [!IMPORTANT]
> If you like this module, please consider providing your valuable suggestions or descriptions of new features. 99% of new features will be adopted!!

---

## Features

### 1. Cobweb Throwing

Right-click while holding a cobweb to throw it as a projectile. It places a cobweb when it hits an entity or block. When it hits an incomplete block such as grass, flowers, or vines, it replaces that block directly instead of failing to place.

- Launch direction: Player view direction
- Consumption: Uses 1 cobweb per throw in Survival mode
- Replaceable blocks: Grass, flowers, vines, moss carpets, snow, bamboo, and other pass-through or incomplete blocks

<img src="images/1.gif" alt="Cobweb throwing demonstration" width="720" height="405">

### 2. End Portal Frame Eye Removal

Sneak-right-click an End Portal Frame that contains an Eye of Ender to remove the eye.

- Frame change: An End Portal Frame with an eye becomes an empty End Portal Frame
- Drop: Drops 1 Eye of Ender at the frame position
- Portal shutdown: Removes every End Portal block in the 5x5x5 area centered on that frame

<img src="images/2.gif" alt="End Portal Frame eye removal demonstration" width="720" height="405">

### 3. Fireball Trajectory and Landing Preview

This is a client-side rendering feature and does not change fireball behavior on the server.

- **Ghast Fireball Preview**: Predicts the first solid-block hit along the ghast fireball's current straight path within render distance and renders a 3x3 area of red stained glass at the landing position
- **Blaze Fireball Preview**: Calculates the straight trajectory once when the fireball appears and renders it as a red line; the line disappears when the fireball does
- Uses render-camera coordinates so the preview does not shake or drift when the player's view moves

### 4. Hack Vision Client Menu

Press Right Shift to open the Hack Vision menu. It uses a multi-column layout with a dark-gray background and bright-blue highlights. All options only affect the local client.

- **Render**: Individually toggle Blaze Fireball Preview and Ghast Fireball Preview
- **Full Bright**: Enables maximum-brightness night vision
- **No Render**: Optionally hides the Totem of Undying animation, Totem pop particles, explosion particles, the `minecraft:darkness` effect, and the first-person fire overlay
- Controls: Left-click to toggle a module, right-click a module to open its settings, or hold right-click and drag to move the menu
- Scaling and persistence: The menu scales with the window, and all options and the menu position are saved automatically to the client configuration

<img src="images/11.png" alt="Hack Vision menu" width="720" height="405">

### 5. Ghast Fireball Item

Adds a stackable Ghast Fireball item that fires a vanilla ghast fireball when right-clicked.

- Maximum stack size: 64
- Launch effect: Fires a ghast fireball and plays the ghast shooting sound
- High-jump effect: Using it while standing on the ground gives one high jump and cannot be chained into flight in midair
- Consumption: Uses 1 Ghast Fireball per use in Survival mode

<img src="images/3.gif" alt="Ghast Fireball demonstration" width="720" height="405">

### 6. TNT Throwing

Left-clicking air while holding vanilla TNT in the main hand consumes one TNT and throws a primed TNT entity.

- Throwing path: A snowball-style arc rather than straight-line movement
- Trigger condition: Only triggers when left-clicking air, so mining blocks and attacking entities are unaffected
- Consumption: TNT is not consumed in Creative mode

### 7. Chaining Wolves

Right-clicking a wolf with an iron chain simulates lead behavior.

- Tamed wolves: Consumes an iron chain and leashes the wolf to the player
- Untamed wolves: Are not leashed and instead attack the player who used the chain
- Removing the leash: Returns an iron chain rather than incorrectly dropping a vanilla lead

### 8. Tamed Wolf Loot Carrying

Tamed wolves automatically collect all loot dropped by creatures they kill.

- Collection range: Drops from any creature killed by the wolf
- Delivery: When the owner is close to the wolf, the wolf throws its carried loot to the owner one stack at a time
- Safety: A wolf drops any undelivered loot when it dies

### 9. Chainmail Armor Crafting

Adds recipes that use iron chains to craft vanilla chainmail armor.

- Craftable items: Chainmail Helmet, Chainmail Chestplate, Chainmail Leggings, and Chainmail Boots
- Material: Vanilla iron chains

### 10. Precise Harvesting II / III

Adds the Precise Harvesting II and Precise Harvesting III enchanted books, using the vanilla enchanted-book texture. Vanilla Precise Harvesting I remains unchanged and can be upgraded step by step in an anvil.

- Anvil upgrades: Combine two Precise Harvesting I books to make Precise Harvesting II; combine two Precise Harvesting II books to make Precise Harvesting III
- Applicable tools: Precise Harvesting II and III can be applied to swords and pickaxes in an anvil
- Sword effect: Killing creatures with a sword enchanted with Precise Harvesting I, II, or III has a 10%, 20%, or 30% chance respectively to drop that creature's spawn egg
- Pickaxe effect: Mining a spawner with a Precise Harvesting II or III pickaxe always drops the spawner and its configured creature's spawn egg, without dropping experience

<img src="images/4.gif" alt="Precise Harvesting demonstration" width="720" height="405">

### 11. Leaf Litter Auto-Ignition

When more than 256 leaf-litter item entities accumulate in the same block space, fire is automatically created there to burn them. This helps prevent lag from excessive item entities while adding a realistic burning mechanic.

- Check frequency: Every 0.5 seconds
- Trigger threshold: 256 leaf-litter items
- Fire location: The leaf-litter item position

### 12. Obsidian Conversion

- Right-click obsidian with a water bottle to convert it into crying obsidian; the water bottle becomes a glass bottle
- Right-click crying obsidian with a glass bottle to convert it into obsidian; the glass bottle becomes a water bottle
- Allows free conversion between the two obsidian types

### 13. Cobblestone to Obsidian

Right-click cobblestone with black dye to convert it into obsidian. One black dye is consumed in Survival mode.

### 14. No-Cooldown Sweet Berries

Right-click sweet berries to eat them immediately, with no cooldown or eating animation. Works in both Survival and Creative modes.

### 15. Fire Charge Launcher

Right-click a fire charge to launch it as a projectile instead of placing fire. The fire charge travels in your view direction, explodes on impact, deals damage, and creates fire.

- Launch direction: Player view direction
- Explosion effect: Deals damage and creates fire on impact
- Usage: Can be launched at blocks or into the air
- Consumption: Uses 1 fire charge per shot in Survival mode

### 16. Breeze Rod Smelting

Smelt a breeze rod in a furnace to obtain a blaze rod. This provides an alternative way to get blaze rods without travelling to the Nether.

- Input: 1 Breeze Rod
- Output: 1 Blaze Rod
- Experience: 0.7 XP
- Smelting time: 200 ticks (10 seconds)

### 17. Riptide Tridents Without Water

Tridents enchanted with Riptide can be used in any environment, without water or rain. The mod automatically detects a held Riptide trident and permits normal Riptide behavior anywhere.

- Environment: Any environment; water and rain are not required
- Detection: Automatically detects a held trident
- Compatibility: Fully compatible with vanilla Riptide mechanics
- Requirement: The trident must have the Riptide enchantment

### 18. Sodium Grain and Na Sword

- **Sodium Grain**: Shapelessly crafted from a Honey Bottle and Prismarine Crystals; stacks up to 64
- **Na Sword**: Crafted from 2 Sodium Grains and 1 Stick; deals 8 attack damage and has 80 durability
- **Dropped-item water reaction**: A dropped Sodium Grain or Na Sword explodes with End Crystal power after remaining in water or rain for 1.3 seconds; leaving the water resets the countdown
- **Attacking wet targets**: Hitting a target that is touching water or rain immediately causes a reaction explosion and knockback without destroying blocks or dealing explosion damage to other players
- **Wet wielder**: If the wielder is touching water or rain when attacking, the reaction also damages and strongly knocks back the wielder
- **Oxidation damage**: In clear Overworld weather while out of water, the Na Sword loses 1 durability every 40 seconds

### 19. Custom Items

- **Leaf Litter Pickaxe**: Crafted from leaf litter and used to efficiently collect leaf litter
- **Leaf Litter Sword**: A leaf-litter combat weapon with 10 durability
- **Bright Torch**: An enhanced lighting tool (not implemented yet)
- **Ghast Fireball**: A stackable item that fires a ghast fireball on right-click
- **Sodium Grain / Na Sword**: A crafting material and weapon with water-reaction mechanics
- **Precise Harvesting II / III**: Mod enchanted books available in the creative inventory

### 20. Crafting Recipes

- **Eye of Ender Recipe**:
  - Recipe: 1 Ender Pearl + 1 Blaze Rod
  - Output: 2 Eyes of Ender

![](images/image03.png)

- **Obsidian Recipe**:
  - Recipe: 1 Cobblestone + 1 Black Dye
  - Output: 1 Obsidian

![](images/image05.png)

- **Diamond Recipe**:
  - Recipe: 1 Lapis Lazuli + 1 Light Blue Dye
  - Output: 1 Diamond

![](images/image04.png)

- **Oak Planks Recipe**:
  - Recipe: 4 Leaf Litter
  - Output: 1 Oak Planks

![](images/image08.png)

- **String Recipe**:
  - Recipe: 1 Wool of any color
  - Output: 4 String

![](images/image07.png)

- **Leaf Litter Pickaxe Recipe**:
  - Recipe: As shown below
  - Output: As shown below

![](images/image09.png)

- **Item Stacking**: Increases stack limits for several items

![](images/image06.png)

- **Breeze Rod Smelting**: Smelt a Breeze Rod in a furnace to obtain a Blaze Rod

![](images/img10.png)

- **Chainmail Armor Recipe**: Use iron chains in the vanilla armor patterns to craft chainmail armor

---

## Installation

### Requirements

- Minecraft 1.21.11
- Fabric Loader
- Fabric API

### Installation Steps

1. Install Minecraft Fabric Loader
2. Download Fabric API and place it in the `mods` folder
3. Download the Items Tweaks mod jar
4. Place the mod jar in the `mods` folder
5. Launch Minecraft with the Fabric profile

---

## Development and Building

```bash
# Build the mod
./gradlew build

# Run in the development environment
./gradlew runClient
```

The compiled jar is located at: `/build/libs/items-tweaks-1.6.jar`

---

## Contributing

Contributions are welcome! Feel free to submit issues and pull requests.

---


