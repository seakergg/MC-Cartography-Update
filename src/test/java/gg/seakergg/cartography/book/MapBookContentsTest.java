package gg.seakergg.cartography.book;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapBookContentsTest {
    @Test
    void upgradesSequentiallyAndPreservesAllContents() {
        var waypoint = new MapBookContents.Waypoint(
                "Home", "minecraft:overworld", 120, 64, -45, 0x55AAFF);
        var map = new MapBookContents.MapEntry("map:42", "Village", 2, List.of(waypoint));
        var base = MapBookContents.empty().add(map);

        var copper = base.upgrade("minecraft:copper_ingot");

        assertEquals(BookTier.LEATHER, base.tier(), "original value must remain unchanged");
        assertEquals(BookTier.COPPER, copper.tier());
        assertEquals(List.of(map), copper.maps());
        assertEquals(List.of(waypoint), copper.maps().getFirst().waypoints());
        assertEquals(18, copper.tier().capacity());
    }

    @Test
    void rejectsSkippingTiersWithoutMutatingOriginal() {
        var base = MapBookContents.empty();
        assertThrows(IllegalArgumentException.class,
                () -> base.upgrade("minecraft:iron_ingot"));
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
    void canAddAndRemoveWaypointsImmutably() {
        var original = MapBookContents.empty().add(
                new MapBookContents.MapEntry("map:home", "Home", 0, List.of()));
        var home = new MapBookContents.Waypoint(
                "Base", "minecraft:overworld", 10, 70, -5, 0x33AAFF);
        var withWaypoint = original.addWaypoint("map:home", home);

        assertTrue(original.find("map:home").orElseThrow().waypoints().isEmpty());
        assertEquals(List.of(home),
                withWaypoint.find("map:home").orElseThrow().waypoints());
        assertTrue(withWaypoint.removeWaypoint("map:home", "Base")
                .find("map:home").orElseThrow().waypoints().isEmpty());
    }

    @Test
    void rejectsDuplicateWaypointNamesCaseInsensitively() {
        var first = new MapBookContents.Waypoint(
                "Home", "minecraft:overworld", 0, 64, 0, 0xFFFFFF);
        var second = new MapBookContents.Waypoint(
                "home", "minecraft:overworld", 1, 64, 1, 0x00FF00);
        var map = new MapBookContents.MapEntry("map:1", "Home", 0, List.of(first));

        assertThrows(IllegalArgumentException.class, () -> map.addWaypoint(second));
    }
}
