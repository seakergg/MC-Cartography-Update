package gg.seakergg.cartography.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Reusable marker item; the client opens a destination picker before sending a server request. */
public final class MapPinItem extends Item {
    public MapPinItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack book = player.getItemInHand(otherHand);
        return book.getItem() instanceof MapBookItem
                ? InteractionResult.SUCCESS
                : InteractionResult.PASS;
    }
}
