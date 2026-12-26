package gg.seakergg.cartography.book;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapBookCodecTest {
    @Test
    void roundTripsTierMapsNamesScaleAndWaypoints() throws Exception {
        var waypoint = new MapBookContents.Waypoint(
                "Home Base", "minecraft:overworld", 120, 64, -45, 0x55AAFF);
        var map = new MapBookContents.MapEntry(
                "map:42", "Village Atlas", 3, List.of(waypoint));
        var original = MapBookContents.empty()
                .add(map)
                .upgrade("minecraft:copper_ingot")
                .upgrade("minecraft:iron_ingot");

        var decoded = MapBookCodec.decode(MapBookCodec.encode(original));

        assertEquals(original, decoded);
    }

    @Test
    void rejectsUnknownSignature() {
        assertThrows(IOException.class, () -> MapBookCodec.decode(new byte[] {0, 0, 0, 0}));
    }

    @Test
    void rejectsTruncatedPayload() throws Exception {
        byte[] valid = MapBookCodec.encode(MapBookContents.empty());
        byte[] truncated = java.util.Arrays.copyOf(valid, valid.length - 1);
        assertThrows(IOException.class, () -> MapBookCodec.decode(truncated));
    }

    @Test
    void rejectsTrailingBytes() throws Exception {
        byte[] valid = MapBookCodec.encode(MapBookContents.empty());
        byte[] extended = java.util.Arrays.copyOf(valid, valid.length + 1);
        assertThrows(IOException.class, () -> MapBookCodec.decode(extended));
    }
}
