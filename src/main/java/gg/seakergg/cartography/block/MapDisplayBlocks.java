package gg.seakergg.cartography.block;

import gg.seakergg.cartography.CartographyMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Decorative map-room blocks. Interactive map display is implemented separately. */
public final class MapDisplayBlocks {
    public static final ResourceKey<Block> MAP_STAND_BLOCK_KEY = blockKey("map_stand");
    public static final ResourceKey<Block> MAP_SHELF_BLOCK_KEY = blockKey("map_shelf");
    public static final ResourceKey<Item> MAP_STAND_ITEM_KEY = itemKey("map_stand");
    public static final ResourceKey<Item> MAP_SHELF_ITEM_KEY = itemKey("map_shelf");

    public static final Block MAP_STAND = registerBlock(
            MAP_STAND_BLOCK_KEY, MAP_STAND_ITEM_KEY,
            new MapStandBlock(BlockBehaviour.Properties.of().setId(MAP_STAND_BLOCK_KEY)
                    .strength(1.5F).sound(net.minecraft.world.level.block.SoundType.WOOD)));
    public static final Block MAP_SHELF = registerBlock(
            MAP_SHELF_BLOCK_KEY, MAP_SHELF_ITEM_KEY,
            new MapShelfBlock(BlockBehaviour.Properties.of().setId(MAP_SHELF_BLOCK_KEY)
                    .strength(1.5F).sound(net.minecraft.world.level.block.SoundType.WOOD)));

    private MapDisplayBlocks() {}

    public static void initialize() {
        CartographyMod.LOGGER.info("Registered Map Stand and Map Shelf blocks.");
    }

    private static ResourceKey<Block> blockKey(String path) {
        return ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, path));
    }

    private static ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, path));
    }

    private static Block registerBlock(ResourceKey<Block> blockKey,
                                       ResourceKey<Item> itemKey, Block block) {
        Block registered = Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
        Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(registered, new Item.Properties().setId(itemKey)));
        return registered;
    }
}
