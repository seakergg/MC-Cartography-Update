# Map Book data model

The domain model is implemented independently of Minecraft's item APIs so its rules can be tested without launching a game.

- `BookTier` defines the six ordered tiers, capacity, required next-tier ingredient, and advancement label.
- `MapBookContents` is immutable. Adding a map or upgrading returns a new value.
- A map entry keeps its stable map identifier, custom display name, scale, and waypoint list.
- A waypoint stores its name, dimension identifier, coordinates, and RGB color.
- `MapBookCodec` serializes this model using a versioned binary format with a signature, bounded payload size, bounded strings, and strict trailing-data checks.

## Atomic upgrade rule

The upgrade method validates the exact next-tier ingredient before returning a new value. The original object is never mutated. The future inventory/Cartography Table integration must only consume the material after a new value has been created successfully.

## Serialization status

The codec now supports deterministic round-trip serialization for the domain model and rejects malformed or unsupported data. It is **not yet connected to Minecraft ItemStack data components**; the in-game adapter, registry entries, and item persistence are still pending.


## Map and waypoint operations (0.3.2)

The immutable domain API now supports:
- finding a stored map by ID;
- renaming and removing maps;
- adding and removing named waypoints on a map;
- rejecting duplicate waypoint names case-insensitively;
- preserving the original value when an operation returns an updated copy.

These methods are domain operations only. The in-game screen, map-item conversion, and Cartography Table interaction remain separate integration work.


## Item-level operations (0.3.3)

The Map Book item adapter now exposes single-call operations for reading its tier, adding/removing maps, renaming maps, adding/removing waypoints, and upgrading to the next tier. Each operation validates by creating a new immutable domain value before replacing the stack's data component. Failed validation therefore leaves the stack component unchanged.

This is an item/data integration layer, not yet a player-facing screen or crafting-table interaction.
