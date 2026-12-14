package automandza.convenient_additions.client.renderer;

import automandza.convenient_additions.client.model.animal.HamsterModel;
import automandza.convenient_additions.entity.HamsterEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class HamsterRenderer extends MobRenderer<HamsterEntity, LivingEntityRenderState, HamsterModel> {
    public HamsterRenderer(EntityRendererProvider.Context context){
        super(context, new HamsterModel(context.bakeLayer(ModelLayers.COW)), 0.7f);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return null;
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState livingEntityRenderState) {
        return null;
    }
}
