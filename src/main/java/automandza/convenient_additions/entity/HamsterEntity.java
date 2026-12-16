package automandza.convenient_additions.entity;

import automandza.convenient_additions.init.ConvenientAdditionsModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Predicate;


public class HamsterEntity extends Animal {
    public final double DEFAULT_HAMSTER_SCALE = 0.9d;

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
                        if (!this.isInWater() && Math.random()*100f <= 40f) {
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
        goalSelector.addGoal(2, new BreedGoal(this, 1d));
        goalSelector.addGoal(3, new TemptGoal(this, 1d, stack -> stack.is(Items.WHEAT_SEEDS), false));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.5d));
    }

    public static AttributeSupplier.Builder createAttributes(){
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 5d)
                .add(Attributes.MOVEMENT_SPEED, 0.2d);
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


    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        //if (!player.level().isClientSide()) {
            ItemStack itemStack = player.getItemInHand(hand);
            double hamsterScale = this.getPersistentData().getDoubleOr("hamster_scale", DEFAULT_HAMSTER_SCALE);
            double itemFoodValue = getHamsterFoodValueFromItem(itemStack);
            if (itemStack.getItem() != Items.WHEAT_SEEDS && !itemStack.isEmpty() && itemFoodValue < hamsterScale * 0.03d) {
                itemStack.shrink(1);
                this.getPersistentData().putDouble("hamster_scale", Math.min(100, hamsterScale + itemFoodValue));
                this.setHitboxScale(this.getPersistentData().getDoubleOr("hamster_scale", DEFAULT_HAMSTER_SCALE));
                if (this.getPersistentData().getDoubleOr("hamster_scale", DEFAULT_HAMSTER_SCALE) < 7d) {
                    this.makeSound(SoundEvents.FOX_EAT);
                } else {
                    this.makeSound(SoundEvents.PLAYER_BURP);
                }
                return InteractionResult.SUCCESS;
            }
        //}
        return super.mobInteract(player, hand);
    }

    public double getHamsterFoodValueFromItem(ItemStack foodStack){
        if (foodStack.is(ItemTags.create(Identifier.parse("minecraft:chicken_food")))){
            return 0.01d;
        }
        if (
                foodStack.is(ItemTags.create(Identifier.parse("minecraft:rabbit_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:fox_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:horse_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:pig_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:cow_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("c:flowers")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:leaves")))){
                    return 0.04d;
        }
        if(foodStack.is(ItemTags.create(Identifier.parse("c:foods"))) || foodStack.is(ItemTags.create(Identifier.parse("minecraft:eggs"))) || foodStack.getItem() == Items.STICK){
            return 0.1d;
        }
        return 0.4d;
    }

    public double getHamsterScale(){
        return this.getPersistentData().getDoubleOr("hamster_scale", DEFAULT_HAMSTER_SCALE);
    }

    @Override
    public void setPos(double x, double y, double z) {
        this.setPosRaw(x, y, z);
        this.setHitboxScale(this.getPersistentData().getDoubleOr("hamster_scale", DEFAULT_HAMSTER_SCALE));
    }

    private void setHitboxScale(double scale){
        double sMult = 0.4d;
        this.setBoundingBox(new AABB(this.getX()-scale*sMult*0.5d, this.getY(), this.getZ()-scale*sMult*0.5d, this.getX()+scale*sMult*0.5d, this.getY()+scale*sMult, this.getZ()+scale*sMult*0.5d));
    }




    // region Sounds

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ARMADILLO_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    @Override
    protected void playEatingSound() {
        this.makeSound(SoundEvents.ARMADILLO_EAT);
    }

    //endregion
}
