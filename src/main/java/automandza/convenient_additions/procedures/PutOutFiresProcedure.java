package automandza.convenient_additions.procedures;

//imports
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;

import java.util.Comparator;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;





public class PutOutFiresProcedure {
	private static final int fireExtinguishArea = 3;
	
	public static void execute(LevelAccessor world, double x, double y, double z, Player plr, ItemStack itemstack) {
		if (plr == null){
			return;
		}

		if (world instanceof ServerLevel _level){
			boolean isFlamethrower = itemstack.getTagEnchantments().toString().contains("Enchantment Flame");

			// spawn particles
			BlockPos closeParticlePos = getBlockPosFromEntDir(plr, 1);
			BlockPos medParticlePos = getBlockPosFromEntDir(plr, 4);

			SimpleParticleType extinguisherParticle = ParticleTypes.CLOUD;
			if (isFlamethrower){
				extinguisherParticle = ParticleTypes.FLAME;
			}
			_level.sendParticles(extinguisherParticle, closeParticlePos.getX(), closeParticlePos.getY(), closeParticlePos.getZ(), 2, 0.2, 0, 0.2, -0.2);
			_level.sendParticles(extinguisherParticle, medParticlePos.getX(), medParticlePos.getY(), medParticlePos.getZ(), (int) (Math.round(Math.random()*3)+1), 1, 0.4, 1, -0.4);


			// put out mobs
			if (!isFlamethrower) {
				extinguishEntityInAreaWithClass(world, Entity.class, x, y, z, 7, plr);
			}

			// remove fire blocks
			BlockPos extinguishCenterPos = getBlockPosFromEntDir(plr, 5);
			for (int _ix = -fireExtinguishArea; _ix < fireExtinguishArea; _ix++){
				for (int _iy = -fireExtinguishArea; _iy < fireExtinguishArea; _iy++){
					for (int _iz = -fireExtinguishArea; _iz < fireExtinguishArea; _iz++){
						BlockPos blkPsi = new BlockPos(extinguishCenterPos.getX()+_ix, extinguishCenterPos.getY()+_iy, extinguishCenterPos.getZ()+_iz);
						if (isFlamethrower){
							if (world.getBlockState(blkPsi).getBlock() == Blocks.AIR){
								world.setBlock(blkPsi, Blocks.FIRE.defaultBlockState(), 3);
							}
						} else {
							if (world.getBlockState(blkPsi).getBlock() == Blocks.FIRE) {
								world.setBlock(blkPsi, Blocks.AIR.defaultBlockState(), 3);
							}
						}
					}
				}
			}

			if (!(plr instanceof Player plyr && plyr.isCreative())){
				itemstack.hurtAndBreak(1, _level, null, _ -> {});
			}
		}
	}



	public static void extinguishEntityInAreaWithClass(LevelAccessor world, Class<? extends Entity> clazz, double x, double y, double z, double range, Player player) {
		for (Entity currEnt : world.getEntitiesOfClass(clazz, AABB.ofSize(new Vec3(x, y, z), range, range, range))){
			currEnt.clearFire();
			if (currEnt instanceof Blaze && world instanceof ServerLevel svrLevel){
				currEnt.hurtServer(svrLevel, player.createDamageSource(), 1);
			}
		}
	}
	

	public static BlockPos getBlockPosFromEntDir(Entity entity, int scalerMult){
		ClipContext clpContxt = new ClipContext(
			entity.getEyePosition(1f),
			entity.getEyePosition(1f).add(entity.getViewVector(1f).scale(scalerMult)),
			ClipContext.Block.COLLIDER,
			ClipContext.Fluid.NONE,
			entity
		);
		return entity.level().clip(clpContxt).getBlockPos();
	}
}