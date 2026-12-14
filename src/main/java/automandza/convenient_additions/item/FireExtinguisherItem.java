package automandza.convenient_additions.item;

//imports
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import automandza.convenient_additions.procedures.PutOutFiresProcedure;
import org.jspecify.annotations.NonNull;


public class FireExtinguisherItem extends Item {
	public FireExtinguisherItem(Item.Properties properties) {
		super(properties.durability(120).repairable(TagKey.create(Registries.ITEM, Identifier.parse("convenient_additions:fire_extinguisher_repair_items")))
				.attributes(ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 0.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
						.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build())
				.enchantable(23));
	}

	@Override
	public float getDestroySpeed(ItemStack itemstack, BlockState blockstate) {
		return 1;
	}

	@Override
	public boolean mineBlock(ItemStack itemstack, Level world, BlockState blockstate, BlockPos pos, LivingEntity entity) {
		return false;
	}

	// sets usable enchantments
	@Override
	public boolean supportsEnchantment(@NonNull ItemStack stack, Holder<Enchantment> enchantment) {
		String enchString = enchantment.toString().toLowerCase();
		return (enchString.contains("enchantment flame") || enchString.contains("soulbound") || enchString.contains("enchantment mending") || enchString.contains("enchantment unbreaking") || enchString.contains("soul bound"));
	}

	@Override
	public void hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
	}

	@Override
	public @NonNull InteractionResult use(@NonNull Level world, @NonNull Player entity, @NonNull InteractionHand hand) {
		InteractionResult ar = super.use(world, entity, hand);
		PutOutFiresProcedure.execute(world, entity.getX(), entity.getY(), entity.getZ(), entity, entity.getItemInHand(hand));
		return ar;
	}
}