package gg.seakergg.cartography.item;

import gg.seakergg.cartography.component.MapBookComponents;
import gg.seakergg.cartography.book.BookTier;
import gg.seakergg.cartography.book.MapBookCodec;
import gg.seakergg.cartography.book.MapBookContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.Base64;

/** Item implementation and safe content operations for persistent Map Book data. */
public final class MapBookItem extends Item {
    public MapBookItem(Properties properties) {
        super(properties.stacksTo(1).component(
                MapBookComponents.MAP_BOOK_DATA,
                encodeDefaultContents()
        ));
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

    /** Replaces the complete contents in one component update. */
    public static void setContents(ItemStack stack, MapBookContents contents) {
        requireMapBook(stack);
        if (contents == null) throw new IllegalArgumentException("Map Book contents are required");
        try {
            stack.set(MapBookComponents.MAP_BOOK_DATA,
                    Base64.getEncoder().encodeToString(MapBookCodec.encode(contents)));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not encode Map Book contents.", exception);
        }
    }

    public static BookTier getTier(ItemStack stack) {
        return getContents(stack).tier();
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
