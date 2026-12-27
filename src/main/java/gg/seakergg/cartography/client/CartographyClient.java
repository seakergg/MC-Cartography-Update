package gg.seakergg.cartography.client;

import gg.seakergg.cartography.client.screen.MapBookScreen;
import gg.seakergg.cartography.client.screen.WaypointMapSelectorScreen;
import gg.seakergg.cartography.item.MapBookItem;
import gg.seakergg.cartography.item.MapPinItem;
import gg.seakergg.cartography.network.ImportMapPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Client-only entrypoint for opening the Map Book screen. */
public final class CartographyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerBundleContentsTooltip();
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack held = player.getItemInHand(hand);
            Minecraft minecraft = Minecraft.getInstance();

            if (held.getItem() instanceof MapPinItem) {
                InteractionHand bookHand = hand == InteractionHand.MAIN_HAND
                        ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                ItemStack book = player.getItemInHand(bookHand);
                if (!(book.getItem() instanceof MapBookItem)) return InteractionResult.PASS;
                minecraft.gui.setScreen(new WaypointMapSelectorScreen(
                        bookHand == InteractionHand.MAIN_HAND, book));
                return InteractionResult.SUCCESS;
            }

            if (!(held.getItem() instanceof MapBookItem)) {
                return InteractionResult.PASS;
            }

            minecraft.gui.setScreen(new MapBookScreen(held, hand == InteractionHand.MAIN_HAND));
            return InteractionResult.SUCCESS;
        });
    }

    /**
     * Adds a readable text inventory to the vanilla Bundle tooltip. The native
     * bundle preview and capacity bar remain unchanged.
     */
    private static void registerBundleContentsTooltip() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipFlag, lines) -> {
            if (!stack.is(Items.BUNDLE)) return;
            BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
            if (contents == null || contents.isEmpty()) return;

            List<ItemStack> entries = contents.itemCopies().toList();
            lines.add(Component.empty());
            lines.add(Component.translatable(
                    "tooltip.cartography.bundle.contents", entries.size()).withStyle(ChatFormatting.GOLD));

            int shown = Math.min(entries.size(), 6);
            for (int index = 0; index < shown; index++) {
                ItemStack entry = entries.get(index);
                lines.add(Component.literal("• " + entry.getHoverName().getString()
                        + " ×" + entry.getCount()).withStyle(ChatFormatting.GRAY));
            }
            if (entries.size() > shown) {
                lines.add(Component.translatable(
                        "tooltip.cartography.bundle.more", entries.size() - shown)
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        });
    }
}
