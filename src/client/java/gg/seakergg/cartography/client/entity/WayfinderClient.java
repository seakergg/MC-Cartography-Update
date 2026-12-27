package gg.seakergg.cartography.client.entity;

import gg.seakergg.cartography.entity.CartographyEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class WayfinderClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(WayfinderModel.LAYER, WayfinderModel::createBodyLayer);
        EntityRenderers.register(CartographyEntities.WAYFINDER, WayfinderRenderer::new);
    }
}
