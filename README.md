# Minecraft 26.3: The Cartography Update

**Less searching. More exploring.**

A vanilla-inspired quality-of-life mod focused on map organization, navigation, and exploration.

> Project version **26.5** is the mod's own concept/version label; the actual Minecraft target is **26.3**.

## Design pillars
- Preserve the familiar Minecraft visual language.
- Make maps easier to organize without removing the joy of exploration.
- Keep upgrades sequential and preserve all stored data.
- Keep the Netherite tier uncapped by a configured gameplay capacity.

## Implemented foundation
- Fabric mod scaffold targeting Minecraft Java 26.3.
- Registered Map Book item with a persistent custom data component.
- Versioned Map Book codec with validation and payload limits.
- Six Map Book tier definitions and capacity rules.
- Immutable operations to add, find, rename, and remove maps.
- Immutable waypoint add/remove operations with duplicate-name checks.
- Sequential tier-upgrade domain operation that preserves stored entries.
- Cartography Table interaction: hold a Map Book in one hand and its exact next-tier material in the other, then use a vanilla Cartography Table to upgrade it. The material is consumed only after server-side validation; the saved maps and waypoints are retained.
- Six refreshed 32×32 pixel-art Map Book tier textures, sharing one silhouette with only a narrow material-colored rim changed.
- Six matching item models and a Minecraft 26.3 minecraft:select item definition.
- Map Book tier data is mirrored into minecraft:custom_model_data strings, so the correct material-rim texture is selected when the book tier changes.
- Initial client-only Map Book index screen, opened by right-clicking the book.
- Paginated Map Book index with selectable map rows (6 per page), selected-map scale, waypoint count, up to three waypoint coordinate entries, rename input, and remove-from-book action.
- Live filled-map preview rendered with Minecraft's map renderer when the map data is available in the current client world.
- Server-validated map import from the hand opposite the Map Book; the source map is not consumed and the player receives a result message.
- English labels and automated metadata/resource checks for the client entrypoint.

## SeakR wildlife and biome: Verdant Grove
- Wayfinder recolored with a SeakR palette: deep forest teal, emerald, cyan highlights, and restrained violet accents.
- Wayfinder drops 1–2 Verdant Leaves instead of ink-related loot.
- Wayfinders can now breed with Sweet Berries; the breeding AI and juvenile parent-following behavior are both registered; parent-following now has priority over ordinary wandering, so young Wayfinders stay with adults more reliably. Adults flee more quickly when startled, juveniles cannot trade, and map trades are centred on the Wayfinder's own location. Their head and leaf crest also have more subtle idle motion, while independently animated ears flick and tilt subtly as they listen; both ears and the animated leaf crest are attached to the head hierarchy, so they follow its gaze naturally.
- The Wayfinder model now includes an animated leaf-tipped tail, gentle idle movement, and a subtle body bob while walking; the tail follows the body's gait with a slight phase delay.
- Glow Blossom patches now use 40 placement attempts across a wider 8-block spread, with five patch origins per chunk attempt, adding more varied cyan-green accents through the grove floor.
- Added a separate vanilla Fern undergrowth feature with its own configured and placed feature, giving the grove a second ground-level plant silhouette.
- The Wayfinder now has a dedicated 64×64 SeakR woodland texture with separated model UV regions, a dark facial mask, luminous eyes, leaf crest, and tail markings. Its atlas was redrawn with a restrained woodland palette, clearly separated UV regions, and native-resolution hard pixel edges; no smoothing or resampling is used.
- All custom block and Wayfinder textures explicitly disable blur and texture clamping through `.png.mcmeta` metadata; pixel-art assets must be authored at native resolution and enlarged only with nearest-neighbor sampling (never bilinear/bicubic scaling or blur filters).
- One paper now trades for a map; each adult Wayfinder has an individual five-minute trade cooldown. Each trade has a 50% structure-map roll. The Wayfinder checks supported destinations in a randomized order—Trial Chambers, Ancient Cities, Mineshafts, Desert Pyramids, Jungle Temples, Warm Ocean Ruins, Ocean Monuments, Woodland Mansions, and buried treasure—and creates a map centred on the first nearby match with its matching vanilla marker. This avoids wasting the structure-map roll just because one randomly selected structure type is absent nearby. If none of the supported structures is found within the search radius, it falls back to the existing randomized-area map. Structure-map search radius (128 chunks), ordinary-map offset (±512 blocks), and zoom range (levels 1–3) are defined as named constants for straightforward balancing. Structure-map zoom and ordinary map zoom are randomized.
- Added the uncommon SeakR Verdant Grove biome through TerraBlender's 26.3 biome-region API.
- Added a Verdant wood family (log, wood, stripped log, stripped wood, planks, stairs, and slabs) and a Verdant stone masonry family (polished, chiseled, brick, cracked brick, mossy brick, multiple stair/slab variants, and a wall), alongside the original grove blocks.
- Replaced all grove block textures with detailed 32×32 pixel art in the SeakR palette.
- Verdant Log now uses an axis-aware pillar blockstate, with separate bark and 32×32 end-grain textures so logs orient correctly when placed horizontally or vertically.
- Added a randomized vertical material-rule gradient that blends vanilla Stone into Verdant Stone between Y=42 and Y=18, while preserving the bedrock floor.
- Added a custom Verdant tree configured feature and placed feature, plus moss and glow-blossom ground decoration.
- Added a second, taller and narrower Verdant tree variant alongside the original broad-canopy tree, creating more varied grove silhouettes.
- Increased moss patch attempts and patch frequency to create more continuous, naturally scattered forest-floor coverage.
- The biome has deep teal water/fog, emerald vegetation tints, a subdued cave-like ambient mood, and Wayfinder spawns.
- Added matching pixel-art block textures, blockstates, models, loot tables, and English names.

## Still in development
- Full multiplayer editing synchronization for every Map Book action beyond the implemented server-validated map import.
- Dedicated preview/confirmation screen for Cartography Table upgrades (the current flow upgrades immediately after a valid table interaction).
- Live-client verification of screen layout, map preview, and tier-specific item appearance.
- Registered Map Pin item with a basic iron-ingot crafting recipe (its current icon is a temporary vanilla placeholder).
- Map Pin waypoint placement, custom 32×32 icon, dye colors, and waypoint sharing.
- Inventory sorting, bundle improvements, and decorative map blocks.
- Advancements and multiplayer behavior.

## Build and release status
GitHub Actions runs gradle clean build on pushes and pull requests. A successful CI build confirms compilation and automated tests; it does not by itself confirm that every feature works in a live Minecraft client.

The Map Book foundation is buildable, but the full Cartography Update concept is not yet feature-complete. Inventory sorting, bundle improvements, decorative map blocks, complete waypoint gameplay, advancements, and Cartography Table upgrades remain outside the current playable scope. See the roadmap (docs/ROADMAP.md) and Map Book specification (docs/MAP_BOOK_SPEC.md) for scope and progress.
