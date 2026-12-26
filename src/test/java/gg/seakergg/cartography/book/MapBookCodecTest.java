package gg.seakergg.cartography.book;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapBookCodecTest {
    @Test
    void roundTripsTierMapsNamesScaleAndWaypoints() throws Exception {
        var waypoint = new MapBookContents.Waypoint(
                "Home Base", "minecraft:overworld", 120, 64, -45, 0x55AAFF);
        var map = new MapBookContents.MapEntry(
                "map:42", "Village Atlas", 3, List.of(waypoint));
        var original = MapBookContents.empty().add(map)
                .upgrade("minecraft:copper_ingot").upgrade("minecraft:iron_ingot");
        assertEquals(original, MapBookCodec.decode(MapBookCodec.encode(original)));
    }

    @Test
    void rejectsUnknownSignature() {
        assertThrows(IOException.class, () -> MapBookCodec.decode(new byte[] {0, 0, 0, 0}));
    }

    @Test
    void rejectsTruncatedPayload() throws Exception {
        byte[] valid = MapBookCodec.encode(MapBookContents.empty());
        assertThrows(IOException.class,
                () -> MapBookCodec.decode(Arrays.copyOf(valid, valid.length - 1)));
    }

    @Test
    void rejectsTrailingBytes() throws Exception {
        byte[] valid = MapBookCodec.encode(MapBookContents.empty());
        assertThrows(IOException.class,
                () -> MapBookCodec.decode(Arrays.copyOf(valid, valid.length + 1)));
    }

    @Test
    void rejectsDuplicateWaypointNamesInSerializedPayload() throws Exception {
        byte[] malformed = payloadWithTwoWaypoints("Home", "home");
        assertThrows(IOException.class, () -> MapBookCodec.decode(malformed));
    }

    @Test
    void rejectsInvalidMapScaleInSerializedPayload() throws Exception {
        byte[] malformed = payloadWithScale(5);
        assertThrows(IOException.class, () -> MapBookCodec.decode(malformed));
    }

    @Test
    void rejectsMalformedUtf8InsteadOfSilentlyReplacingCharacters() throws Exception {
        assertThrows(IOException.class,
                () -> MapBookCodec.decode(payloadWithInvalidUtf8MapId()));
    }

    @Test
    void rejectsMapCountAboveTierCapacityBeforeReadingEntries() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(0x43415254);
            out.writeInt(MapBookContents.CURRENT_DATA_VERSION);
            out.writeByte(BookTier.LEATHER.ordinal());
            out.writeInt(BookTier.LEATHER.capacity() + 1);
        }
        assertThrows(IOException.class, () -> MapBookCodec.decode(bytes.toByteArray()));
    }

    @Test
    void encodingTheSameContentsIsDeterministic() throws Exception {
        var waypoint = new MapBookContents.Waypoint(
                "Home", "minecraft:overworld", 4, 70, -8, 0xAABBCC);
        var contents = MapBookContents.empty().add(
                new MapBookContents.MapEntry("map:stable", "Stable", 2, List.of(waypoint)));
        assertArrayEquals(MapBookCodec.encode(contents), MapBookCodec.encode(contents));
    }

    @Test
    void rejectsUnsupportedDataVersionDuringEncoding() {
        var futureVersion = new MapBookContents(2, BookTier.LEATHER, List.of());
        assertThrows(IOException.class, () -> MapBookCodec.encode(futureVersion));
    }

    @Test
    void rejectsWaypointCountAboveCodecLimitDuringEncoding() {
        var points = java.util.stream.IntStream.range(0, 100_001)
                .mapToObj(index -> new MapBookContents.Waypoint(
                        "Point " + index, "minecraft:overworld", index, 64, 0, 0xFFFFFF))
                .toList();
        var contents = MapBookContents.empty().add(
                new MapBookContents.MapEntry("map:large", "Large", 0, points));
        assertThrows(IOException.class, () -> MapBookCodec.encode(contents));
    }

    @Test
    void rejectsPayloadAboveMaximumSizeWhileEncoding() {
        String padding = "x".repeat(32_760);
        var points = java.util.stream.IntStream.range(0, 600)
                .mapToObj(index -> new MapBookContents.Waypoint(
                        index + padding, "minecraft:overworld", index, 64, 0, 0xFFFFFF))
                .toList();
        var contents = MapBookContents.empty().add(
                new MapBookContents.MapEntry("map:oversized", "Oversized", 0, points));
        assertThrows(IOException.class, () -> MapBookCodec.encode(contents));
    }

    private static byte[] payloadWithInvalidUtf8MapId() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(0x43415254);
            out.writeInt(MapBookContents.CURRENT_DATA_VERSION);
            out.writeByte(BookTier.LEATHER.ordinal());
            out.writeInt(1);
            out.writeInt(2);
            out.writeByte(0xC3);
            out.writeByte(0x28);
        }
        return bytes.toByteArray();
    }

    private static byte[] payloadWithTwoWaypoints(String first, String second) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(0x43415254); // CART
            out.writeInt(MapBookContents.CURRENT_DATA_VERSION);
            out.writeByte(BookTier.LEATHER.ordinal());
            out.writeInt(1);
            writeString(out, "map:test");
            writeString(out, "Test");
            out.writeByte(0);
            out.writeInt(2);
            writeWaypoint(out, first);
            writeWaypoint(out, second);
        }
        return bytes.toByteArray();
    }

    private static byte[] payloadWithScale(int scale) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(0x43415254);
            out.writeInt(MapBookContents.CURRENT_DATA_VERSION);
            out.writeByte(BookTier.LEATHER.ordinal());
            out.writeInt(1);
            writeString(out, "map:test");
            writeString(out, "Test");
            out.writeByte(scale);
            out.writeInt(0);
        }
        return bytes.toByteArray();
    }

    private static void writeWaypoint(DataOutputStream out, String name) throws IOException {
        writeString(out, name);
        writeString(out, "minecraft:overworld");
        out.writeInt(0);
        out.writeInt(64);
        out.writeInt(0);
        out.writeInt(0xFFFFFF);
    }

    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] encoded = value.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        out.writeInt(encoded.length);
        out.write(encoded);
    }
}
