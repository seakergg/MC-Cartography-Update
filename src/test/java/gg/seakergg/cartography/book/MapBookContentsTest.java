package gg.seakergg.cartography.book;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MapBookContentsTest {
    @Test
    void upgradesSequentiallyAndPreservesAllContents() {
        var waypoint = new MapBookContents.Waypoint("Home", "minecraft:overworld", 120, 64, -45, 0x55AAFF);
        var map = new MapBookContents.MapEntry("map:42", "Village", 2, List.of(waypoint));
        var base = MapBookContents.empty().add(map);
        var copper = base.upgrade("minecraft:copper_ingot");
        assertEquals(BookTier.LEATHER, base.tier());
        assertEquals(BookTier.COPPER, copper.tier());
        assertEquals(List.of(map), copper.maps());
        assertEquals(List.of(waypoint), copper.maps().getFirst().waypoints());
        assertEquals(18, copper.tier().capacity());
    }

    @Test
    void rejectsSkippingTiersWithoutMutatingOriginal() {
        var base = MapBookContents.empty();
        assertThrows(IllegalArgumentException.class, () -> base.upgrade("minecraft:iron_ingot"));
        assertEquals(BookTier.LEATHER, base.tier());
        assertTrue(base.maps().isEmpty());
    }

    @Test
    void rejectsDuplicateMaps() {
        var map = new MapBookContents.MapEntry("map:1", "Home", 0, List.of());
        var withMap = MapBookContents.empty().add(map);
        assertThrows(IllegalArgumentException.class, () -> withMap.add(map));
    }

    @Test
    void netheriteHasNoConfiguredCapacityLimit() {
        assertTrue(BookTier.NETHERITE.isUnlimited());
        assertTrue(BookTier.NETHERITE.canHold(100_000));
    }

    @Test
    void canRenameAndRemoveMapsWithoutMutatingOriginal() {
        var original = MapBookContents.empty().add(
                new MapBookContents.MapEntry("map:home", "Old name", 1, List.of()));
        var renamed = original.renameMap("map:home", "Home");
        assertEquals("Old name", original.find("map:home").orElseThrow().displayName());
        assertEquals("Home", renamed.find("map:home").orElseThrow().displayName());
        assertTrue(renamed.remove("map:home").maps().isEmpty());
        assertEquals(1, original.maps().size());
    }

    @Test
    void canAddAndRemoveWaypointsImmutablyIgnoringCaseOnRemoval() {
        var original = MapBookContents.empty().add(
                new MapBookContents.MapEntry("map:home", "Home", 0, List.of()));
        var home = new MapBookContents.Waypoint("Base", "minecraft:overworld", 10, 70, -5, 0x33AAFF);
        var withWaypoint = original.addWaypoint("map:home", home);
        assertTrue(original.find("map:home").orElseThrow().waypoints().isEmpty());
        assertEquals(List.of(home), withWaypoint.find("map:home").orElseThrow().waypoints());
        assertTrue(withWaypoint.removeWaypoint("map:home", "bAsE")
                .find("map:home").orElseThrow().waypoints().isEmpty());
    }

    @Test
    void rejectsDuplicateWaypointNamesCaseInsensitivelyIncludingDecodedData() {
        var first = new MapBookContents.Waypoint("Home", "minecraft:overworld", 0, 64, 0, 0xFFFFFF);
        var second = new MapBookContents.Waypoint("home", "minecraft:overworld", 1, 64, 1, 0x00FF00);
        var map = new MapBookContents.MapEntry("map:1", "Home", 0, List.of(first));
        assertThrows(IllegalArgumentException.class, () -> map.addWaypoint(second));
        assertThrows(IllegalArgumentException.class, () ->
                new MapBookContents.MapEntry("map:2", "Map", 0, List.of(first, second)));
    }

    @Test
    void usesTheSameUnicodeNormalizationForAddDuplicateDetectionAndRemoval() {
        String composedCapital = "\u0130";
        String decomposedLower = "i\u0307";
        var first = new MapBookContents.Waypoint(
                composedCapital, "minecraft:overworld", 0, 64, 0, 0xFFFFFF);
        var duplicate = new MapBookContents.Waypoint(
                decomposedLower, "minecraft:overworld", 1, 64, 1, 0x00FF00);
        var map = new MapBookContents.MapEntry("map:unicode", "Unicode", 0, List.of(first));
        assertThrows(IllegalArgumentException.class, () -> map.addWaypoint(duplicate));
        assertTrue(map.removeWaypoint(decomposedLower).waypoints().isEmpty());
        assertThrows(IllegalArgumentException.class, () ->
                new MapBookContents.MapEntry("map:duplicate", "Unicode", 0, List.of(first, duplicate)));
    }

    @Test
    void enforcesCapacityAtEveryTier() {
        var book = MapBookContents.empty();
        for (int i = 0; i < BookTier.LEATHER.capacity(); i++) {
            book = book.add(new MapBookContents.MapEntry("map:" + i, "Map " + i, 0, List.of()));
        }
        var fullBook = book;
        assertEquals(0, fullBook.remainingCapacity());
        assertThrows(IllegalStateException.class, () -> fullBook.add(
                new MapBookContents.MapEntry("map:overflow", "Overflow", 0, List.of())));
        assertEquals(9, fullBook.upgrade("minecraft:copper_ingot").remainingCapacity());
    }

    @Test
    void rejectsRemovingUnknownMapsAndWaypoints() {
        var book = MapBookContents.empty();
        assertThrows(IllegalArgumentException.class, () -> book.remove("map:missing"));
        var withMap = book.add(new MapBookContents.MapEntry("map:1", "Map", 0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> withMap.removeWaypoint("map:1", "missing"));
    }

    @Test
    void rejectsUpgradingBeyondNetherite() {
        var netherite = new MapBookContents(MapBookContents.CURRENT_DATA_VERSION, BookTier.NETHERITE, List.of());
        assertThrows(IllegalStateException.class, () -> netherite.upgrade("minecraft:netherite_ingot"));
    }
}
