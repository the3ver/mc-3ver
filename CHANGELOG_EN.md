# Changelog

All notable changes to the **WorldExplorerMod (mc-3ver)** project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.13.21] - 2026-12-29

### ✨ Added
* **Pear Tree Dragon:** A grown dragon with an owner automatically attacks the monster that hit its owner (melee or projectile). It never targets players or animals, and a pear calms it down again.
* **Pear Tree Dragon (Owner Safety):** The dragon never retaliates against its owner (an ongoing fight against a monster continues undisturbed), and the owner's sword sweep attack spares the dragon.

### 🔧 Changed
* **Pear Tree Dragon (Stats):** Higher health and attack damage scaling linearly with pears eaten — baby (0 pears) 24 health / 5 damage (previously 16 / 3), grown (64 pears) 60 health / 10 damage. Existing dragons automatically receive the new base values on load.

## [0.13.20] - 2026-12-28

### 🔧 Changed
* **Pear Tree Dragon:** It grows more slowly and is only fully grown after 64 pears, previously 12.

## [0.13.19] - 2026-12-23

### ✨ Added
* **Pear Tree Dragon:** Small, peaceful dragon with leaf wings that lives in the crown of old pear trees. Only about one in four old pear trees has one. Pears lure it down and feeding heals it; hit it and it bites back until a pear calms it. After 12 pears it is fully grown: golden instead of green, 2.5 times the size, with a long neck and wide wings; put a saddle on it and you can fly on its back. Dye colors its neck crest and leaf edges. It belongs to the player who fed it the last pear; only they can saddle, ride, dye and shear it. Only appears in newly generated chunks. Spawn egg in the creative inventory.

## [0.13.13] - 2026-12-21

### 🔧 Changed
* **Dependencies:** Fabric API 0.170.0+26.3.

## [0.13.12] - 2026-12-03

### 🔧 Changed
* **Dependencies:** Fabric API 0.169.4+26.3, Fabric Loom 1.20.2.

## [0.13.11] - 2026-12-02

### ✨ Added
* **Sonic Sword:** Can be enchanted at the enchanting table like other swords (Sharpness, Sweeping Edge, Fire Aspect, Unbreaking, etc.).

## [0.13.10] - 2026-11-30

### 🔄 Changed
* **Fabric API / Loom:** Fabric API updated to 0.166.2 and Fabric Loom to 1.19.6 for Minecraft 26.3.

## [0.13.9] - 2026-11-28

### 🎨 Changed
* **Villager women:** The bust sits one pixel higher; lower it looked like a sign hanging from the neck.

## [0.13.8] - 2026-11-28

### ✨ Added
* **Villager women:** Hands on the hips, a hinted bust and a shorter nose. When a woman holds an item she crosses her arms as before.

## [0.13.7] - 2026-11-28

### ✨ Added
* **Villager women:** A narrower waist with the skirt flaring out as hips. Base skin, biome and profession clothes still fit the figure.

## [0.13.6] - 2026-11-27

### ✨ Added
* **Villager women:** Two more looks: blonde pigtails with a teal dress, and a dark bun with a flower and a blue dress. The UUID picks the look.

## [0.13.5] - 2026-11-27

### 🐛 Fixed
* **Villager women:** Long hair and braid turn with the head again instead of sticking out behind it like a board.

## [0.13.4] - 2026-11-26

### 🎨 Changed
* **Transport flame:** The flame now stands on a round cobblestone plate and shows in 3D in the inventory.

## [0.13.3] - 2026-11-26

### 🎨 Changed
* The baker's trading screen uses female level names; in English only Journeyman becomes Journeywoman.

## [0.13.2] - 2026-11-26

### 🎨 Changed
* The baker wears round brass glasses. The lenses are open, so her pale green eyes still show.

## [0.13.1] - 2026-11-26

### 🐛 Fixed
* The baker's chef hat covered her eyebrows and eyes. It now sits two pixels higher, so her pale green eyes show.

## [0.13.0] - 2026-11-25

### ✨ Added
* **Village women:** Half of all villagers are women, with their own face, pale green eyes, long hair, a braid and a skirt (details in 0.12.1 to 0.12.4).
* **Baker:** New profession for village women only, job site **Baking Oven** (5 bricks, furnace, 3 cobblestone). Trades baked goods, pears, golden pears and the new **Pear Cake** (8 hunger).
* **Bakery:** Villages of all five types can have a bakery with a baking oven, brick chimney and a chest of baked goods (details in 0.12.5).

### 📚 Documentation
* README and website describe village women, the baker, the bakery, the baking oven and pear cake, with recipes.

## [0.12.5] - 2026-11-25

### ✨ Added
* **Bakery:** Villages of all five types (plains, desert, savanna, snowy, taiga) can now have a bakery, as often as a butcher shop. Inside: baking oven with a brick chimney, counter, barrels, hay bales and a chest with bread, wheat, cookies, pears and sometimes pear cake. An unemployed village woman from the village becomes its baker.
* To try it: `/place template mc3ver:village/plains/houses/plains_bakery` (or `desert`, `savanna`, `snowy`, `taiga` instead of `plains`).

### 🔧 Internal
* `BakeryLayoutLogic` describes the floor plan, datagen (`BakeryStructureProvider`) writes the NBT structures.
* New client game test `BakeryClientGameTest` checks the five house pools and places every bakery.

## [0.12.4] - 2026-11-25

### 🎨 Changed
* Village women now have pale green eyes instead of bright green.

## [0.12.3] - 2026-11-25

### 🎨 Changed
* Village women, and so bakers, have bright green eyes.

## [0.12.2] - 2026-11-25

### ✨ Added
* **Baker:** A new profession for village women. Her job site is the **Baking Oven** (recipe: 5 bricks on top and the sides, a furnace in the middle, 3 cobblestone at the bottom). Male villagers ignore the oven.
  * Trades: wheat, sugar, eggs, cocoa beans and honey bottles for emeralds; bread, pears, cookies, pumpkin pie, cake, pear cake and golden pears for emeralds.
* **Pear Cake:** Restores 8 hunger. Recipe: 3 pears on top, sugar, egg, sugar in the middle, 3 wheat at the bottom. Master bakers sell it too.

### 🔧 Internal
* New client game test `BakerClientGameTest`: a man next to the oven stays unemployed, a woman becomes a baker and offers baker trades.

## [0.12.1] - 2026-11-25

### ✨ Added
* **Village women:** Half of all villagers are now female, with their own face, long hair, a braid with a hair ribbon and a skirt. This includes babies and villagers in existing worlds. The UUID decides who is female; zombification and curing keep it.

### 🔧 Internal
* Resource tests share the `TestResources` helper.
* New client game test `VillagerWomanClientGameTest` checks the flag, its sync to the client and curing.

## [0.12.0] - 2026-11-07

### ✨ Added
* **Sonic Sword:** A purple, black and pink sword with 8.5 damage. Recipe: diamond sword in the middle, amethyst shards above and below, 6 obsidian on the sides.
  * **Sonic wave:** Hold right click and release. Mobs within 3 to 6 blocks take 1.5 to 4 damage and are paralysed for 1 to 3 seconds.
  * **Sonic beam:** Hold left click and release. Everything on a line of 8 to 16 blocks takes 1 to 2 damage and is thrown far away. A short click is still a normal sword hit.
  * Both need half a second of charge and cost 1 durability. A bar under the crosshair shows the charge. While holding the sword you do not mine blocks.

### 🔧 Internal
* New client game test `SonicSwordClientGameTest` presses real keys and checks the beam, the wave and that blocks stay in place.

## [0.11.0] - 2026-11-07

### 🔄 Changed
* **Explorer tent shape:** The tent now has low side walls and a steep gable roof with a sharp ridge and overhanging eaves, like a classic canvas wall tent. The ridge rises half a block above the tent, so a third block above the middle row must be free. The lantern hangs from the ridge above head height.
* **Guy lines:** Each side of the tent now has four guy lines running from the eave to wooden stakes in the ground, instead of one at each corner. The two middle lines run straight out, the corner lines angle away from the tent. At the front and back, one line runs from the ridge end to a stake in front of or behind the tent. If a stake finds no ground or is blocked when the tent is pitched, that line is left out instead of floating in the air.
* **Tent back wall:** The back wall now stands at the rear outer edge, and the roof overhangs both gables only slightly. This makes the tent one row longer inside.
* **No grid when aiming:** The tent canvas and the open entrance flap no longer show a selection outline when targeted. For the furnace, chest and crafting table, the outline now ends at the visible side wall instead of poking through the roof.

### 🔧 Internal
* The tent's blockstates and models are generated by `./gradlew runDatagen` from templates in `src/datagen/resources/tent`; `TentRoofLogic` describes the roof cross-section.

## [0.10.1] - 2026-11-06

### 🐛 Bug Fixes
* **Transport map name:** with a full inventory, the new map dropped to the ground when placing a Transport Flame and missed the name you typed. Maps lying on the ground around the flame now get the name too.

## [0.10.0] - 2026-11-01

### ✨ Added
* **Fallen pears:** pears lie scattered under the trees of the Pear Grove. Right-click or break one to get a pear; Silk Touch keeps the block so you can place it yourself.
* **Pear blossom:** new white-pink flower that only grows around the old pear tree. Bees visit it, it fits in a flower pot and crafts into pink dye.
* **Golden pollen:** a few golden pollen grains drift through the air of the Pear Grove.

### 🔄 Changed
* **Pear trees in the grove:** trees vary in size. Besides the usual pear tree, taller ones with a wide crown and ones with one or two branches grow.
* **Clearing deep in the forest:** the old pear tree now only grows in large groves, at least 64 blocks from the edge. Large pear trees with several branches ring its clearing.
* **Leaf tones:** pear trees now differ more clearly: some crowns are lighter and more yellow, others darker and deep green.

## [0.9.0] - 2026-10-31

### ✨ Added
* **Pear Grove biome:** rare new overworld biome around the pear tree, warm golden-green with turquoise water and meadow music. It replaces Forest and Flower Forest in a rare TerraBlender region. Find it with `/locate biome mc3ver:pear_grove`.
* **Zones:** single pear trees at the edge, groups of 3 to 5 further in, a dense forest with ferns and patches of coarse dirt and podzol inside. Zones follow the distance to the biome edge, so they fit any grove shape.
* **Plants:** pear leaf bushes. An own flower mix of dandelion, oxeye daisy, cornflower and poppy, densest on the open meadow.
* **Grove heart:** at the deepest point of the grove stands an old pear tree with a 2×2 trunk, a wide, light crown, thick roots and bee nests. A ring of dense forest surrounds it. Next to it lie a small pond with a clay bed, gravel rim and lily pads, a spring on a mossy rock, moss, mushrooms and stepping stones. Find it with `/locate structure mc3ver:pear_grove_heart`.
* **Chest at the old tree:** between the roots stands a chest with pears, saplings, honeycomb and bone meal. Rarely it also holds a golden pear, a friendship stone, a wind wand or a lightning wand.
* **Garden walls:** at the grove edge, rare remains of ruined cobblestone walls recall an old orchard.
* **Leaf shades:** pear trees are slightly lighter or darker depending on location.

### 🔄 Changed
* **New dependency:** the mod now also requires **TerraBlender** (26.3.0.0.9 or newer), on client and server.

### 🐛 Bug Fixes
* **Pear leaves:** the leaves use the gray oak leaves texture but had no tint and looked gray. They now take the biome foliage color, also as an item in the inventory.

### 🔧 Internal
* Grove logic lives in classes testable without the game: `GroveShapeLogic` (depth, heart), `GroveZoneLogic` (zones, density), `OldPearTreeLogic` (heart blueprint), `GardenWallLogic`.
* `runServer` takes console commands from standard input, for scripted world generation tests.
* Spec and plan are in `tasks/birnenhain-spec.md` and `tasks/birnenhain-plan.md`.

---

## [0.8.2] - 2026-10-31

### 🐛 Bug Fixes

- The welcome message showed another mod's version (e.g. `v5.1.20+5af7744b5d` from fabric-dimensions-v1): all mods share one class loader and the first `fabric.mod.json` was read. The one with id `mc3ver` is now chosen.

## [0.8.1] - 2026-10-31

### 🐛 Bug Fixes
* **Pear wood and explosions:** Pear logs, wood, planks and saplings always dropped when blown up. Now some are lost, like oak.

### 🔧 Internal
* Fabric datagen now generates the loot tables of the pear wood set instead of hand-written files.
* New automated checks: consistent formatting (Spotless), Error Prone, architecture rules (ArchUnit), resource completeness, project rules (Semgrep) and weekly mutation testing (PIT). The version lives only in `gradle.properties`.
* GitHub Actions updated to Node 24 versions. `setup-gradle` stays on v5 because v6 makes caching proprietary under Gradle's terms of use. Dependabot ignores v6.
* Release and Modrinth upload read the Minecraft version from `gradle.properties` instead of a fixed `26.2`.
* Spotless 8.10.4, JUnit 6.1.3, ArchUnit 1.5.1, Error Prone plugin 5.1.1, foojay-resolver 1.0.0.
* `runClient` starts with the fixed player name `Frank`. Since 26.3 a singleplayer world belongs to a fixed player UUID; changing dev names lost inventory and position.

---

## [0.8.0] - 2026-10-31

### ✨ Added
* **Minecraft 26.3:** The mod now runs on Minecraft 26.3 with Fabric Loader 0.20 and Fabric API 0.165. Version 0.7.1 stays available for Minecraft 26.2.

### 🐛 Bug Fixes
* **Transport map:** On 26.3 the map showed the purple-black missing texture in the inventory because vanilla removed the `filled_map_markings` texture. The model now uses only `filled_map`. A new test checks that every texture and parent model our models reference exists.

### 🔧 Internal
* Pear tree worldgen moved to the new `worldgen/feature` format, loot tables to the new condition format (`condition`, `modifier`).
* Pear tree items get composting and fuel through the new item components, stripping through Fabric API's `BlockTransformerHelper`. Burn times and compost chances are unchanged.
* Gradle 9.8.2 and Loom 1.19.3. Branch `mc/26.2` keeps the 26.2 state.

---

## [0.7.1] - 2026-10-28

### 🐛 Bug Fixes
* **Translated dimension names:** The transport map tooltip showed "Overworld" or "The End" in every language. It now uses the translated names. The friendship stone action bar also shows just the dimension name, for example "Frank: Nether".

### 🔧 Internal
* Cleanup: removed the dead `loot_tables/` folder and two unused classes, one shared base for transport map and friendship stone, one source for the 16 dye colors, client setup split by feature, lightning wand and pear wood registration broken into small steps. Gameplay is unchanged.

---

## [0.7.0] - 2026-10-27

### ✨ Added
* **Friendship Stone:** New item for LAN parties. Sneak + right-click binds an unbound stone to you. It is then called "Friendship Stone of <Name>" and shows a heart icon. Give the bound stone to a friend.
* **Teleport:** Hold right-click for 2.5 seconds to teleport next to the player who bound the stone. Works in the Nether and the End. Cooldown is 30 seconds. Taking a hit during channeling cancels the teleport, and this now applies to the transport map too.
* **Notification:** The player who bound the stone receives a message that someone is coming. If they are offline, nothing happens.
* **Action bar:** While holding the stone, the action bar shows distance in blocks and compass direction to the friend. If the friend is in another dimension, the dimension is shown instead.
* **Revoke:** Sneak + right-click on one of your own bound stones revokes all stones you ever handed out.
* **Recipe:** 4 amethyst shards around an ender pearl make 2 stones. Unbound stones stack to 16.

---

## [0.6.3] - 2026-10-25

### ✨ Added
* **Recover a lost Transport Map:** Keep right-click pressed on the flame with an empty hand for 1.5 seconds. A progress bar above the hotbar shows how far along you are, then you get a free new map linked to this flame in its original color. Players who already carry a map for the flame, also inside a bundle, get no second one.
* **Name on placement:** After placing a flame, a small input field asks for its name. The name appears on the map and on every map recovered later. If you close the field without a name, right-clicking the flame with an empty hand opens it again. The first name is final and only the player who placed the flame may set it. A flame item renamed at the anvil takes over its name directly. After that, renaming works as before only on the map at the anvil.

---

## [0.6.0] - 2026-10-25

### ✨ Added
* **Bonfire:** A large campfire covering a 3x3 area. The woodpile consists of two crosswise layers at the base with eight logs leaning against them in a teepee shape. Five flickering flame tongues rise from the top, the tallest reaching nearly 4 blocks high. They glow fully at night and scale up with distance. While lit, the fire emits light level 15 and deals fire damage.
* **Smoke plume:** Individual smoke puffs rise 64 blocks into the air, growing larger and more transparent as they climb, and drift sideways in the wind. The plume stays visible across the full render distance. Wind shifts slowly over several minutes and is the same for all players.
* **Smoke color:** Right-clicking the fire with any of the 16 dyes colors the plume and puffs. The dye is consumed (not in creative mode). Colors are slightly brightened so dark shades remain visible against the sky. The color is lost when the fire is broken.
* **Controls:** Right-click on flat ground with a free 3x3 area to place the fire already lit. A shovel or water bucket extinguishes it, flint and steel or fire charge relights it. Breaking any block of the fire removes the whole structure and returns the item.
* **Recipe:** Campfire in the center, logs in the corners, coal or charcoal on the sides.

---

## [0.5.7] - 2026-10-25

### ⚖️ Balancing
* **Pear leaves drop like oak leaves:** Saplings (5%), sticks (2%) and pears (0.5%, like apples) now drop as often as from vanilla trees; before, they dropped 2 to 12 times more often. Fortune raises the chances as in vanilla, and Silk Touch harvests the leaves themselves.

---

## [0.5.6] - 2026-10-25

### ✨ New Features
* **White Flag (pacifist mode):** Right-click raises the flag and grants the permanent *Pacifist* effect. Monsters no longer target you and deal no damage, not even through stray arrows or explosions. Right-click again to lower the flag.
* **Breaking the peace:** Attacking a monster while the effect is active removes it and locks the flag for 30 seconds. Hitting animals or players does not break the peace.
* **Recipe:** 3 sticks as a left column, 4 white wool to the right.

---

## [0.5.5] - 2026-10-25

### 🐛 Bug Fixes
* **Rainproof tent roof:** Minecraft did not treat the thin roof ridge as solid, so rain fell onto the sleeping bag. The tent canvas now stops rain, and splashes no longer show through the thin roof from inside.

---

## [0.5.4] - 2026-10-24

### ✨ Tent Makeover
* **Seams and darker roof:** Each canvas panel shows a fold and a stitched seam. The roof is one shade darker than the walls.
* **Hanging lantern:** A lantern hangs under the roof slope above the crafting table and lights the tent with light level 14.
* **Tent flap:** The entrance has a flap in the tent color. Right-click rolls it up or closes it, and a closed flap keeps mobs out. New tents start open.
* **Tent chest:** A 27-slot chest stands on the right next to the foot of the sleeping bag; its lid flips open with the chest sound. Packing moves its contents into the tent item, pitching restores them. Re-dyeing keeps the contents and applies the exact dye color.
* **Stakes and guy lines:** Guy lines at all four corners anchor the tent walls to stakes in the ground.
* **Pennant:** A pennant in the tent color flutters on the front gable, so the tent is easy to spot from afar.

---

## [0.5.3] - 2026-10-24

### ✨ New Features
* **Tent Furnace:** A fully functional furnace sits on the left tent wall next to the foot of the sleeping bag. It uses original furnace textures with a tent-colored back wall, yields experience, and emits light level 13 while burning.
* **Stovepipe:** A dark metal stovepipe with a rain cap extends above the furnace through the sloped roof to the outside. Smoke rises from the pipe whenever the furnace is burning.
* **Tent Packing:** Packing the tent via sneak right-click drops all furnace contents and stored experience. Previously placed tents receive the furnace only after tearing down and rebuilding them.

---

## [0.5.2] - 2026-10-24

### 🐛 Bug Fixes
* **Sleeping in explorer tents:** Sleeping bags now inherit from `BedBlock`. Vanilla no longer wakes players up on the first tick.
* **Home spawn point:** Sleeping in a tent no longer changes the spawn point, neither during the day nor at night. The Fabric API event `EntitySleepEvents.ALLOW_SETTING_SPAWN` prevents spawn overrides and suppresses the chat message entirely.

---

## [0.5.1] - 2026-09-13

### 🔧 Maintenance & Dependency Updates
* **Fabric Loader:** Updated to `0.19.5` (was `0.19.3`).
* **JUnit Jupiter:** Test framework updated to `5.12.2` (was `5.10.2`).
* Verified all mod classes, mixins, and unit tests with Java 25.

---

## [0.5.0] - 2026-09-06

### ✨ Added & Improvements
* **Mobile Explorer Tent (`mc3ver:explorer_tent`):**
  * Deployable shelter designed for wilderness exploration and traveling.
  * **Integrated Sleeping Bag & Crafting Table:** Automatically deploys a sleeping mat and a fully functional crafting table at the head end.
  * **16 Dyeable Colors:** Craftable with any wool color and dyeable with any Minecraft dye.
  * **Custom 3D Geometry:** Tuned canvas angles with standing room in the central aisle, flush back wall, centered front entrance, and accurate collision shapes.
  * **Packable:** Shift-right-click any tent block to instantly pack up the entire tent back into a single item.
* **Documentation & Recipe Icons:**
  * Updated web documentation with authentic Minecraft inventory textures for all crafting recipes.
  * Added tent recipe card and highlight feature section to documentation page.

---

## [0.4.3] - 2026-09-05

### ✨ Added & Fixed
* **Pear Wood Boats (`mc3ver:pear_boat` & `mc3ver:pear_chest_boat`):**
  * Boats can now be crafted using 5x Pear Planks (`mc3ver:pear_planks`).
  * Pear Chest Boats can be crafted by combining a chest and a pear boat.
  * Full integration with entity and item tags (`#minecraft:boats`, `#minecraft:chest_boats`, `#minecraft:boat`), furnace fuel (60 seconds), and dispenser behavior.
  * Custom pixel-art textures and client-side boat renderers.

---

## [0.4.2] - 2026-09-05

### ✨ Improvements & Bug Fixes
* **Bundle Support for Transport Maps:**
  * Transport Maps now have a max stack size of 64 (consistent with vanilla maps).
  * Each Transport Map now occupies only 1/64 of a bundle, allowing up to 64 maps to be stored together inside a single bundle.
* **Smart Re-linking of Transport Maps:**
  * Breaking and placing a Transport Flame no longer creates redundant or useless duplicate maps.
  * Any extinguished Transport Map in the player's inventory (including inside Bundles) automatically re-links to the newly placed flame while preserving its original color and ID.
  * A new map is only granted if the player no longer has the old map in their possession.

---

## [0.4.1] - 2026-09-05

### ✨ Added
* **Golden Pear / Explorer's Pear (`mc3ver:golden_pear`):**
  * **Consumption Effects:**
    * **Jump Boost II** for 60 seconds &rarr; enables **Triple Jump**!
    * **Speed II** for 60 seconds for high mobility.
    * **Slow Falling I** for 45 seconds to prevent fall damage.
  * **Food Properties:** 4 nutrition (2 hunger shanks), 1.2 saturation modifier, edible even when full (`alwaysEdible`).
  * **Item Rarity:** `RARE` (aqua item name).
  * **Crafting Recipes:**
    * Shaped recipe: 1x Pear in center surrounded by 8x Gold Ingots.
    * Shapeless recipe: 1x Pear + 8x Gold Ingots anywhere in the crafting grid.
* **Expanded Mobility Mechanics (Triple Jump):**
  * Players with Jump Boost (`MobEffects.JUMP_BOOST`) can perform up to 2 extra mid-air jumps (Double Jump & Triple Jump).
* **Website & Recipe Documentation:**
  * Added Golden Pear crafting table recipe visualization to GitHub Pages.

---

## [0.4.0] - 2026-09-05

### ✨ Added
* **Complete Pear Wood Set (Swiss Pear Wood Aesthetic):**
  * **8 New Blocks & Items:**
    * **Pear Stairs (`mc3ver:pear_stairs`)**
    * **Pear Slab (`mc3ver:pear_slab`)**
    * **Pear Fence (`mc3ver:pear_fence`)**
    * **Pear Fence Gate (`mc3ver:pear_fence_gate`)**
    * **Pear Door (`mc3ver:pear_door`)** with stylish window cutout
    * **Pear Trapdoor (`mc3ver:pear_trapdoor`)**
    * **Pear Pressure Plate (`mc3ver:pear_pressure_plate`)**
    * **Pear Button (`mc3ver:pear_button`)**
  * **9 Bespoke 16x16 Pixel-Art Textures:**
    * Refined, warm Swiss pear wood color palette for planks, logs, stripped logs, doors, and trapdoors.
  * **Full Wood System Integration:**
    * Crafting recipes for all blocks and items.
    * Integrated into all standard Minecraft block and item tags (`wooden_doors`, `wooden_stairs`, `wooden_slabs`, `wooden_fences`, `fence_gates`, etc.).
    * Accurate loot tables and acoustic block sound types.
* **Visually Distinct Pear Sapling (`mc3ver:pear_sapling`):**
  * Dedicated 16x16 pixel-art texture featuring the distinct foliage shade of mature pear trees and unique pear-shaped crown to easily tell them apart from oak saplings.
* **Website & Crafting Documentation:**
  * Added visual workbench crafting recipe grids for Transport Flame, Wind Wand, and Chain Lightning Wand on GitHub Pages.

---

## [0.3.0] - 2026-09-03

### ✨ Added
* **Chain Lightning Wand (`mc3ver:lightning_wand`):**
  * **Chain Lightning Attack:** Strikes the targeted entity and chains to up to 4 additional living mobs within an 8-block radius.
  * **Hold-to-Charge Mechanic:**
    * Holding right-click charges the wand for up to 5 seconds (100 ticks).
    * Dynamic spark particles and rising electric crackle audio during charge-up.
    * Damage scales from **8.0 HP** (4 hearts) up to **24.0 HP** (12 hearts, 3x multiplier).
    * Durability loss scales linearly from 1 to 5 points.
  * **Authentic Lightning Effects (`thunderHit`):**
    * Creepers transform into **Charged Creepers** with electric blue energy aura.
    * Pigs transform into **Zombified Piglins**, villagers into **Witches**, and mooshrooms switch brown/red variants.
  * **Block Ignition & Interaction:**
    * Rays hitting flammable blocks (wood, foliage, wool, fences, etc.) ignite them in fire.
    * Extinguished campfires and candles are ignited.
    * TNT is instantly primed.
    * Lightning does not chain further from inanimate blocks.
  * **Crafting Recipes:**
    * Shaped: Lightning rod at top center, flanked by 2 amethyst shards, with a copper ingot and stick below.
    * Shapeless: Lightning rod, copper ingot, stick, and 2 amethyst shards in any configuration.
  * **Visuals & Audio:**
    * Custom 16x16 pixel-art texture and handheld item model.
    * Multi-part custom soundscape (charging hum, thunderclap, lightning strike, electric sparks).
* **Wind Wand (`mc3ver:wind_wand`):**
  * Unleashes focused bursts of compressed wind against foes with gust particles and punchy knockback sound effects.
  * Added shaped and shapeless crafting recipes.
* **Localization:** Complete German (`de_de.json`) and English (`en_us.json`) translations for all new items and messages.

---

## [0.2.1] - 2026-08-29

### 🐛 Fixed
* Dimension teleportation stability improvements.
* Release workflow bugfixes.

---

## [0.2.0] - 2026-08-29

### ✨ Added
* **Transport Flames & Teleportation Cards:**
  * Placing a Transport Flame automatically generates a linked teleport card in player inventory.
  * 2.5-second channeling safely teleports player back to the flame across dimensions (Overworld, Nether, The End).
* **Pear Tree:**
  * Pear wood logs, stripped logs, planks, leaves, and saplings.

---

## [0.1.1] - 2026-08-27

### 🔄 Changed
* Double jump particle effect optimizations.

---

## [0.1.0] - 2026-08-26

### ✨ Added
* **Double Jump:** Mid-air jump boost with localized wind burst effects.
* **Welcome Message:** Server/world join welcome notification displaying mod name and version.
