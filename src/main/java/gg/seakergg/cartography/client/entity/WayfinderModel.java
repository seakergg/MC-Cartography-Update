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

/** Hand-built low-poly/pixel-art model with a swaying leaf tail and woodland crest. */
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
    private final ModelPart tail;
    private final ModelPart leftEar;
    private final ModelPart rightEar;

    public WayfinderModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.frontLeftLeg = root.getChild("front_left_leg");
        this.frontRightLeg = root.getChild("front_right_leg");
        this.backLeftLeg = root.getChild("back_left_leg");
        this.backRightLeg = root.getChild("back_right_leg");
        this.crest = this.head.getChild("crest");
        this.tail = root.getChild("tail");
        this.leftEar = this.head.getChild("left_ear");
        this.rightEar = this.head.getChild("right_ear");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -3.0F, -6.0F, 10.0F, 6.0F, 12.0F)
                .texOffs(0, 20).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 3.0F, 9.0F),
                PartPose.offset(0.0F, 17.0F, 1.0F));

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(36, 30).addBox(-1.0F, 0.0F, -6.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 15.0F, -6.0F));

        // Ears and leaf crest are children of the head, so they follow its gaze.
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(48, 30).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(3.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(56, 30).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-3.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(8, 34).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));

        // A tapered-looking, leaf-tipped tail gives the silhouette a distinctive profile.
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(32, 34).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F)
                .texOffs(32, 42).addBox(-2.5F, -1.0F, 5.0F, 5.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 17.0F, 6.5F));

        root.addOrReplaceChild("front_left_leg", leg(), PartPose.offset(3.5F, 19.0F, -4.0F));
        root.addOrReplaceChild("front_right_leg", leg(), PartPose.offset(-3.5F, 19.0F, -4.0F));
        root.addOrReplaceChild("back_left_leg", leg(), PartPose.offset(3.5F, 19.0F, 5.0F));
        root.addOrReplaceChild("back_right_leg", leg(), PartPose.offset(-3.5F, 19.0F, 5.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder leg() {
        return CubeListBuilder.create().texOffs(16, 48)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        float swing = state.walkAnimationPos * 0.65F;
        float amount = state.walkAnimationSpeed;
        float idle = state.ageInTicks;

        this.frontLeftLeg.xRot = Mth.cos(swing) * 0.9F * amount;
        this.backRightLeg.xRot = Mth.cos(swing) * 0.9F * amount;
        this.frontRightLeg.xRot = Mth.cos(swing + Mth.PI) * 0.9F * amount;
        this.backLeftLeg.xRot = Mth.cos(swing + Mth.PI) * 0.9F * amount;

        this.body.y = 17.0F + Mth.sin(swing * 2.0F) * 0.35F * amount
                + Mth.sin(idle * 0.08F) * 0.12F;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD + Mth.sin(idle * 0.045F) * 0.035F;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD + Mth.sin(idle * 0.11F) * 0.025F
                + Mth.cos(idle * 0.035F) * 0.018F;
        this.crest.zRot = Mth.sin(idle * 0.08F) * 0.07F + Mth.cos(swing * 0.5F) * 0.025F * amount;
        this.crest.xRot = Mth.sin(idle * 0.06F) * 0.035F;
        this.tail.y = 17.0F + Mth.sin(swing * 2.0F - 0.45F) * 0.18F * amount;
        this.tail.yRot = Mth.sin(idle * 0.09F) * 0.18F + Mth.cos(swing) * 0.12F * amount;
        this.tail.xRot = -0.12F + Mth.sin(idle * 0.07F) * 0.035F
                - amount * 0.08F;

        // Small, alternating ear flicks make the animal feel alert without looking frantic.
        float earFlick = Mth.sin(idle * 0.19F) * 0.045F;
        float earListening = Mth.cos(idle * 0.055F) * 0.025F;
        this.leftEar.zRot = -0.08F + earFlick + earListening;
        this.rightEar.zRot = 0.08F - earFlick + earListening;
        this.leftEar.xRot = Mth.sin(idle * 0.13F) * 0.025F;
        this.rightEar.xRot = -Mth.sin(idle * 0.13F) * 0.025F;
    }
}
