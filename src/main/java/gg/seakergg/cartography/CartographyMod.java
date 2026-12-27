package gg.seakergg.cartography;

import gg.seakergg.cartography.component.MapBookComponents;
import gg.seakergg.cartography.block.VerdantGroveBlocks;
import gg.seakergg.cartography.worldgen.VerdantGroveRegion;
import terrablender.api.Regions;
import terrablender.api.MaterialRuleManager;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import terrablender.api.TerraBlenderApi;
import gg.seakergg.cartography.entity.CartographyEntities;
import gg.seakergg.cartography.item.MapBookItems;
import gg.seakergg.cartography.item.MapBookTableUpgrade;
import gg.seakergg.cartography.network.ImportMapPayload;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entrypoint for The Cartography Update. */
public final class CartographyMod implements ModInitializer, TerraBlenderApi {
    public static final String MOD_ID = "cartography";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("The Cartography Update is initializing.");
        MapBookComponents.initialize();
        VerdantGroveBlocks.initialize();
        CartographyEntities.initialize();
        MapBookItems.initialize();
        MapBookTableUpgrade.register();
        ImportMapPayload.register();
    }

    @Override
    public void onTerraBlenderInitialized() {
        Regions.register(new VerdantGroveRegion());
        // A randomized vertical gradient creates a broad, irregular Stone -> Verdant Stone seam.
        // The lower bound keeps the vanilla bedrock floor intact.
        MaterialRuleManager.addRules(MaterialRuleManager.RuleCategory.OVERWORLD, MOD_ID,
                registries -> MaterialRules.ifTrue(
                        MaterialRules.yBlockCheck(VerticalAnchor.aboveBottom(5), 0),
                        MaterialRules.ifTrue(
                                MaterialRules.verticalGradient(
                                        "cartography:verdant_stone_transition",
                                        VerticalAnchor.absolute(18),
                                        VerticalAnchor.absolute(42)),
                                MaterialRules.state(VerdantGroveBlocks.VERDANT_STONE.defaultBlockState())
                        )
                ));
        LOGGER.info("Registered the SeakR Verdant Grove biome region and its blended stone strata.");
    }
}
