package gg.seakergg.cartography.client.entity;

import gg.seakergg.cartography.entity.WayfinderEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class WayfinderRenderer extends MobRenderer<WayfinderEntity, LivingEntityRenderState, WayfinderModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            "cartography", "textures/entity/wayfinder.png"
    );

    public WayfinderRenderer(EntityRendererProvider.Context context) {
        super(context, new WayfinderModel(context.bakeLayer(WayfinderModel.LAYER)), 0.35F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
