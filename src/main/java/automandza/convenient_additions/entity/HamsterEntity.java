package automandza.convenient_additions.entity;

import automandza.convenient_additions.init.ConvenientAdditionsModEntities;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BegGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
                randomIdleAnimID = (int) Math.round(Math.random() * 2d);
                switch (randomIdleAnimID) {
                    case 1:
                        // nose move
                        this.animationTimeout = 60 + (int) Math.round(Math.random() * 50);
                        this.noseMoveAnimState.start(this.tickCount);
                        break;
                    case 2:
                        // stretch
                        this.animationTimeout = 60 + (int) Math.round(Math.random() * 50);
                        this.stretchAnimState.start(this.tickCount);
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
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.4d));
    }

    public static AttributeSupplier.Builder createAttributes(){
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 5d)
                .add(Attributes.MOVEMENT_SPEED, 0.2d);
    }

    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
    }

    protected void addAdditionalSaveData(@NonNull ValueOutput output) {
        super.addAdditionalSaveData(output);
    }

    protected void readAdditionalSaveData(@NonNull ValueInput input) {
        super.readAdditionalSaveData(input);
    }

    public SpawnGroupData finalizeSpawn(@NonNull ServerLevelAccessor level, @NonNull DifficultyInstance difficulty, @NonNull EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
       return ConvenientAdditionsModEntities.HAMSTER.get().create(serverLevel, EntitySpawnReason.BREEDING);
    }

    public boolean isFood(@Nullable ItemStack iStack){
        if (iStack == null || iStack.isEmpty()){
            return false;
        }
        return true;
    }

    protected void applyImplicitComponents(@NonNull DataComponentGetter components) {
        this.applyImplicitComponentIfPresent(components, DataComponents.COW_VARIANT);
        this.applyImplicitComponentIfPresent(components, DataComponents.COW_SOUND_VARIANT);
        super.applyImplicitComponents(components);
    }

    protected <T> boolean applyImplicitComponent(@NonNull DataComponentType<T> type, @NonNull T value) {
        return super.applyImplicitComponent(type, value);
    }
}
