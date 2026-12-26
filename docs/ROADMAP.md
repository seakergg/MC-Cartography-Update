# Development roadmap

## Milestone 0 — design baseline
- [x] Record the six Map Book tiers and capacities.
- [x] Define Cartography Table upgrade flow.
- [x] Define data-preservation and atomicity requirements.
- [x] Define minimum texture dimensions and visual constraints.
- [ ] Confirm the exact Minecraft Java and Fabric target versions against released tooling.

## Milestone 1 — project scaffold
- [ ] Add Fabric Loom project configuration.
- [ ] Add mod metadata and entrypoints.
- [ ] Add item registration for all Map Book tiers.
- [ ] Add resource/data-generation structure.
- [ ] Add CI build workflow.

## Milestone 2 — Map Book data model
- [ ] Implement versioned, validated book data.
- [ ] Implement map entry storage and duplicate detection.
- [ ] Implement waypoint serialization.
- [ ] Add migration tests for older saved data.
- [ ] Add round-trip and corruption-resistance tests.

## Milestone 3 — Cartography Table upgrades
- [ ] Implement sequential tier validation.
- [ ] Implement preview and confirmation UI.
- [ ] Make upgrade application atomic.
- [ ] Add tests for invalid materials, order, and data preservation.

## Milestone 4 — visuals and advancements
- [ ] Produce six 32×32+ PNG textures.
- [ ] Verify matching silhouettes at native resolution.
- [ ] Add item models, recipes, language entries, and advancements.
- [ ] Add book screen and map preview UI.

## Milestone 5 — wider update features
- [ ] Map Pins and waypoint naming/color behavior.
- [ ] Inventory sorting.
- [ ] Bundle usability improvements.
- [ ] Map Stand, Map Frame, and Map Shelf.
- [ ] Exploration statistics and multiplayer sharing rules.

## Release gate

A release candidate requires a successful clean build, automated tests, resource validation, and an artifact inspection. Never label a source-only commit as a playable mod.
