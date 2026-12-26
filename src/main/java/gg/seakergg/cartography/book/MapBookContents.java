package gg.seakergg.cartography.book;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/** Immutable, version-independent domain model for Map Book contents. */
public record MapBookContents(int dataVersion, BookTier tier, List<MapEntry> maps) {
    public static final int CURRENT_DATA_VERSION = 1;

    public MapBookContents {
        if (dataVersion < 1) throw new IllegalArgumentException("Invalid Map Book data version");
        Objects.requireNonNull(tier, "tier");
        maps = List.copyOf(Objects.requireNonNull(maps, "maps"));
        if (!tier.canHold(maps.size())) throw new IllegalArgumentException("Map count exceeds " + tier + " capacity");
        long distinctIds = maps.stream().map(MapEntry::mapId).distinct().count();
        if (distinctIds != maps.size()) throw new IllegalArgumentException("A map may only appear once in a Map Book");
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

    public Optional<MapEntry> find(String mapId) {
        return maps.stream().filter(entry -> entry.mapId().equals(mapId)).findFirst();
    }

    public MapBookContents add(MapEntry entry) {
        Objects.requireNonNull(entry, "entry");
        if (contains(entry.mapId())) throw new IllegalArgumentException("Map is already stored");
        if (!tier.canHold(maps.size() + 1)) throw new IllegalStateException("Map Book is full");
        List<MapEntry> updated = new ArrayList<>(maps);
        updated.add(entry);
        return copy(updated);
    }

    public MapBookContents remove(String mapId) {
        Objects.requireNonNull(mapId, "mapId");
        List<MapEntry> updated = new ArrayList<>(maps);
        if (!updated.removeIf(entry -> entry.mapId().equals(mapId))) {
            throw new IllegalArgumentException("Map is not stored in this book");
        }
        return copy(updated);
    }

    public MapBookContents renameMap(String mapId, String newName) {
        Objects.requireNonNull(newName, "newName");
        if (newName.isBlank()) throw new IllegalArgumentException("Map name cannot be blank");
        return replaceMap(mapId, entry -> entry.withDisplayName(newName));
    }

    public MapBookContents addWaypoint(String mapId, Waypoint waypoint) {
        Objects.requireNonNull(waypoint, "waypoint");
        return replaceMap(mapId, entry -> entry.addWaypoint(waypoint));
    }

    public MapBookContents removeWaypoint(String mapId, String waypointName) {
        Objects.requireNonNull(waypointName, "waypointName");
        return replaceMap(mapId, entry -> entry.removeWaypoint(waypointName));
    }

    public MapBookContents upgrade(String ingredientItemId) {
        Objects.requireNonNull(ingredientItemId, "ingredientItemId");
        BookTier next = tier.next().orElseThrow(
                () -> new IllegalStateException("Map Book is already at maximum tier"));
        if (!next.upgradeIngredient().equals(ingredientItemId)) {
            throw new IllegalArgumentException("Expected " + next.upgradeIngredient());
        }
        return new MapBookContents(dataVersion, next, maps);
    }

    private MapBookContents replaceMap(String mapId, java.util.function.UnaryOperator<MapEntry> update) {
        Objects.requireNonNull(mapId, "mapId");
        List<MapEntry> updated = new ArrayList<>(maps);
        int index = -1;
        for (int i = 0; i < updated.size(); i++) {
            if (updated.get(i).mapId().equals(mapId)) {
                index = i;
                break;
            }
        }
        if (index < 0) throw new IllegalArgumentException("Map is not stored in this book");
        updated.set(index, update.apply(updated.get(index)));
        return copy(updated);
    }

    private MapBookContents copy(List<MapEntry> updated) {
        return new MapBookContents(dataVersion, tier, updated);
    }

    public record MapEntry(String mapId, String displayName, int scale, List<Waypoint> waypoints) {
        public MapEntry {
            if (mapId == null || mapId.isBlank()) throw new IllegalArgumentException("Map ID is required");
            displayName = displayName == null ? "" : displayName;
            if (scale < 0 || scale > 4) throw new IllegalArgumentException("Map scale must be between 0 and 4");
            waypoints = List.copyOf(Objects.requireNonNull(waypoints, "waypoints"));
            long distinctNames = waypoints.stream()
                    .map(point -> normalizeWaypointName(point.name())).distinct().count();
            if (distinctNames != waypoints.size()) {
                throw new IllegalArgumentException("Waypoint names must be unique ignoring case");
            }
        }

        private static String normalizeWaypointName(String name) {
            return name.toLowerCase(Locale.ROOT);
        }

        public MapEntry withDisplayName(String name) {
            return new MapEntry(mapId, name, scale, waypoints);
        }

        public MapEntry addWaypoint(Waypoint waypoint) {
            String normalizedName = normalizeWaypointName(waypoint.name());
            if (waypoints.stream().anyMatch(existing ->
                    normalizeWaypointName(existing.name()).equals(normalizedName))) {
                throw new IllegalArgumentException("Waypoint name already exists on this map");
            }
            List<Waypoint> updated = new ArrayList<>(waypoints);
            updated.add(waypoint);
            return new MapEntry(mapId, displayName, scale, updated);
        }

        public MapEntry removeWaypoint(String name) {
            String normalizedName = normalizeWaypointName(name);
            List<Waypoint> updated = new ArrayList<>(waypoints);
            if (!updated.removeIf(point ->
                    normalizeWaypointName(point.name()).equals(normalizedName))) {
                throw new IllegalArgumentException("Waypoint does not exist on this map");
            }
            return new MapEntry(mapId, displayName, scale, updated);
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
