package automandza.convenient_additions.entity;

//imports
import automandza.convenient_additions.init.ConvenientAdditionsModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;







public class HamsterEntity extends Animal {
    public static final float DEFAULT_HAMSTER_SCALE = 1f;
    public static final float MAXIMUM_HAMSTER_SCALE = 120f;

    public AnimationState idleAnimState = new AnimationState();
    public AnimationState stretchAnimState = new AnimationState();
    public AnimationState noseMoveAnimState = new AnimationState();

    public static final EntityDataAccessor<Float> HAMSTER_SCALE_ACCESSOR = SynchedEntityData.defineId(HamsterEntity.class, EntityDataSerializers.FLOAT);

    private int animationTimeout = 0;
    int randomIdleAnimID;

    public HamsterEntity(EntityType<? extends HamsterEntity> type, Level level){
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(HAMSTER_SCALE_ACCESSOR, DEFAULT_HAMSTER_SCALE);
    }

    // Animate me!
    private void setupAnimationStates() {
        if (!this.walkAnimation.isMoving()){
            if (this.animationTimeout <= 0) {
                this.randomIdleAnimID = (int) Math.round(Math.random() * 2d);
                switch (randomIdleAnimID) {
                    case 1:
                        // nose move
                        this.animationTimeout = 45 + (int) Math.round(Math.random() * 70);
                        this.noseMoveAnimState.start(this.tickCount);
                        break;
                    case 2:
                        if (!this.isInWater() && Math.random()*100f <= 40f) {
                            // stretch
                            this.animationTimeout = 60 + (int) Math.round(Math.random() * 70);
                            this.stretchAnimState.start(this.tickCount);
                        }
                        break;
                    default:
                        // idle
                        this.animationTimeout = 60 + (int) Math.round(Math.random() * 70);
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

        if (this.level() instanceof ServerLevel svrLvl && this.getTarget() != null) {
            this.doHurtTarget(svrLvl, this.getTarget());
        }
    }

    @Override
    protected void registerGoals(){
        super.registerGoals();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 3d));
        goalSelector.addGoal(2, new BreedGoal(this, 1d));
        goalSelector.addGoal(3, new TemptGoal(this, 1d, stack -> getHamsterFoodValueFromItem(stack) < this.getHamsterScale()*0.03f, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Mob.class, 5, true, true, (target, var1) -> target instanceof Mob && !(target instanceof HamsterEntity) && this.getHamsterScale() > 35f));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.5d));
    }

    public static AttributeSupplier.Builder createAttributes(){
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 5d)
                .add(Attributes.MOVEMENT_SPEED, 0.2d);
    }

    public boolean canAttack(@NonNull LivingEntity target) {
        return !(target instanceof HamsterEntity) && target instanceof Mob;
    }

    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = target.hurtServer(level, this.damageSources().mobAttack(this), 9999);
        if (hurt) {
            float hamsterScale = Math.min(MAXIMUM_HAMSTER_SCALE, this.getHamsterScale() + 2f);
            this.setSyncedHamsterScale(hamsterScale);
            if (!this.level().isClientSide()){
                this.getPersistentData().putFloat("hamster_scale", hamsterScale);
            }
            this.playSound(SoundEvents.PLAYER_BURP, 2.5f, 0.7f);
        }
        return hurt;
    }

    public SpawnGroupData finalizeSpawn(@NonNull ServerLevelAccessor level, @NonNull DifficultyInstance difficulty, @NonNull EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
       return ConvenientAdditionsModEntities.HAMSTER.get().create(serverLevel, EntitySpawnReason.BREEDING);
    }

    public boolean isFood(@Nullable ItemStack iStack){
        if (iStack == null) return false;
        return iStack.getItem() == Items.WHEAT_SEEDS;
    }


    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        float hamsterScale = this.getHamsterScale();
        float itemFoodValue = getHamsterFoodValueFromItem(itemStack);
        if (itemStack.getItem() != Items.WHEAT_SEEDS && !itemStack.isEmpty() && itemFoodValue < hamsterScale * 0.03f && hamsterScale < MAXIMUM_HAMSTER_SCALE) {
            itemStack.shrink(1);
            hamsterScale = Math.min(MAXIMUM_HAMSTER_SCALE, hamsterScale + itemFoodValue);
            this.setSyncedHamsterScale(hamsterScale);
            if (!this.level().isClientSide()){
                this.getPersistentData().putFloat("hamster_scale", hamsterScale);
            }
            this.setHitboxScale(hamsterScale);
            if (hamsterScale < 5f) {
                this.playSound(SoundEvents.FOX_EAT, 0.7f, 1.4f-(hamsterScale*0.09f));
            } else {
                this.playSound(SoundEvents.PLAYER_BURP, Math.min(3f, 0.7f+(hamsterScale*0.01f)),1f);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public float getHamsterFoodValueFromItem(ItemStack foodStack){
        if (foodStack.isEmpty()){
            return 9999f;
        }

        if (foodStack.is(ItemTags.create(Identifier.parse("minecraft:chicken_food")))){
            return 0.01f;
        }
        if (
                foodStack.is(ItemTags.create(Identifier.parse("minecraft:rabbit_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:fox_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:horse_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:pig_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:cow_food")))
                || foodStack.is(ItemTags.create(Identifier.parse("c:flowers")))
                || foodStack.is(ItemTags.create(Identifier.parse("minecraft:leaves")))){
                    return 0.04f;
        }
        if(foodStack.is(ItemTags.create(Identifier.parse("c:foods"))) || foodStack.is(ItemTags.create(Identifier.parse("minecraft:eggs"))) || foodStack.getItem() == Items.STICK){
            return 0.1f;
        }
        return 0.4f;
    }

    @Override
    public void setPos(double x, double y, double z) {
        this.setPosRaw(x, y, z);
        this.setHitboxScale(this.getHamsterScale());
    }

    private void setHitboxScale(float scale){
        double sMult = 0.45f;
        this.setBoundingBox(new AABB(this.getX()-scale*sMult*0.5f, this.getY(), this.getZ()-scale*sMult*0.5f, this.getX()+scale*sMult*0.5f, this.getY()+scale*sMult, this.getZ()+scale*sMult*0.5f));
    }


    public float getHamsterScale(){
        float hamsterScale = this.entityData.get(HAMSTER_SCALE_ACCESSOR);
        if (!this.level().isClientSide()){
            if (this.getPersistentData().getFloatOr("hamster_scale", DEFAULT_HAMSTER_SCALE) > hamsterScale){
                this.setSyncedHamsterScale(this.getPersistentData().getFloatOr("hamster_scale", DEFAULT_HAMSTER_SCALE));
            }
        }
        return hamsterScale;
    }

    public void setSyncedHamsterScale(float value){
        this.entityData.set(HAMSTER_SCALE_ACCESSOR, value);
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
