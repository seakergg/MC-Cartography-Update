package gg.seakergg.cartography.item;

import gg.seakergg.cartography.component.MapBookComponents;
import gg.seakergg.cartography.book.BookTier;
import gg.seakergg.cartography.book.MapBookCodec;
import gg.seakergg.cartography.book.MapBookContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.Base64;

/** Item implementation and conversion helpers for persistent Map Book data. */
public final class MapBookItem extends Item {
    public MapBookItem(Properties properties) {
        super(properties.stacksTo(1).component(
                MapBookComponents.MAP_BOOK_DATA,
                encodeDefaultContents()
        ));
    }

    public static MapBookContents getContents(ItemStack stack) {
        String encoded = stack.get(MapBookComponents.MAP_BOOK_DATA);
        if (encoded == null || encoded.isBlank()) return MapBookContents.empty();
        try {
            return MapBookCodec.decode(Base64.getDecoder().decode(encoded));
        } catch (IllegalArgumentException | IOException exception) {
            throw new IllegalStateException("This Map Book contains invalid saved data.", exception);
        }
    }

    public static void setContents(ItemStack stack, MapBookContents contents) {
        try {
            stack.set(MapBookComponents.MAP_BOOK_DATA,
                    Base64.getEncoder().encodeToString(MapBookCodec.encode(contents)));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not encode Map Book contents.", exception);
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
