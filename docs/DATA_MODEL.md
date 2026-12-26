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

The codec supports deterministic round-trip serialization for the domain model and rejects malformed or unsupported data. The item adapter stores the encoded payload in a registered ItemStack data component. The player-facing screen, map-item conversion, and Cartography Table interaction remain pending.

## Map and waypoint operations (0.3.2)

The immutable domain API supports:
- finding a stored map by ID;
- renaming and removing maps;
- adding and removing named waypoints on a map;
- rejecting duplicate waypoint names case-insensitively;
- preserving the original value when an operation returns an updated copy.

## Item-level operations (0.3.3)

The Map Book item adapter exposes single-call operations for reading its tier, adding/removing maps, renaming maps, adding/removing waypoints, and upgrading to the next tier. Each operation validates by creating a new immutable domain value before replacing the stack's data component. Failed validation therefore leaves the stack component unchanged.

This is an item/data integration layer, not yet a player-facing screen or Cartography Table interaction.

## Waypoint name consistency (0.3.5)

Waypoint names are unique without regard to letter case, including when a Map Book payload is decoded from saved data. Removal also matches names without regard to case. This keeps data loaded from storage subject to the same uniqueness rule as data added through the API.


## Strict text decoding and tier bounds (0.3.8)

The codec now decodes UTF-8 with malformed and unmappable input set to REPORT; corrupted byte sequences are rejected instead of being silently replaced with the Unicode replacement character. Decoding also checks the declared map count against the selected tier capacity before reading or allocating map entries. Unit tests cover malformed UTF-8 and a payload that exceeds the Leather tier capacity.


## Bounded encoding and item identity (0.3.11)

Encoding now uses a bounded output stream and aborts as soon as the 16 MiB payload limit would be exceeded, rather than building an oversized intermediate byte array first. The item adapter also verifies that read/write operations target a non-empty Map Book ItemStack, preventing accidental attachment of Map Book data to unrelated items. A regression test covers oversized encoded payloads.
