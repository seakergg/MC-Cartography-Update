package gg.seakergg.cartography.item;

import gg.seakergg.cartography.book.BookTier;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Handles the Map Book's material progression at a vanilla Cartography Table. */
public final class MapBookTableUpgrade {
    private MapBookTableUpgrade() {}

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                tryUpgrade(player, level, hand));
    }

    private static InteractionResult tryUpgrade(Player player, Level level, InteractionHand hand) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.getBlockState(player.blockPosition()).is(Blocks.CARTOGRAPHY_TABLE)) {
            // The callback supplies the clicked block position through its hit result.
            return InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult tryUpgrade(
            Player player, Level level, InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (player.isSpectator()
                || !level.getBlockState(hit.getBlockPos()).is(Blocks.CARTOGRAPHY_TABLE)) {
            return InteractionResult.PASS;
        }

        ItemStack book = player.getItemInHand(hand);
        ItemStack material = player.getItemInHand(
                hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(book.getItem() instanceof MapBookItem)) {
            ItemStack swapped = book;
            book = material;
            material = swapped;
        }
        if (!(book.getItem() instanceof MapBookItem) || material.isEmpty()) {
            return InteractionResult.PASS;
        }

        BookTier current = MapBookItem.getTier(book);
        BookTier next = current.next().orElse(null);
        if (next == null
                || !next.upgradeIngredient().equals(BuiltInRegistries.ITEM.getKey(material.getItem()).toString())) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) return InteractionResult.SUCCESS;

        try {
            MapBookItem.upgrade(book, BuiltInRegistries.ITEM.getKey(material.getItem()).toString());
            if (!player.getAbilities().instabuild) material.shrink(1);
            player.sendSystemMessage(Component.translatable(
                    "message.cartography.map_book.upgraded", next.modelKey()));
            return InteractionResult.SUCCESS;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            player.sendSystemMessage(Component.translatable("message.cartography.map_book.upgrade_failed"));
            return InteractionResult.FAIL;
        }
    }
}
