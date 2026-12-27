package gg.seakergg.cartography.entity;

import gg.seakergg.cartography.CartographyMod;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

/** Entity type and natural-spawn registration for the Cartography Update. */
public final class CartographyEntities {
    public static final ResourceKey<EntityType<?>> WAYFINDER_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "wayfinder")
    );

    public static final EntityType<WayfinderEntity> WAYFINDER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            WAYFINDER_KEY,
            FabricEntityType.Builder.createMob(
                    WayfinderEntity::new,
                    MobCategory.CREATURE,
                    builder -> builder.spawnPlacement(
                            SpawnPlacementTypes.ON_GROUND,
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            net.minecraft.world.entity.animal.Animal::checkAnimalSpawnRules
                    )
            )
                    .sized(0.82F, 0.92F)
                    .clientTrackingRange(8)
                    .build(WAYFINDER_KEY)
    );

    private CartographyEntities() {}

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(WAYFINDER, WayfinderEntity.createAttributes());

        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(
                        Biomes.OLD_GROWTH_PINE_TAIGA,
                        Biomes.OLD_GROWTH_SPRUCE_TAIGA,
                        Biomes.BIRCH_FOREST,
                        Biomes.OLD_GROWTH_BIRCH_FOREST
                ),
                MobCategory.CREATURE,
                WAYFINDER,
                7,
                1,
                2
        );
        CartographyMod.LOGGER.info("Registered the Wayfinder and its woodland spawn rules.");
    }
}
