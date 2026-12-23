package automandza.convenient_additions.procedures;

//imports
import automandza.convenient_additions.config.ConAddCommonConfig;
import automandza.convenient_additions.world.ConvAddPlayerSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import automandza.convenient_additions.init.ConvenientAdditionsModMenus;
import automandza.convenient_additions.init.ConvenientAdditionsModItems;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;

import java.util.Set;
import java.util.Iterator;
import net.minecraft.server.level.ServerPlayer;


public class EnchWMatsOpenTickProcedure {
	
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {

		if (entity == null){
			return;
		}
		/*
		BlockPos machinePos = BlockPos.containing(x, y, z);
		BlockEntity machineEntity = world.getBlockEntity(machinePos);
		String fullEnchantUnlocksStr = "hard luck";
		if (entity instanceof ServerPlayer svrPlr && world instanceof ServerLevel serverLevel) {
			fullEnchantUnlocksStr = ConvAddPlayerSavedData.getPlayerStringDataFromServer(serverLevel, svrPlr, "unlockedEnchantList");
		}
        String prevGUISlotState = "";
		if (machineEntity != null) {
			prevGUISlotState = machineEntity.getPersistentData().getStringOr("previousGUIState", "nuh uh");
		}

		// check that the player's unlocked enchantments are not empty
		if (fullEnchantUnlocksStr.equals("hard luck") || fullEnchantUnlocksStr.isEmpty()){
			return;
		}
		String[] enchantUnlocksArray = fullEnchantUnlocksStr.split(",");
		
		// get player menu
		if (entity instanceof Player plyr && plyr.containerMenu instanceof ConvenientAdditionsModMenus.MenuAccessor currUImenu) {
			ItemStack toolToEnch = currUImenu.getSlots().get(0).getItem();
			ItemStack enchMaterial = currUImenu.getSlots().get(2).getItem();
			Item fuelItem = currUImenu.getSlots().get(1).getItem().getItem();
			int fuelCount = currUImenu.getSlots().get(1).getItem().getCount();

			// check fuel slot has lapis or amethyst
			if (toolToEnch == ItemStack.EMPTY || (fuelItem != Items.LAPIS_LAZULI || fuelItem != Items.AMETHYST_SHARD)){
				// missing crucial stuff, should not happen normally
				currUImenu.getSlots().get(3).set(ItemStack.EMPTY);
				if (machineEntity != null) {
					prevGUISlotState = enchMaterial + "|" + toolToEnch.toString() + " " + toolToEnch.getTagEnchantments().toString() + "|" + currUImenu.getSlots().get(1).getItem();
					machineEntity.getPersistentData().putString("previousGUIState", prevGUISlotState);
				}
				plyr.containerMenu.broadcastChanges();
				return;
			}
			// If the block has not changed the important parts skips the rest of the function
			if (prevGUISlotState.equals(enchMaterial+"|"+toolToEnch.toString()+" "+toolToEnch.getTagEnchantments().toString()+"|"+currUImenu.getSlots().get(1).getItem())){
				return;
			}
			
			ResourceKey outputEnchantment; // yes this is the best way to do enchants
			if (enchMaterial == ItemStack.EMPTY){
				if (plyr.experienceLevel >= 5){
					outputEnchantment = Enchantments.MENDING;
				} else {
					outputEnchantment = null;
				}
			} else {
				outputEnchantment = getEnchantStringFromMat(enchMaterial);
			}

			boolean enchMatch = false;
			
			if (outputEnchantment != null){
				String outputEnchantmentStr = outputEnchantment.toString().substring(outputEnchantment.toString().indexOf("enchantment / "),outputEnchantment.toString().indexOf("]"));
				outputEnchantmentStr = outputEnchantmentStr.substring(outputEnchantmentStr.indexOf(":")+1);

				if (machineEntity == null){
					System.out.println("ERROR! machine entity not found at x="+x+"y="+y+"z="+z);
					return;
				}
			
				for (String currUnlockedEnchData : enchantUnlocksArray){
					// converting the data into a string of the enchantment name and int of the level
					String unlkdEnchName = currUnlockedEnchData.substring(0, currUnlockedEnchData.indexOf(":")).substring(12).replace(" ","_").toLowerCase();
					int unlkdEnchLvl = (int) Math.floor(Double.parseDouble(currUnlockedEnchData.substring(currUnlockedEnchData.indexOf(":")+1)));

					// check that the ench to use is in the unlocked player list and that there are enough materials to do the process
					if (unlkdEnchName.equals(outputEnchantmentStr) && unlkdEnchLvl > 0){
						// creates a new output item stack and converts the enchantment to apply into a Holder type
						ItemStack outputStack = toolToEnch.copy();
						Holder<Enchantment> outEnchHolder;
						try {
							outEnchHolder = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(outputEnchantment);
						} catch (Exception e){
							System.out.println("Provided enchantment was not found outEnchHolder="+world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(outputEnchantment));
							System.out.println("ERROR! Exception="+e);
							return;
						}
						
						// hehe
						String adarMind = outputStack.getDisplayName().getString().toLowerCase();
						adarMind = adarMind.replaceAll("'| ", "");

						String existingEnchString = outputStack.getTagEnchantments().toString();
						int existingEnchLvl = 0;
						if (existingEnchString.contains(outputEnchantmentStr)){
							String tempTestStr = currUnlockedEnchData.substring(0, currUnlockedEnchData.indexOf(":"));
							try {
								existingEnchLvl = Integer.parseInt(existingEnchString.substring(existingEnchString.indexOf(tempTestStr)+tempTestStr.length()+3, existingEnchString.indexOf(tempTestStr)+tempTestStr.length()+4));
							} catch (Exception e){
								System.out.println("ERROR! invalid Enchantment level int for string: "+existingEnchString.substring(existingEnchString.indexOf(tempTestStr)+tempTestStr.length()+3, existingEnchString.indexOf(tempTestStr)+tempTestStr.length()+4));
								return;
							}
						}

						// does tons of checks that the item can be enchanted and that it has compatability
						// or funnis
						if ( 
							(outputStack.getItem() == Items.PUFFERFISH && adarMind.equals("[adamsbrain]"))
							|| ((
									(outputStack.has(DataComponents.ENCHANTABLE) && !unlkdEnchName.equals("cappy"))
									|| outputStack.getItem() == Items.ELYTRA
								) && (
									   (outputStack.getTagEnchantments().isEmpty() && outputStack.supportsEnchantment(outEnchHolder))
									|| (enchCompatibleFromSet(outputStack.getTagEnchantments().keySet(), outEnchHolder) && new ItemStack(outputStack.getItem()).supportsEnchantment(outEnchHolder))
									|| outputStack.getTagEnchantments().toString().contains(outputEnchantmentStr)
								) && (
									!(unlkdEnchLvl > 1 && unlkdEnchName.equals("cappy") && enchMaterial.getItem() == Items.NETHER_STAR)
								)
							) ){
							// after that debarkle
							// determines the output enchantment level
							int outputEnchLvl = 1;
							if (enchMaterial != ItemStack.EMPTY){
								outputEnchLvl = (int) Math.min(unlkdEnchLvl, Math.min(existingEnchLvl+enchMaterial.getCount(), existingEnchLvl+fuelCount));
							}

							// actually does the thing and outputs it
							outputStack.enchant(outEnchHolder, outputEnchLvl);
							currUImenu.getSlots().get(3).set(outputStack);

							// sends data to block and confirms it worked
							machineEntity.getPersistentData().putInt("enchCost", outputEnchLvl);
							enchMatch = true;
						}
					}
				}
			} else {
				System.out.println("Warning! invalid enchantment material: "+enchMaterial);
			}

			// no match found so output nothing
			if (!enchMatch){
				currUImenu.getSlots().get(3).set(ItemStack.EMPTY);
			}

			// Update contents check so full function doesn't run if unnecessary
			if (machineEntity != null) {
				prevGUISlotState = enchMaterial + "|" + toolToEnch.toString() + " " + toolToEnch.getTagEnchantments().toString() + "|" + currUImenu.getSlots().get(1).getItem();
				machineEntity.getPersistentData().putString("previousGUIState", prevGUISlotState);
			}
			
			plyr.containerMenu.broadcastChanges();

		}
		*/
	}


	public static void modifyButtonPressed(LevelAccessor levelAcc, Player plyr, BlockEntity machineEntity){
		assert plyr != null;

		if (plyr instanceof ServerPlayer svrPlayer && levelAcc instanceof ServerLevel svrLevel && plyr.containerMenu instanceof ConvenientAdditionsModMenus.MenuAccessor menuAcc){
			String fullEnchantUnlocksStr = ConvAddPlayerSavedData.getPlayerStringDataFromServer(svrLevel, svrPlayer, "unlockedEnchantList");
			// check that the player's unlocked enchantments are not empty
			if (fullEnchantUnlocksStr.equals("hard luck") || fullEnchantUnlocksStr.isEmpty()){
				return;
			}

			// vars
			String[] enchantUnlocksArray = fullEnchantUnlocksStr.split(",");
			ItemStack toolToEnch = menuAcc.getSlots().get(0).getItem();
			ItemStack enchMaterial = menuAcc.getSlots().get(2).getItem();
			Item fuelItem = menuAcc.getSlots().get(1).getItem().getItem();
			int fuelCount = menuAcc.getSlots().get(1).getItem().getCount();


			// check fuel slot has lapis or amethyst
			if (toolToEnch == ItemStack.EMPTY || !(fuelItem == Items.LAPIS_LAZULI || fuelItem == Items.AMETHYST_SHARD)){
				//System.out.println("toolToEnch="+toolToEnch+", fuelItem="+fuelItem); // testing
				plyr.containerMenu.broadcastChanges();
				return;
			}


			ResourceKey outputEnchantment; // yes this is the best way to do enchants
			if (enchMaterial == ItemStack.EMPTY){
				if (plyr.experienceLevel >= 5){
					outputEnchantment = Enchantments.MENDING;
				} else {
					outputEnchantment = null;
				}
			} else {
				// svrPlayer.sendSystemMessage(Component.literal("item name="+enchMaterial.getItem().toString())); // testing
				outputEnchantment = getEnchantStringFromMat(enchMaterial);
			}

			if (outputEnchantment != null){
				String outputEnchantmentStr = outputEnchantment.toString().substring(outputEnchantment.toString().indexOf("enchantment / "),outputEnchantment.toString().indexOf("]"));
				outputEnchantmentStr = outputEnchantmentStr.substring(outputEnchantmentStr.indexOf(":")+1);

				for (String currUnlockedEnchData : enchantUnlocksArray){
					// converting the data into a string of the enchantment name and int of the level
					String unlkdEnchName = currUnlockedEnchData.substring(0, currUnlockedEnchData.indexOf(":")).substring(12).replace(" ","_").toLowerCase();
					int unlkdEnchLvl = (int) Math.floor(Double.parseDouble(currUnlockedEnchData.substring(currUnlockedEnchData.indexOf(":")+1)));

					// check that the ench to use is in the unlocked player list and that there are enough materials to do the process
					if (unlkdEnchName.equals(outputEnchantmentStr) && unlkdEnchLvl > 0){
						// creates a new output item stack and converts the enchantment to apply into a Holder type
						ItemStack outputStack = toolToEnch.copy();
						Holder<Enchantment> outEnchHolder;
						try {
							// works the majority of the time
							// converts the enchantment into one that can actually be applied because they are different because thank you mojang
							outEnchHolder = levelAcc.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(outputEnchantment);
						} catch (Exception e){
							System.out.println("Provided enchantment was not found outEnchHolder="+levelAcc.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(outputEnchantment));
							System.out.println("ERROR! Exception="+e);
							return;
						}

						// hehe
						String adarMind = outputStack.getDisplayName().getString().toLowerCase();
						adarMind = adarMind.replaceAll("'| ", "");

						String existingEnchString = outputStack.getTagEnchantments().toString();
						int existingEnchLvl = 0;
						if (existingEnchString.contains(outputEnchantmentStr)){
							String tempTestStr = currUnlockedEnchData.substring(0, currUnlockedEnchData.indexOf(":"));
							int enchLevelIndexTemp = existingEnchString.indexOf(tempTestStr)+tempTestStr.length()+3; // very specific value
							try {
								existingEnchLvl = Integer.parseInt(existingEnchString.substring(enchLevelIndexTemp, enchLevelIndexTemp+1));
							} catch (Exception e){
								System.out.println("ERROR! invalid Enchantment level int for string: "+existingEnchString.substring(enchLevelIndexTemp, enchLevelIndexTemp+1));
								return;
							}
						}

						// does tons of checks that the item can be enchanted and that it has compatability
						// or funnis
						if (
								outputStack.getItem() == Items.PUFFERFISH && adarMind.equals("[adamsbrain]")
								|| (	(
											(outputStack.has(DataComponents.ENCHANTABLE) && !unlkdEnchName.equals("cappy")) // an Item that can be enchanted and the enchantment to apply is not cappy
											|| outputStack.getItem() == Items.ELYTRA										// or is an elytra
										) && (
											(outputStack.getTagEnchantments().isEmpty() && outputStack.supportsEnchantment(outEnchHolder))
											|| (enchCompatibleFromSet(outputStack.getTagEnchantments().keySet(), outEnchHolder) && new ItemStack(outputStack.getItem()).supportsEnchantment(outEnchHolder))
											|| outputStack.getTagEnchantments().toString().contains(outputEnchantmentStr)
										) && (
											!(unlkdEnchLvl > 1 && unlkdEnchName.equals("cappy") && enchMaterial.getItem() == Items.NETHER_STAR)
										)
								) ){
							// after that debarkle
							// determines the output enchantment level
							int outputEnchLvl = 1;
							if (enchMaterial != ItemStack.EMPTY){
								outputEnchLvl = (int) Math.min(unlkdEnchLvl, Math.min(existingEnchLvl+enchMaterial.getCount(), existingEnchLvl+fuelCount));
							}

							// actually does the thing and outputs it
							toolToEnch.enchant(outEnchHolder, outputEnchLvl);
							menuAcc.getSlots().get(1).remove(outputEnchLvl);
							menuAcc.getSlots().get(2).remove(outputEnchLvl);

							// sends data to block and confirms it worked
							if (outputEnchantment == Enchantments.MENDING) {
								plyr.giveExperienceLevels(-5);
							}
							//machineEntity.getPersistentData().putInt("enchCost", outputEnchLvl);
						}
					}
				}
			} else {
				System.out.println("Warning! invalid enchantment material: "+enchMaterial);
			}

			plyr.containerMenu.broadcastChanges();
		}
	}



	// runs the compatible check built-in function on each enchantment in a set
	public static boolean enchCompatibleFromSet(Set<Holder<Enchantment>> enchantmentSet, Holder<Enchantment> currEnch){
		Iterator<Holder<Enchantment>> existingItemEnchsIterator = enchantmentSet.iterator();

		while (existingItemEnchsIterator.hasNext()) {
			if (!Enchantment.areCompatible(currEnch, existingItemEnchsIterator.next())){
				return false;
			}
		}

		return true;
	}




	// SPOILERS
	public static ResourceKey getEnchantStringFromMat(ItemStack currMaterial){
		Item matItem = currMaterial.getItem();

		// config replacement or new enhancements :o
		if (!(ConAddCommonConfig.CUSTOM_ENHANCE_ENCH_LIST.getRaw().isEmpty() || ConAddCommonConfig.CUSTOM_ENHANCE_ENCH_LIST.getRaw().isBlank())) {
			String[] fullConfiguredList = ConAddCommonConfig.CUSTOM_ENHANCE_ENCH_LIST.getRaw().split("\\|");
			for (String configuredListStr : fullConfiguredList) {
				String[] subConfList = configuredListStr.split(",");
				String configEnchName = subConfList[0].replaceAll("\s*", "").toLowerCase();
				String configIngredientItem = subConfList[1].replaceAll("\s*", "").toLowerCase();

				if (matItem.toString().equals(configIngredientItem)) {
					try {
						return ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse(configEnchName));
					} catch (Exception e) {
						System.out.println("ERROR! Could not convert string to enchantment, exception=" + e);
						System.out.println("configuredListStr=" + configuredListStr);
						System.out.println("configIngredientItem=" + configIngredientItem);
						return null;
					}
				}
			}
		}

		// defaults
		if (matItem == Items.BLAZE_POWDER){
			return Enchantments.FIRE_ASPECT;
		}
		if (matItem == Items.FEATHER){
			return Enchantments.FEATHER_FALLING;
		}
		if (matItem == Items.CACTUS){
			return Enchantments.THORNS;
		}
		if (matItem == Items.PRISMARINE_CRYSTALS){
			return Enchantments.AQUA_AFFINITY;
		}
		if (matItem == Items.DIORITE){
			return Enchantments.BANE_OF_ARTHROPODS;
		}
		if (matItem == Items.COBBLESTONE){
			return Enchantments.BREACH;
		}
		if (matItem == Items.OBSIDIAN){
			return Enchantments.UNBREAKING;
		}
		if (Items.WOOL.asList().contains(matItem)){
			return Enchantments.BLAST_PROTECTION;
		}
		if (Items.LIGHTNING_ROD.asList().contains(matItem)){
			return Enchantments.CHANNELING;
		}
		if (matItem == Items.PRISMARINE_SHARD){
			return Enchantments.DEPTH_STRIDER;
		}
		if (matItem == Items.FLINT_AND_STEEL){
			return Enchantments.FLAME;
		}
		if (matItem == Items.PUFFERFISH){
			return Enchantments.IMPALING;
		}
		if (matItem == Items.GHAST_TEAR){
			return Enchantments.INFINITY;
		}
		if (matItem == Items.PISTON){
			return Enchantments.KNOCKBACK;
		}
		if (matItem == Items.LODESTONE){
			return Enchantments.LUCK_OF_THE_SEA;
		}
		if (matItem == Items.ROTTEN_FLESH){
			return Enchantments.LURE;
		}
		if (matItem == Items.STRING){
			return Enchantments.MULTISHOT;
		}
		if (matItem == Items.BAMBOO){
			return Enchantments.PIERCING;
		}
		if (matItem == Items.SHIELD){
			return Enchantments.PROJECTILE_PROTECTION;
		}
		if (matItem == Items.SLIME_BALL){
			return Enchantments.PUNCH;
		}
		if (matItem == Items.REPEATER){
			return Enchantments.QUICK_CHARGE;
		}
		if (matItem == Items.BUCKET){
			return Enchantments.RESPIRATION;
		}
		if (matItem == Items.HONEY_BLOCK){
			return Enchantments.SILK_TOUCH;
		}
		if (matItem == Items.COD_BUCKET || matItem == Items.SALMON_BUCKET){
			return Enchantments.SMITE;
		}
		if (matItem == Items.PACKED_ICE){
			return Enchantments.SOUL_SPEED;
		}
		if (matItem == Items.PHANTOM_MEMBRANE){
			return Enchantments.SWEEPING_EDGE;
		}
		if (matItem == Items.LEATHER_LEGGINGS){
			return Enchantments.SWIFT_SNEAK;
		}
		if (matItem == Items.DIAMOND_BLOCK){
			return Enchantments.FORTUNE;
		}
		if (matItem == Items.FISHING_ROD){
			return Enchantments.LOYALTY;
		}
		if (matItem == Items.WIND_CHARGE){
			return Enchantments.WIND_BURST;
		}
		if (matItem == Items.TNT){
			return Enchantments.LOOTING;
		}
		if (matItem == Items.IRON_BLOCK){
			return Enchantments.SHARPNESS;
		}
		if (matItem == Items.NETHERITE_SCRAP){
			return Enchantments.PROTECTION;
		}
		if (matItem == Items.REDSTONE_BLOCK){
			return Enchantments.EFFICIENCY;
		}
		if (matItem == Items.IRON_SWORD){
			return Enchantments.POWER;
		}
		if (matItem.toString().equals("convenient_extras:hydropi_ingot")){
			return Enchantments.RIPTIDE;
		}
		if (matItem.toString().equals("convenient_extras:fridge")){
			return Enchantments.FROST_WALKER;
		}
		if (matItem.toString().equals("convenient_extras:tungsten_ingot")){
			return Enchantments.DENSITY;
		}
		if (matItem == ConvenientAdditionsModItems.FIRE_EXTINGUISHER.asItem()){
			return Enchantments.FIRE_PROTECTION;
		}
		if (matItem == Items.COAL){
			return ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse("convenient_additions:dwarvern_instincts"));
		}
		if (matItem == ConvenientAdditionsModItems.LEGO_GUY.asItem()){
			return ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse("convenient_additions:infusion"));
		}
		if (matItem == Items.NETHER_STAR || matItem.toString().equals("convenient_extras:flame_core")){
			return ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse("convenient_additions:cappy"));
		}
		
		return null;
	}
}