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
}
