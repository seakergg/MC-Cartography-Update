package gg.seakergg.cartography.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemFrameItem;

/**
 * A themed crafting item that places a vanilla Item Frame entity.
 * Vanilla frame behavior supplies map insertion, rotation, persistence, and rendering.
 */
public final class MapFrameItem extends ItemFrameItem {
    public MapFrameItem(Properties properties) {
        super(EntityType.ITEM_FRAME, properties);
    }
}
