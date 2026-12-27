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
import net.minecraft.world.phys.BlockHitResult;

/** Handles the Map Book's material progression at a vanilla Cartography Table. */
public final class MapBookTableUpgrade {
    private MapBookTableUpgrade() {}

    public static void register() {
        UseBlockCallback.EVENT.register(MapBookTableUpgrade::tryUpgrade);
    }

    private static InteractionResult tryUpgrade(
            Player player, Level level, InteractionHand hand, BlockHitResult hit) {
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
        String materialId = BuiltInRegistries.ITEM.getKey(material.getItem()).toString();
        if (next == null || !next.upgradeIngredient().equals(materialId)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) return InteractionResult.SUCCESS;

        try {
            MapBookItem.upgrade(book, materialId);
            if (!player.getAbilities().instabuild) material.shrink(1);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            player.sendSystemMessage(Component.translatable(
                    "message.cartography.map_book.upgraded", next.modelKey()));
            return InteractionResult.SUCCESS;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            player.sendSystemMessage(Component.translatable("message.cartography.map_book.upgrade_failed"));
            return InteractionResult.FAIL;
        }
    }
}
