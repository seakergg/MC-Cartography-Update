# Development roadmap

## Milestone 0 — design baseline
- [x] Record the six Map Book tiers and capacities.
- [x] Define Cartography Table upgrade flow.
- [x] Define data-preservation and atomicity requirements.
- [x] Define minimum texture dimensions and visual constraints.
- [x] Confirm the Minecraft Java 26.3 / Fabric project target.

## Milestone 1 — project scaffold
- [x] Add Fabric Loom project configuration.
- [x] Add mod metadata and entrypoints.
- [x] Register the Map Book item and data component.
- [x] Add resource structure and six 32×32 tier textures.
- [x] Add CI build workflow.

## Milestone 2 — Map Book data model
- [x] Implement versioned, validated book data.
- [x] Implement map entry storage and duplicate detection.
- [x] Implement waypoint serialization.
- [x] Add round-trip and corruption-resistance codec tests.
- [x] Add immutable map and waypoint management operations.
- [x] Add sequential tier progression logic.
- [x] Add regression coverage for all tier capacities, ingredients, progression order, and advancement names.
- [ ] Add migration tests and future-version migration support.

## Milestone 3 — Cartography Table upgrades
- [x] Implement sequential tier validation in the domain model.
- [x] Implement the Cartography Table interaction using the held Map Book and the next required tier material.
- [ ] Implement a dedicated preview and confirmation UI.
- [x] Consume exactly one upgrade ingredient only after successful server-side validation.
- [x] Add automated domain tests for invalid materials, tier order, and data preservation.
- [ ] Verify the full Cartography Table flow in a live Minecraft client.

## Milestone 4 — visuals and player UI
- [x] Produce six 32×32 PNG tier texture assets.
- [x] Refine the six book textures to share one silhouette with a narrow material-colored tier rim.
- [x] Add six matching tier models and component-driven item model selection.
- [x] Synchronize the Map Book tier's custom model data with its saved contents.
- [x] Add automated checks for the six model-to-texture mappings.
- [x] Add a client-only Map Book index screen opened from the held item.
- [x] Add paginated map listing, selectable entries, and a detail pane with waypoint coordinates.
- [x] Add selectable map rows and a detail pane with scale, waypoint count, and waypoint coordinates.
- [x] Add rename and remove controls for the selected map entry.
- [x] Route rename/removal through server-validated payloads and synchronize the held book back to its owner.
- [x] Render the selected vanilla filled map in the Map Book preview pane.
- [ ] Verify the final textures and screen layout in a live Minecraft client.
- [x] Add the initial Map Pin recipe and English language entry.
- [x] Add a survival crafting recipe for the base Map Book.
- [x] Add the six-tier advancement chain, including the hidden Netherite achievement.
- [x] Add the Map Pin acquisition advancement.
- [ ] Add event-backed advancements for waypoint placement and inventory sorting.
- [x] Add a vanilla filled-map metadata adapter using its world MapId and scale.
- [x] Add an in-screen action to import the map from the other hand without consuming it.
- [x] Validate the held Map Book and other-hand map on the server before storing.
- [x] Render actual filled-map previews using Minecraft's map render state.
- [x] Route map imports through a server-validated Fabric payload.
- [ ] Verify the final textures, screen layout, import flow, and waypoint sharing in a live Minecraft client.

## Milestone 5 — wider update features
- [x] Register the Map Pin item and iron-ingot recipe.
- [x] Add the vanilla crafting-dye recipe for Map Pins.
- [x] Implement Map Pin waypoint placement using the Map Book in the other hand.
- [x] Use the pin's anvil custom name as the waypoint label.
- [x] Add vanilla dye crafting support and copy the dyed RGB color into the waypoint.
- [x] Add a custom 32×32 Map Pin texture.
- [x] Add an in-screen destination selector so players choose exactly which stored map receives a waypoint.
- [x] Validate waypoint placement on the server and synchronize the changed Map Book inventory back to its owner.
- [x] Server-authoritative inventory sorting with identical-component stack merging.
- [x] Independent main-inventory and hotbar sorting actions; each action leaves the other section unchanged.
- [x] Add an expanded readable Bundle contents list to the client tooltip while preserving the vanilla icon preview and capacity bar.
- [ ] Add clearer bundle item extraction/selection controls without changing vanilla capacity.
- [x] Register a craftable Map Stand with custom 3D model, outline/collision shape, item definition, loot table, and English name.
- [x] Register a craftable Map Shelf with custom 3D model, outline/collision shape, item definition, loot table, and English name.
- [x] Add a craftable Map Frame item that places a vanilla Item Frame entity, preserving vanilla filled-map display, rotation, and persistence.
- [x] Add server-validated waypoint sharing to an online player who has the same map in a held Map Book.
- [ ] Exploration statistics and broader multiplayer sharing rules.

## Release gate
A release candidate requires a successful clean build, automated tests, resource validation, and an artifact inspection. In-game UI and interaction features also require a live-client test. Never label a source-only commit as a playable mod.
