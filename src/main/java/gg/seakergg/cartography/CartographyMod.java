package gg.seakergg.cartography;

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
        // Map Book item registration and data components are the next milestone.
    }
}
