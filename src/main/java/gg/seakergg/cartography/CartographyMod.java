package gg.seakergg.cartography;

import gg.seakergg.cartography.component.MapBookComponents;
import gg.seakergg.cartography.block.MapDisplayBlocks;
import gg.seakergg.cartography.item.MapBookItems;
import gg.seakergg.cartography.item.MapBookTableUpgrade;
import gg.seakergg.cartography.network.ImportMapPayload;
import gg.seakergg.cartography.network.SortInventoryPayload;
import gg.seakergg.cartography.network.PlaceWaypointPayload;
import gg.seakergg.cartography.network.ManageMapBookPayload;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entrypoint for The Cartography Update. */
public final class CartographyMod implements ModInitializer {
    public static final String MOD_ID = "cartography";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("The Cartography Update is initializing.");
        MapBookComponents.initialize();
        MapBookItems.initialize();
        MapDisplayBlocks.initialize();
        MapBookTableUpgrade.register();
        ImportMapPayload.register();
        SortInventoryPayload.register();
        PlaceWaypointPayload.register();
        ManageMapBookPayload.register();
    }
}
