package gg.seakergg.cartography.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.ParameterUtils;
import terrablender.api.ParameterUtils.ParameterPointListBuilder;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

import static terrablender.api.ParameterUtils.*;

 /** A low-weight, narrow climate pocket for the SeakR Verdant Grove. */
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
        new ParameterPointListBuilder()
                .temperature(Temperature.span(Temperature.TEMPERATE, Temperature.WARM))
                .humidity(Humidity.WET)
                .continentalness(Continentalness.INLAND)
                .erosion(Erosion.EROSION_0, Erosion.EROSION_1)
                .depth(Depth.SURFACE)
                .weirdness(Weirdness.MID_SLICE_NORMAL_ASCENDING, Weirdness.MID_SLICE_NORMAL_DESCENDING)
                .build()
                .forEach(point -> this.addBiome(mapper, point, BIOME));
    }
}
