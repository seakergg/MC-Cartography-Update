package gg.seakergg.cartography.client;

import gg.seakergg.cartography.client.screen.MapBookScreen;
import gg.seakergg.cartography.item.MapBookItem;
import gg.seakergg.cartography.network.ImportMapPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/** Client-only entrypoint for opening the Map Book screen. */
public final class CartographyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack held = player.getItemInHand(hand);
            if (!(held.getItem() instanceof MapBookItem)) {
                return InteractionResult.PASS;
            }

            Minecraft.getInstance().gui.setScreen(new MapBookScreen(held, hand == InteractionHand.MAIN_HAND));
            return InteractionResult.SUCCESS;
        });
    }
}
