package automandza.convenient_additions.procedures;

//imports
import automandza.convenient_additions.world.ConvAddPlayerSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;

import automandza.convenient_additions.init.ConvenientAdditionsModItems;





public class TombstoneRightClickProcedure {

	public static void execute(Entity entity) {
		if (entity == null) {
			return;
		}
		if (entity instanceof LivingEntity livinEnt){
			if (livinEnt.getMainHandItem().getItem() == ConvenientAdditionsModItems.REGULAR_PEARL.asItem() || livinEnt.getOffhandItem().getItem() == ConvenientAdditionsModItems.REGULAR_PEARL.asItem()){
				try {
					if (entity instanceof Player player && !player.level().isClientSide() && player.level() instanceof ServerLevel svrLevel) {
						player.sendSystemMessage(Component.literal("§7In loving memory of ..."));
						player.sendSystemMessage(Component.literal("§7A merchant who sought many beautiful pearls."));
						player.sendSystemMessage(Component.literal("§7He had found one pearl of great price, went and sold all that he had, and bought it."));
						player.sendSystemMessage(Component.empty());
						player.sendSystemMessage(Component.literal(player.getName().toString().replaceFirst("literal\\{", "<").replace("}", ">")+" have I read that from somewhere?"));
						ConvAddPlayerSavedData.setPlayerDataOnWorldFile(svrLevel, player, "poison_immune", "yes");
					}
				} catch (Exception e){
					System.out.println("ERROR! "+e);
				}
			}
		}
		
	}
	
}