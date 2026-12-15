package automandza.convenient_additions.client.model.animal;

import automandza.convenient_additions.ConvenientAdditionsMod;
import automandza.convenient_additions.client.model.animations.HamsterAnimations;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class HamsterModel extends EntityModel<HamsterRenderState> {
    // This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
    //public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromnamespaceandpath(ConvenientAdditionsMod.MODID, "hamster_model"), "main");
    private final ModelPart BackLegs;
    private final ModelPart Head;
    private final ModelPart LeftEar;
    private final ModelPart RightEar;
    private final ModelPart Eyes;
    private final ModelPart FrontLegs;
    private final ModelPart Body;

    private final KeyframeAnimation walkingAnim;
    private final KeyframeAnimation idleAnim;
    private final KeyframeAnimation stretchAnim;
    private final KeyframeAnimation noseMoveAnim;

    public HamsterModel(ModelPart root){
        super(root);
        this.BackLegs = root.getChild("BackLegs");
        this.Head = root.getChild("head");
        this.LeftEar = this.Head.getChild("LeftEar");
        this.RightEar = this.Head.getChild("RightEar");
        this.Eyes = this.Head.getChild("Eyes");
        this.FrontLegs = root.getChild("FrontLegs");
        this.Body = root.getChild("body");

        this.walkingAnim = HamsterAnimations.walking.bake(root);
        this.idleAnim = HamsterAnimations.idle.bake(root);
        this.stretchAnim = HamsterAnimations.stretch.bake(root);
        this.noseMoveAnim = HamsterAnimations.noseMove.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        //partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 0F, 0F, 0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        //partdefinition.addOrReplaceChild("left_hind_leg",   CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 0F, 0F, 0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        //partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 0F, 0F, 0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        //partdefinition.addOrReplaceChild("left_front_leg",   CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 0F, 0F, 0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        PartDefinition BackLegs = partdefinition.addOrReplaceChild("BackLegs", CubeListBuilder.create().texOffs(0, 0).addBox(3.0F, -1.0F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 24.0F, 3.0F));

        PartDefinition Head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 4).addBox(-1.0F, -0.8F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.0F, -3.0F));

        PartDefinition LeftEar = Head.addOrReplaceChild("LeftEar", CubeListBuilder.create(), PartPose.offset(2.0F, -2.0F, 0.0F));

        PartDefinition LeftEar_r1 = LeftEar.addOrReplaceChild("LeftEar_r1", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -3.0F, -1.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0006F, 1.1651F, -0.0436F, -0.1309F, -0.0873F));

        PartDefinition RightEar = Head.addOrReplaceChild("RightEar", CubeListBuilder.create(), PartPose.offset(-2.0F, -2.0F, 0.0F));

        PartDefinition RightEar_r1 = RightEar.addOrReplaceChild("RightEar_r1", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -3.0F, -1.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 0.0F, 1.3F, -0.0436F, 0.1309F, 0.0873F));

        PartDefinition Eyes = Head.addOrReplaceChild("Eyes", CubeListBuilder.create().texOffs(20, 0).addBox(0.4F, -0.9F, -0.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-1.4F, -0.9F, -0.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.3F, 0.0F));

        PartDefinition FrontLegs = partdefinition.addOrReplaceChild("FrontLegs", CubeListBuilder.create().texOffs(0, 3).addBox(-1.1F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 3).addBox(-3.5F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.8F, 24.0F, -1.0F));

        PartDefinition Body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.4F, -1.7F, -0.8F, 6.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.4F, 19.8F, -2.2F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(HamsterRenderState state) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        this.walkingAnim.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1f, 1f);
        this.idleAnim.apply(state.idleAnimState, state.ageInTicks, 1f);
    }

    private void applyHeadRotation(float headYaw, float headPitch) {
        headYaw = Mth.clamp(headYaw, -30f, 30f);
        headPitch = Mth.clamp(headPitch, -25f, 45);

        this.Head.yRot = headYaw * ((float)Math.PI / 180f);
        this.Head.xRot = headPitch *  ((float)Math.PI / 180f);
    }
}
