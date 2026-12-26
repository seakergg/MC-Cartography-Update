package gg.seakergg.cartography.component;

import gg.seakergg.cartography.CartographyMod;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

/**
 * Persistent item component containing the encoded Map Book domain payload.
 *
 * The payload is Base64 text so it can use Minecraft's built-in String codec
 * for disk persistence and UTF-8 stream codec for synchronization.
 */
public final class MapBookComponents {
    public static final DataComponentType<String> MAP_BOOK_DATA = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "map_book_data"),
            DataComponentType.<String>builder()
                    .persistent(ExtraCodecs.NON_EMPTY_STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build()
    );

    private MapBookComponents() {}

    public static void initialize() {
        CartographyMod.LOGGER.info("Registered Map Book data component.");
    }
}
