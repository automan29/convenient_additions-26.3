package automandza.convenient_additions.entity;

import automandza.convenient_additions.init.ConvenientAdditionsModEntities;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;


public class HamsterEntity extends Animal {
    public AnimationState idleAnimState = new AnimationState();
    public AnimationState stretchAnimState = new AnimationState();
    public AnimationState noseMoveAnimState = new AnimationState();

    private int animationTimeout = 0;
    int randomIdleAnimID;

    public HamsterEntity(EntityType<? extends HamsterEntity> type, Level level){
        super(type, level);
    }

    // Animate me!
    private void setupAnimationStates() {
        if (!this.walkAnimation.isMoving()){
            if (this.animationTimeout <= 0) {
                this.randomIdleAnimID = (int) Math.round(Math.random() * 2d);
                switch (randomIdleAnimID) {
                    case 1:
                        // nose move
                        this.animationTimeout = 60 + (int) Math.round(Math.random() * 50);
                        this.noseMoveAnimState.start(this.tickCount);
                        break;
                    case 2:
                        if (!this.isInWater()) {
                            // stretch
                            this.animationTimeout = 60 + (int) Math.round(Math.random() * 50);
                            this.stretchAnimState.start(this.tickCount);
                        }
                        break;
                    default:
                        // idle
                        this.animationTimeout = 45 + (int) Math.round(Math.random() * 50);
                        this.idleAnimState.start(this.tickCount);
                        break;
                }
            } else {
                this.animationTimeout--;
            }
        } else {
            this.noseMoveAnimState.stop();
            this.stretchAnimState.stop();
            this.idleAnimState.stop();
        }
    }

    @Override
    public void tick(){
        super.tick();

        if(this.level().isClientSide()){
            this.setupAnimationStates();
        }
    }

    @Override
    protected void registerGoals(){
        super.registerGoals();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 3d));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.5d));
    }

    public static AttributeSupplier.Builder createAttributes(){
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 5d)
                .add(Attributes.MOVEMENT_SPEED, 0.2d);
    }

    public double getHamsterScale(float tickCount){
        return this.getPersistentData().getDoubleOr("hamster_scale", 1d);
    }



    public SpawnGroupData finalizeSpawn(@NonNull ServerLevelAccessor level, @NonNull DifficultyInstance difficulty, @NonNull EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
       return ConvenientAdditionsModEntities.HAMSTER.get().create(serverLevel, EntitySpawnReason.BREEDING);
    }

    public boolean isFood(@Nullable ItemStack iStack){
        return iStack.getItem() == Items.WHEAT_SEEDS;
    }


    /*@Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        double hamsterScale = this.getPersistentData().getDoubleOr("hamster_scale", 1d);
        if (itemStack.getItem() != Items.WHEAT_SEEDS && !itemStack.isEmpty()) {
            itemStack.shrink(1);
            this.getPersistentData().putDouble("hamster_scale", Math.min(80, hamsterScale + (Math.max(1d, hamsterScale) * 0.02d)));
            this.setHitboxScale(this.getPersistentData().getDoubleOr("hamster_scale", 1d));
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void setPos(double x, double y, double z) {
        this.setPosRaw(x, y, z);
        this.setHitboxScale(Math.max(1d, this.getPersistentData().getDoubleOr("hamster_scale", 1d)));
    }

    private void setHitboxScale(double scale){
        double sMult = 0.6d;
        this.setBoundingBox(new AABB(this.getX()-scale*sMult*0.5d, this.getY(), this.getZ()-scale*sMult*0.5d, this.getX()+scale*sMult*0.5d, this.getY()+scale*sMult, this.getZ()+scale*sMult*0.5d));
    }*/
}
