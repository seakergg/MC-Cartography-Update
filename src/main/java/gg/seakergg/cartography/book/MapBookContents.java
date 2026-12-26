package gg.seakergg.cartography.book;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Version-independent domain model for Map Book contents.
 * Minecraft NBT/component serialization will be added in the integration layer.
 */
public record MapBookContents(int dataVersion, BookTier tier, List<MapEntry> maps) {
    public static final int CURRENT_DATA_VERSION = 1;

    public MapBookContents {
        if (dataVersion < 1) throw new IllegalArgumentException("Invalid Map Book data version");
        Objects.requireNonNull(tier, "tier");
        maps = List.copyOf(Objects.requireNonNull(maps, "maps"));
        if (!tier.canHold(maps.size())) {
            throw new IllegalArgumentException("Map count exceeds " + tier + " capacity");
        }
        long distinctIds = maps.stream().map(MapEntry::mapId).distinct().count();
        if (distinctIds != maps.size()) {
            throw new IllegalArgumentException("A map may only appear once in a Map Book");
        }
    }

    public static MapBookContents empty() {
        return new MapBookContents(CURRENT_DATA_VERSION, BookTier.LEATHER, List.of());
    }

    public int remainingCapacity() {
        return tier.isUnlimited() ? Integer.MAX_VALUE : tier.capacity() - maps.size();
    }

    public boolean contains(String mapId) {
        return maps.stream().anyMatch(entry -> entry.mapId().equals(mapId));
    }

    public MapBookContents add(MapEntry entry) {
        Objects.requireNonNull(entry, "entry");
        if (contains(entry.mapId())) throw new IllegalArgumentException("Map is already stored");
        if (!tier.canHold(maps.size() + 1)) throw new IllegalStateException("Map Book is full");
        List<MapEntry> updated = new ArrayList<>(maps);
        updated.add(entry);
        return new MapBookContents(dataVersion, tier, updated);
    }

    /**
     * Produces a new upgraded value; the original remains untouched on every failure.
     * The caller must only consume the input item after this method succeeds.
     */
    public MapBookContents upgrade(String ingredientItemId) {
        Objects.requireNonNull(ingredientItemId, "ingredientItemId");
        BookTier next = tier.next()
                .orElseThrow(() -> new IllegalStateException("Map Book is already at maximum tier"));
        if (!next.upgradeIngredient().equals(ingredientItemId)) {
            throw new IllegalArgumentException("Expected " + next.upgradeIngredient());
        }
        return new MapBookContents(dataVersion, next, maps);
    }

    public record MapEntry(String mapId, String displayName, int scale, List<Waypoint> waypoints) {
        public MapEntry {
            if (mapId == null || mapId.isBlank()) throw new IllegalArgumentException("Map ID is required");
            displayName = displayName == null ? "" : displayName;
            if (scale < 0 || scale > 4) throw new IllegalArgumentException("Map scale must be between 0 and 4");
            waypoints = List.copyOf(Objects.requireNonNull(waypoints, "waypoints"));
        }
    }

    public record Waypoint(String name, String dimension, int x, int y, int z, int colorRgb) {
        public Waypoint {
            if (name == null || name.isBlank()) throw new IllegalArgumentException("Waypoint name is required");
            if (dimension == null || dimension.isBlank()) throw new IllegalArgumentException("Waypoint dimension is required");
            if (colorRgb < 0 || colorRgb > 0xFFFFFF) throw new IllegalArgumentException("Waypoint color must be RGB");
        }
    }
}
