package gg.seakergg.cartography.client.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Hand-built low-poly/pixel-art model: domed back, leaf crest, four short legs. */
public final class WayfinderModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("cartography", "wayfinder"), "main"
    );

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontRightLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart backRightLeg;
    private final ModelPart crest;

    public WayfinderModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.frontLeftLeg = root.getChild("front_left_leg");
        this.frontRightLeg = root.getChild("front_right_leg");
        this.backLeftLeg = root.getChild("back_left_leg");
        this.backRightLeg = root.getChild("back_right_leg");
        this.crest = root.getChild("crest");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -3.0F, -6.0F, 10.0F, 6.0F, 12.0F)
                .texOffs(0, 20).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 3.0F, 9.0F),
                PartPose.offset(0.0F, 17.0F, 1.0F));

        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(36, 13).addBox(-1.0F, 0.0F, -6.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(48, 0).addBox(-4.0F, -5.0F, -2.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(48, 0).addBox(2.0F, -5.0F, -2.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 15.0F, -6.0F));

        root.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(8, 34).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 11.0F, -6.0F));

        root.addOrReplaceChild("front_left_leg", leg(), PartPose.offset(3.5F, 19.0F, -4.0F));
        root.addOrReplaceChild("front_right_leg", leg(), PartPose.offset(-3.5F, 19.0F, -4.0F));
        root.addOrReplaceChild("back_left_leg", leg(), PartPose.offset(3.5F, 19.0F, 5.0F));
        root.addOrReplaceChild("back_right_leg", leg(), PartPose.offset(-3.5F, 19.0F, 5.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder leg() {
        return CubeListBuilder.create().texOffs(16, 36)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        float swing = state.walkAnimationPos * 0.65F;
        float amount = state.walkAnimationSpeed;
        this.frontLeftLeg.xRot = Mth.cos(swing) * 0.9F * amount;
        this.backRightLeg.xRot = Mth.cos(swing) * 0.9F * amount;
        this.frontRightLeg.xRot = Mth.cos(swing + Mth.PI) * 0.9F * amount;
        this.backLeftLeg.xRot = Mth.cos(swing + Mth.PI) * 0.9F * amount;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.crest.zRot = Mth.sin(state.ageInTicks * 0.08F) * 0.035F;
    }
}
