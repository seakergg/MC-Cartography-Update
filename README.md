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
- Registered Map Book item with a persistent custom data component.
- Versioned Map Book codec with validation and payload limits.
- Six Map Book tier definitions and capacity rules.
- Immutable operations to add, find, rename, and remove maps.
- Immutable waypoint add/remove operations with duplicate-name checks.
- Sequential tier-upgrade domain operation that preserves stored entries.
- Six refreshed 32×32 pixel-art Map Book tier textures, sharing one silhouette with only a narrow material-colored rim changed.
- Six matching item models and a Minecraft 26.3 minecraft:select item definition.
- Map Book tier data is mirrored into minecraft:custom_model_data strings, so the correct material-rim texture is selected when the book tier changes.
- Initial client-only Map Book index screen, opened by right-clicking the book.
- Paginated Map Book index with selectable map rows (6 per page), selected-map scale, waypoint count, up to three waypoint coordinate entries, and a remove-from-book action.
- English labels and automated metadata/resource checks for the client entrypoint.

## Still in development
- Selecting a map and rendering its actual map preview.
- Rename control and actual filled-map preview in the Map Book screen.
- Converting real Minecraft filled-map stacks into stored map entries.
- Cartography Table upgrade interaction and ingredient consumption.
- Live-client verification of screen layout and tier-specific item appearance.
- Registered Map Pin item with a basic iron-ingot crafting recipe (its current icon is a temporary vanilla placeholder).
- Map Pin waypoint placement, custom 32×32 icon, dye colors, and waypoint sharing.
- Inventory sorting, bundle improvements, and decorative map blocks.
- Advancements and multiplayer behavior.

## Build and release status
GitHub Actions runs gradle clean build on pushes and pull requests. A successful CI build confirms compilation and automated tests; it does not by itself confirm that every feature works in a live Minecraft client.

The project is not yet a complete playable feature release. See the roadmap (docs/ROADMAP.md) and Map Book specification (docs/MAP_BOOK_SPEC.md) for scope and progress.
