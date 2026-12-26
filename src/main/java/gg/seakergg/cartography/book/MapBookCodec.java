package gg.seakergg.cartography.book;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic, versioned codec for MapBookContents.
 * Encoded payloads are stored by the Minecraft item adapter in its data component.
 */
public final class MapBookCodec {
    private static final int MAGIC = 0x43415254; // "CART"
    private static final int MAX_PAYLOAD_BYTES = 16 * 1024 * 1024;
    private static final int MAX_MAPS = 1_000_000;
    private static final int MAX_WAYPOINTS_PER_MAP = 100_000;
    private static final int MAX_STRING_BYTES = 32_768;

    private MapBookCodec() {}

    public static byte[] encode(MapBookContents contents) throws IOException {
        if (contents == null) throw new IllegalArgumentException("contents is required");
        if (contents.dataVersion() != MapBookContents.CURRENT_DATA_VERSION) {
            throw new IOException("Cannot encode unsupported Map Book data version: " + contents.dataVersion());
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(
                new LimitedOutputStream(bytes, MAX_PAYLOAD_BYTES))) {
            out.writeInt(MAGIC);
            out.writeInt(contents.dataVersion());
            out.writeByte(contents.tier().ordinal());
            out.writeInt(contents.maps().size());
            for (MapBookContents.MapEntry map : contents.maps()) {
                if (map.waypoints().size() > MAX_WAYPOINTS_PER_MAP) {
                    throw new IOException("Map contains too many waypoints");
                }
                writeString(out, map.mapId());
                writeString(out, map.displayName());
                out.writeByte(map.scale());
                out.writeInt(map.waypoints().size());
                for (MapBookContents.Waypoint point : map.waypoints()) {
                    writeString(out, point.name());
                    writeString(out, point.dimension());
                    out.writeInt(point.x());
                    out.writeInt(point.y());
                    out.writeInt(point.z());
                    out.writeInt(point.colorRgb());
                }
            }
        }
        return bytes.toByteArray();
    }

    public static MapBookContents decode(byte[] payload) throws IOException {
        if (payload == null || payload.length == 0 || payload.length > MAX_PAYLOAD_BYTES) {
            throw new IOException("Invalid Map Book payload size");
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload))) {
            if (in.readInt() != MAGIC) throw new IOException("Invalid Map Book data signature");
            int version = in.readInt();
            if (version != MapBookContents.CURRENT_DATA_VERSION) {
                throw new IOException("Unsupported Map Book data version: " + version);
            }
            int tierOrdinal = in.readUnsignedByte();
            BookTier[] tiers = BookTier.values();
            if (tierOrdinal >= tiers.length) throw new IOException("Unknown Map Book tier");
            BookTier tier = tiers[tierOrdinal];

            int mapCount = in.readInt();
            if (mapCount < 0 || mapCount > MAX_MAPS || !tier.canHold(mapCount)) {
                throw new IOException("Invalid map count for Map Book tier");
            }
            List<MapBookContents.MapEntry> maps = new ArrayList<>(Math.min(mapCount, 4096));
            for (int i = 0; i < mapCount; i++) {
                String mapId = readString(in);
                String displayName = readString(in);
                int scale = in.readUnsignedByte();
                int waypointCount = in.readInt();
                if (waypointCount < 0 || waypointCount > MAX_WAYPOINTS_PER_MAP) {
                    throw new IOException("Invalid waypoint count");
                }
                List<MapBookContents.Waypoint> points = new ArrayList<>(Math.min(waypointCount, 1024));
                for (int j = 0; j < waypointCount; j++) {
                    points.add(new MapBookContents.Waypoint(
                            readString(in), readString(in),
                            in.readInt(), in.readInt(), in.readInt(), in.readInt()));
                }
                maps.add(new MapBookContents.MapEntry(mapId, displayName, scale, points));
            }
            if (in.available() != 0) throw new IOException("Unexpected trailing Map Book data");
            try {
                return new MapBookContents(version, tier, maps);
            } catch (IllegalArgumentException ex) {
                throw new IOException("Map Book data violates content rules", ex);
            }
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid Map Book data", ex);
        }
    }

    /** Stops oversized payloads while they are being written, before the buffer can grow unbounded. */
    private static final class LimitedOutputStream extends OutputStream {
        private final ByteArrayOutputStream target;
        private final int limit;

        private LimitedOutputStream(ByteArrayOutputStream target, int limit) {
            this.target = target;
            this.limit = limit;
        }

        @Override
        public void write(int value) throws IOException {
            ensureCapacity(1);
            target.write(value);
        }

        @Override
        public void write(byte[] data, int offset, int length) throws IOException {
            if (data == null) throw new NullPointerException("data");
            if (offset < 0 || length < 0 || length > data.length - offset) {
                throw new IndexOutOfBoundsException();
            }
            ensureCapacity(length);
            target.write(data, offset, length);
        }

        private void ensureCapacity(int additional) throws IOException {
            if (additional > limit - target.size()) {
                throw new IOException("Map Book data exceeds the safe payload limit");
            }
        }
    }

    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] encoded = value.getBytes(StandardCharsets.UTF_8);
        if (encoded.length > MAX_STRING_BYTES) throw new IOException("Map Book string is too long");
        out.writeInt(encoded.length);
        out.write(encoded);
    }

    private static String readString(DataInputStream in) throws IOException {
        int length = in.readInt();
        if (length < 0 || length > MAX_STRING_BYTES || length > in.available()) {
            throw new IOException("Invalid Map Book string length");
        }
        byte[] encoded = in.readNBytes(length);
        if (encoded.length != length) throw new IOException("Truncated Map Book string");
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(encoded))
                    .toString();
        } catch (CharacterCodingException exception) {
            throw new IOException("Map Book contains malformed UTF-8 text", exception);
        }
    }
}
