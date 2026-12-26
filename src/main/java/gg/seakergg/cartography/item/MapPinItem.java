package gg.seakergg.cartography.item;

import net.minecraft.world.item.Item;

/** A reusable marker item for naming and placing map waypoints. */
public final class MapPinItem extends Item {
    public MapPinItem(Properties properties) {
        super(properties.stacksTo(16));
    }
}
