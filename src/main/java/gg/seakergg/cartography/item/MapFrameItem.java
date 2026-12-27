package gg.seakergg.cartography.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.ItemFrameItem;

/**
 * A themed crafting item that places a vanilla Item Frame entity.
 * Vanilla frame behavior supplies map insertion, rotation, persistence, and rendering.
 */
public final class MapFrameItem extends ItemFrameItem {
    public MapFrameItem(Properties properties) {
        super(vanillaItemFrameType(), properties);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends HangingEntity> vanillaItemFrameType() {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(
                Identifier.fromNamespaceAndPath("minecraft", "item_frame"));
        if (type == null) {
            throw new IllegalStateException("Vanilla item_frame entity type is not registered");
        }
        return (EntityType<? extends HangingEntity>) type;
    }
}
