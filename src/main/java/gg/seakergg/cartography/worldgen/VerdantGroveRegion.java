package gg.seakergg.cartography.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

/** A deliberately uncommon, compact-feeling woodland climate region. */
public final class VerdantGroveRegion extends Region {
    public static final ResourceKey<Biome> BIOME = ResourceKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath("cartography", "verdant_grove")
    );

    public VerdantGroveRegion() {
        super(Identifier.fromNamespaceAndPath("cartography", "verdant_grove_region"),
                RegionType.OVERWORLD, 1);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        this.addBiomeSimilar(mapper, Biomes.BIRCH_FOREST, BIOME);
    }
}
