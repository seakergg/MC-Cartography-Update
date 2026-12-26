package gg.seakergg.cartography.item;

import gg.seakergg.cartography.CartographyMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

/** Item registrations for The Cartography Update. */
public final class MapBookItems {
    public static final ResourceKey<Item> MAP_BOOK_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "map_book")
    );

    public static final Item MAP_BOOK = Registry.register(
            BuiltInRegistries.ITEM,
            MAP_BOOK_KEY,
            new MapBookItem(new Item.Properties().setId(MAP_BOOK_KEY))
    );

    private MapBookItems() {}

    public static void initialize() {
        ItemGroupEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(MAP_BOOK));
        CartographyMod.LOGGER.info("Registered Map Book item in Tools & Utilities.");
    }
}
