package gg.seakergg.cartography.item;

import gg.seakergg.cartography.component.MapBookComponents;
import gg.seakergg.cartography.book.BookTier;
import gg.seakergg.cartography.book.MapBookCodec;
import gg.seakergg.cartography.book.MapBookContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.item.component.CustomModelData;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

/** Item implementation and safe content operations for persistent Map Book data. */
public final class MapBookItem extends Item {
    public MapBookItem(Properties properties) {
        super(properties.stacksTo(1)
                .component(MapBookComponents.MAP_BOOK_DATA, encodeDefaultContents())
                .component(DataComponents.CUSTOM_MODEL_DATA, modelDataFor(BookTier.LEATHER)));
    }

    public static MapBookContents getContents(ItemStack stack) {
        requireMapBook(stack);
        String encoded = stack.get(MapBookComponents.MAP_BOOK_DATA);
        if (encoded == null || encoded.isBlank()) return MapBookContents.empty();
        try {
            return MapBookCodec.decode(Base64.getDecoder().decode(encoded));
        } catch (IllegalArgumentException | IOException exception) {
            throw new IllegalStateException("This Map Book contains invalid saved data.", exception);
        }
    }

    /** Replaces saved contents and the client-side tier model selector together. */
    public static void setContents(ItemStack stack, MapBookContents contents) {
        requireMapBook(stack);
        if (contents == null) throw new IllegalArgumentException("Map Book contents are required");
        final String encoded;
        try {
            encoded = Base64.getEncoder().encodeToString(MapBookCodec.encode(contents));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not encode Map Book contents.", exception);
        }

        // Prepare both values before mutating the stack so validation/encoding failures are atomic.
        CustomModelData modelData = modelDataFor(contents.tier());
        stack.set(MapBookComponents.MAP_BOOK_DATA, encoded);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, modelData);
    }

    public static BookTier getTier(ItemStack stack) {
        return getContents(stack).tier();
    }

    /**
     * Stores a real vanilla filled map by its world MapId. The original map item is never
     * modified or consumed; its saved-data metadata is copied into the book entry.
     */
    public static void addFilledMap(ItemStack book, ItemStack filledMap, Level level) {
        requireMapBook(book);
        if (filledMap == null || filledMap.isEmpty() || level == null) {
            throw new IllegalArgumentException("A filled map and world are required");
        }
        MapId mapId = filledMap.get(DataComponents.MAP_ID);
        MapItemSavedData mapData = MapItem.getSavedData(filledMap, level);
        if (mapId == null || mapData == null) {
            throw new IllegalArgumentException("The item is not a valid filled map in this world");
        }

        String stableId = "minecraft:map/" + mapId.id();
        MapBookContents.MapEntry entry = new MapBookContents.MapEntry(
                stableId, "", mapData.scale, List.of());
        addMap(book, entry);
    }

    public static void addMap(ItemStack stack, MapBookContents.MapEntry map) {
        setContents(stack, getContents(stack).add(map));
    }

    public static void removeMap(ItemStack stack, String mapId) {
        setContents(stack, getContents(stack).remove(mapId));
    }

    public static void renameMap(ItemStack stack, String mapId, String newName) {
        setContents(stack, getContents(stack).renameMap(mapId, newName));
    }

    public static void addWaypoint(
            ItemStack stack, String mapId, MapBookContents.Waypoint waypoint) {
        setContents(stack, getContents(stack).addWaypoint(mapId, waypoint));
    }

    public static void removeWaypoint(ItemStack stack, String mapId, String waypointName) {
        setContents(stack, getContents(stack).removeWaypoint(mapId, waypointName));
    }

    /** Upgrades only after validation and writes the new tier while preserving all entries. */
    public static void upgrade(ItemStack stack, String ingredientItemId) {
        setContents(stack, getContents(stack).upgrade(ingredientItemId));
    }

    private static CustomModelData modelDataFor(BookTier tier) {
        return new CustomModelData(List.of(), List.of(), List.of(tier.modelKey()), List.of());
    }

    private static void requireMapBook(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof MapBookItem)) {
            throw new IllegalArgumentException("A non-empty Map Book stack is required");
        }
    }

    private static String encodeDefaultContents() {
        try {
            return Base64.getEncoder().encodeToString(MapBookCodec.encode(MapBookContents.empty()));
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
}
