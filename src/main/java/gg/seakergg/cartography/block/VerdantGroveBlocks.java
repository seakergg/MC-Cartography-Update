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
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/** SeakR-palette building blocks for the Verdant Grove. */
public final class VerdantGroveBlocks {
    public static final Block GROVE_MOSS = register("grove_moss",
            properties -> new CarpetBlock(properties.strength(0.45F).sound(SoundType.MOSS).noOcclusion()));

    // Complete Verdant wood material family: bark, stripped wood, and planks.
    public static final Block VERDANT_LOG = register("verdant_log", RotatedPillarBlock::new);
    public static final Block VERDANT_WOOD = register("verdant_wood", RotatedPillarBlock::new);
    public static final Block STRIPPED_VERDANT_LOG = register("stripped_verdant_log", RotatedPillarBlock::new);
    public static final Block STRIPPED_VERDANT_WOOD = register("stripped_verdant_wood", RotatedPillarBlock::new);
    public static final Block VERDANT_PLANKS = register("verdant_planks",
            properties -> new Block(properties.strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final Block VERDANT_STAIRS = register("verdant_stairs",
            properties -> new StairBlock(VERDANT_PLANKS.defaultBlockState(), properties.strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final Block VERDANT_SLAB = register("verdant_slab",
            properties -> new SlabBlock(properties.strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final Block VERDANT_LEAVES = register("verdant_leaves",
            properties -> new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties.strength(0.2F).sound(SoundType.GRASS).noOcclusion()));
    public static final Block GLOW_BLOSSOM = register("glow_blossom",
            properties -> new Block(properties.noOcclusion().noCollision()
                    .lightLevel(state -> 9).strength(0.1F).sound(SoundType.GRASS)));

    // Verdant stone masonry family.
    public static final Block VERDANT_STONE = register("verdant_stone",
            properties -> new Block(properties.strength(1.8F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block POLISHED_VERDANT_STONE = register("polished_verdant_stone",
            properties -> new Block(properties.strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block CHISELED_VERDANT_STONE = register("chiseled_verdant_stone",
            properties -> new Block(properties.strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block VERDANT_STONE_BRICKS = register("verdant_stone_bricks",
            properties -> new Block(properties.strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block CRACKED_VERDANT_STONE_BRICKS = register("cracked_verdant_stone_bricks",
            properties -> new Block(properties.strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block MOSSY_VERDANT_STONE_BRICKS = register("mossy_verdant_stone_bricks",
            properties -> new Block(properties.strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.STONE)));

    public static final Block POLISHED_VERDANT_STONE_STAIRS = register("polished_verdant_stone_stairs",
            properties -> new StairBlock(POLISHED_VERDANT_STONE.defaultBlockState(), properties.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block POLISHED_VERDANT_STONE_SLAB = register("polished_verdant_stone_slab",
            properties -> new SlabBlock(properties.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block VERDANT_STONE_BRICK_STAIRS = register("verdant_stone_brick_stairs",
            properties -> new StairBlock(VERDANT_STONE_BRICKS.defaultBlockState(), properties.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block VERDANT_STONE_BRICK_SLAB = register("verdant_stone_brick_slab",
            properties -> new SlabBlock(properties.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block VERDANT_STONE_STAIRS = register("verdant_stone_stairs",
            properties -> new StairBlock(VERDANT_STONE.defaultBlockState(), properties.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block VERDANT_STONE_SLAB = register("verdant_stone_slab",
            properties -> new SlabBlock(properties.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Block VERDANT_STONE_WALL = register("verdant_stone_wall",
            properties -> new WallBlock(properties.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));

    private VerdantGroveBlocks() {}

    private static Block register(String path, Function<BlockBehaviour.Properties, Block> factory) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, path));
        Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                factory.apply(BlockBehaviour.Properties.of().setId(blockKey)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, path));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey)));
        return block;
    }

    public static void initialize() {
        CartographyMod.LOGGER.info("Registered SeakR Verdant Grove blocks and material families.");
    }
}
