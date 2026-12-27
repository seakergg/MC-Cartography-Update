package gg.seakergg.cartography.client;

import gg.seakergg.cartography.client.screen.MapBookScreen;
import gg.seakergg.cartography.client.entity.WayfinderModel;
import gg.seakergg.cartography.client.entity.WayfinderRenderer;
import gg.seakergg.cartography.entity.CartographyEntities;
import gg.seakergg.cartography.item.MapBookItem;
import gg.seakergg.cartography.network.ImportMapPayload;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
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
        EntityModelLayerRegistry.registerModelLayer(WayfinderModel.LAYER, WayfinderModel::createBodyLayer);
        EntityRenderers.register(CartographyEntities.WAYFINDER, WayfinderRenderer::new);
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
