# Minecraft 26.5: The Cartography Update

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
- Registered Map Book item with a persistent custom data component and a survival crafting recipe (eight paper around one leather).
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
- Paginated Map Book index with selectable map rows (6 per page), selected-map scale, waypoint count, up to three waypoint coordinate entries, rename input, and remove-from-book action. Rename and removal are validated on the server and synchronized back to the held book.
- Live filled-map preview rendered with Minecraft's map renderer when the map data is available in the current client world.
- Server-validated map import from the hand opposite the Map Book; the source map is not consumed and the player receives a result message.
- Server-authoritative inventory sorting with component-safe stack merging and separate main-inventory/hotbar controls.
- Seven data-driven advancements: the full six-tier Map Book progression (including the hidden Netherite tier) and Map Pin acquisition.
- Craftable Map Stand and Map Shelf with custom 3D geometry, matching outline/collision shapes, block/item models, loot tables, and self-drop behavior.
- Craftable Map Frame item that places a vanilla Item Frame, so filled maps display with native map rendering, rotation, and save behavior.
- Expanded readable Bundle contents tooltip listing up to six stored stacks while retaining the vanilla visual preview and capacity bar.
- English labels and automated metadata/resource checks for the client entrypoint.

## Still in development
- Full multiplayer editing synchronization for every Map Book action beyond the implemented server-validated map import.
- Dedicated preview/confirmation screen for Cartography Table upgrades (the current flow upgrades immediately after a valid table interaction).
- Live-client verification of screen layout, map preview, and tier-specific item appearance.
- Registered Map Pin item with a custom 32×32 pixel-art icon and an iron-ingot crafting recipe.
- Reusable Map Pin waypoint placement: hold a Map Book in the other hand, use the pin, select the exact destination map in the picker, and confirm. The server validates the selected entry and records the player's current position. An anvil custom name becomes the waypoint name, and the pin's dye color is preserved.
- Share a selected waypoint with an online player. The server verifies the sender's held Map Book, the selected map and waypoint, and the recipient's matching held Map Book before adding the waypoint and synchronizing the recipient's inventory.
- Clearer bundle extraction/selection controls beyond the retained vanilla Bundle interactions.
- Event-backed advancements for waypoint placement and inventory sorting, plus multiplayer behavior.

## Build and release status
GitHub Actions runs gradle clean build on pushes and pull requests. A successful CI build confirms compilation and automated tests; it does not by itself confirm that every feature works in a live Minecraft client.

The Map Book foundation is buildable, but the full Cartography Update concept is not yet feature-complete. Live-client verification and release packaging remain outside the current verified scope. Waypoint sharing is implemented as a server-validated transfer into the recipient's held Map Book, provided it already contains the same map ID. Map imports, waypoint placement, upgrades, inventory sorting, and Map Book edits are processed server-side. The Map Frame deliberately delegates map rendering and rotation to Minecraft's vanilla Item Frame entity instead of duplicating that system. The vanilla Bundle's normal extraction/selection behavior is retained; the mod adds a readable contents tooltip without changing its capacity. The tier advancement chain and base Map Book recipe are now included. See the roadmap (docs/ROADMAP.md) and Map Book specification (docs/MAP_BOOK_SPEC.md) for scope and progress.
