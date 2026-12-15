package automandza.convenient_additions.client.model.animal;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class HamsterRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimState = new AnimationState();
    public final AnimationState stretchAnimState = new AnimationState();
    public final AnimationState noseMoveAnimState = new AnimationState();
    public double hamsterScale;
}
