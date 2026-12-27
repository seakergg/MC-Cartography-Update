package gg.seakergg.cartography.item;

import gg.seakergg.cartography.CartographyMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/** Item registrations for The Cartography Update. */
public final class MapBookItems {
    public static final ResourceKey<Item> MAP_BOOK_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "map_book")
    );
    public static final ResourceKey<Item> MAP_FRAME_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "map_frame")
    );
    public static final ResourceKey<Item> MAP_PIN_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "map_pin")
    );

    public static final Item MAP_BOOK = Registry.register(
            BuiltInRegistries.ITEM,
            MAP_BOOK_KEY,
            new MapBookItem(new Item.Properties().setId(MAP_BOOK_KEY))
    );
    public static final Item MAP_FRAME = Registry.register(
            BuiltInRegistries.ITEM,
            MAP_FRAME_KEY,
            new MapFrameItem(new Item.Properties().setId(MAP_FRAME_KEY))
    );
    public static final Item MAP_PIN = Registry.register(
            BuiltInRegistries.ITEM,
            MAP_PIN_KEY,
            new MapPinItem(new Item.Properties().setId(MAP_PIN_KEY))
    );

    private MapBookItems() {}

    public static void initialize() {
        CartographyMod.LOGGER.info("Registered Map Book, Map Pin, and Map Frame items.");
    }
}
