package gg.seakergg.cartography.item;

import gg.seakergg.cartography.book.MapBookContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

/** A reusable marker item for naming and placing map waypoints. */
public final class MapPinItem extends Item {
    private static final int DEFAULT_COLOR = 0xD94B45;

    public MapPinItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    /**
     * Use the pin while holding a Map Book in the other hand to add a waypoint
     * to the most recently stored map. The pin is reusable; its custom name and
     * dyed color become the waypoint label and color.
     */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack pin = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack book = player.getItemInHand(otherHand);
        if (!(book.getItem() instanceof MapBookItem)) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        MapBookContents contents = MapBookItem.getContents(book);
        if (contents.maps().isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.cartography.map_pin.no_maps"));
            return InteractionResult.FAIL;
        }

        BlockPos position = player.blockPosition();
        MapBookContents.MapEntry target = contents.maps().getLast();
        String name = pin.has(DataComponents.CUSTOM_NAME)
                ? pin.getHoverName().getString()
                : "Waypoint " + position.getX() + ", " + position.getZ();
        int color = DyedItemColor.getOrDefault(pin, DEFAULT_COLOR);
        MapBookContents.Waypoint waypoint = new MapBookContents.Waypoint(
                name, level.dimension().identifier().toString(),
                position.getX(), position.getY(), position.getZ(), color);

        try {
            MapBookItem.addWaypoint(book, target.mapId(), waypoint);
            player.sendSystemMessage(Component.translatable(
                    "message.cartography.map_pin.placed", name));
            return InteractionResult.SUCCESS;
        } catch (IllegalArgumentException exception) {
            player.sendSystemMessage(Component.translatable(
                    "message.cartography.map_pin.duplicate", name));
            return InteractionResult.FAIL;
        }
    }
}
