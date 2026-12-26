# Map Book data model

The first domain model is implemented independently of Minecraft's item APIs so its rules can be tested without launching a game.

- `BookTier` defines the six ordered tiers, capacity, required next-tier ingredient, and advancement label.
- `MapBookContents` is immutable. Adding a map or upgrading returns a new value.
- A map entry keeps its stable map identifier, custom display name, scale, and waypoint list.
- A waypoint stores its name, dimension identifier, coordinates, and RGB color.

## Atomic upgrade rule

The upgrade method validates the exact next-tier ingredient before returning a new value. The original object is never mutated. The future inventory/Cartography Table integration must only consume the material after a new value has been created successfully.

## Serialization status

This is not yet Minecraft item persistence. The next implementation step is to encode this versioned model into the game's item data component/NBT format and add migration and round-trip tests. Until then, these values are not yet saved into a real in-game Map Book.
