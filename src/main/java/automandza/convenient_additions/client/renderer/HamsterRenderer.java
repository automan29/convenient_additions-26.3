package automandza.convenient_additions.client.renderer;

import automandza.convenient_additions.ConvenientAdditionsMod;
import automandza.convenient_additions.client.model.animal.HamsterModel;
import automandza.convenient_additions.client.model.animal.HamsterRenderState;
import automandza.convenient_additions.entity.HamsterEntity;
import automandza.convenient_additions.init.ConvAddModCustomResourceLoc;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class HamsterRenderer extends MobRenderer<HamsterEntity, HamsterRenderState, HamsterModel> {
    public HamsterRenderer(EntityRendererProvider.Context context){
        super(context, new HamsterModel(context.bakeLayer(ConvAddModCustomResourceLoc.HAMSTER)), 0.8f);
    }

    @Override
    public HamsterRenderState createRenderState() {
        return new HamsterRenderState();
    }

    @Override
    public Identifier getTextureLocation(HamsterRenderState hamsterRenderState) {
        return Identifier.fromNamespaceAndPath(ConvenientAdditionsMod.MODID, "textures/entity/hamster_texture.png");
    }

    protected void scale(HamsterRenderState state, PoseStack poseStack) {
        float hamScale = (float) state.hamsterScale;

        poseStack.scale(hamScale, hamScale, hamScale);
    }

    @Override
    public void extractRenderState(HamsterEntity entity, HamsterRenderState state, float partialTicks){
        super.extractRenderState(entity, state, partialTicks);

        state.idleAnimState.copyFrom(entity.idleAnimState);
        state.noseMoveAnimState.copyFrom(entity.noseMoveAnimState);
        state.stretchAnimState.copyFrom(entity.stretchAnimState);

        state.hamsterScale = entity.getHamsterScale(partialTicks);
    }
}
