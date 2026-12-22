package automandza.convenient_additions.procedures;

//imports
import automandza.convenient_additions.config.ConAddCommonConfig;
import automandza.convenient_additions.world.ConvAddPlayerSavedData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;

import automandza.convenient_additions.init.ConvenientAdditionsModMenus;
import automandza.convenient_additions.init.ConvenientAdditionsModGameRules;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Objects;

import net.minecraft.server.level.ServerLevel;


public class EnchResearchTickProcedure{

	// Required for xp cost number display in the GUI when inserting an item
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		BlockPos resTablePos = BlockPos.containing(x, y, z);
		BlockEntity resTableEntity = world.getBlockEntity(resTablePos);
		BlockState resTableState = world.getBlockState(resTablePos);
		int expCostOutput = 0;
		
		// Checks that the block entity for the table is not null and a player is opening the menu and then gets the menu
		if (entity instanceof Player plyr && plyr.containerMenu instanceof ConvenientAdditionsModMenus.MenuAccessor menu0 && initTestBool(world, entity, resTableEntity)){
			ServerLevel svrLevel = (ServerLevel) world;
			// Gets the unlocked enchantment string list from the player
			String fullUnlockedEnchStr = ConvAddPlayerSavedData.getPlayerStringDataFromServer(svrLevel, plyr, "unlockedEnchantList");
			// Gets the itemStack from the only item slot
			ItemStack inputIStack = menu0.getSlots().get(0).getItem();
			
			if (inputIStack != ItemStack.EMPTY){
				String fullComponentString = ""+inputIStack.getComponents();
				
				if (fullComponentString.contains("minecraft:enchantment /")) {
					// Converts the full component string of the item into just the enchantment section
					String tempCompString = fullComponentString.substring(fullComponentString.indexOf("minecraft:enchantment /"));
					String enchantsString = tempCompString.substring(24,tempCompString.indexOf("}}"));

					try {
						expCostOutput = getXpCostFromEnch(world, enchantsString, fullUnlockedEnchStr);
					} catch (Exception e){
						plyr.sendSystemMessage(Component.literal("Oi! Stop trying to break the game! >:("));
						menu0.getSlots().get(0).set(ItemStack.EMPTY);
						return;
					}
				}
				
			}
            assert resTableEntity != null;
            resTableEntity.getPersistentData().putDouble("xpCost", expCostOutput);
			
			// Send updates to player and block
			plyr.containerMenu.broadcastChanges();
            Level level = (Level) world;
            level.sendBlockUpdated(resTablePos, resTableState, resTableState, 3); // no idea what i=3 means
        }
	}

	public static void pressTestButton(LevelAccessor world, double x, double y, double z, Entity entity){
		BlockPos resTablePos = BlockPos.containing(x, y, z);
		BlockEntity resTableEntity = world.getBlockEntity(resTablePos);
		BlockState resTableState = world.getBlockState(resTablePos);
		
		if (entity instanceof Player plyr && plyr.containerMenu instanceof ConvenientAdditionsModMenus.MenuAccessor menu1 && initTestBool(world, entity, resTableEntity)){
			ServerLevel svrLevel = (ServerLevel) world;
			// Get existing ench list from player and item input (apparently several times)
			String[] foundUnlockedEnchList = ConvAddPlayerSavedData.getPlayerStringDataFromServer(svrLevel, plyr, "unlockedEnchantList").split(",");
			String enchUnlocksOutputStr;
			StringBuilder enchUnlocksOutputStrBuilder = new StringBuilder(ConvAddPlayerSavedData.getPlayerStringDataFromServer(svrLevel, plyr, "unlockedEnchantList"));
			ArrayList<String> unlocksOutputList = new ArrayList<>(Arrays.asList(foundUnlockedEnchList));
			ItemStack inputIStack = menu1.getSlots().get(0).getItem();


			// check item stack is valid and player has enough xp or creative mode
			if (inputIStack != ItemStack.EMPTY && (plyr.experienceLevel >= getExpCost(world, resTablePos) || plyr.isCreative())){
				String fullComponentString = ""+inputIStack.getComponents();
				if (fullComponentString.contains("minecraft:enchantment /")) {
					// Check for cheaters
					if (inputIStack.getCustomName() != null) {
						if (inputIStack.getCustomName().toString().contains("minecraft:enchantment /")) {
							plyr.sendSystemMessage(Component.literal("You filthy rotten cheater! No cheating in free stuff!"));
							return;
						}
					}

					// Extract enchantment details from component string on item
					String tempCompString = fullComponentString.substring(fullComponentString.indexOf("minecraft:enchantment /"));
					String enchantsString = tempCompString.substring(24,tempCompString.indexOf("}}"));
					String[] itemEnchList = enchantsString.split(",");

					// for each enchantment on inserted item
                    for (String currItemEnchFull : itemEnchList){
						// get ench name
						String foundEnchName = currItemEnchFull.substring(currItemEnchFull.indexOf("Enchantment "), currItemEnchFull.length()-4);
						// get ench lvl
						int foundEnchLvl = Integer.parseInt(currItemEnchFull.substring(currItemEnchFull.length()-1));

						// checks if player has unlocks
						if (!foundUnlockedEnchList[0].equals("hard luck")){
							boolean currEnchUnlocked = false;
							int i = 0;
							for (String currUlkdEnch : foundUnlockedEnchList){
								String foundUnlkdEnName = currUlkdEnch.substring(0, currUlkdEnch.indexOf(":"));
								double foundUnlkdEnVal = Double.parseDouble(currUlkdEnch.substring(currUlkdEnch.indexOf(":")+1));

								if (foundEnchName.equals("Enchantment Cappy")){
									// ignore
									currEnchUnlocked = true;
								} else if (foundEnchName.equals(foundUnlkdEnName)){
									// upgrade player unlocked enchantment
									// each entry structure/format - <name>:<level>,
									unlocksOutputList.set(i, foundUnlkdEnName+":"+Math.min(getUnlockedValueOfEnchLvl(world, foundUnlkdEnVal, foundEnchLvl), convertEnchantmentStrToMaxLvl(foundUnlkdEnName)));
									currEnchUnlocked = true;
								}

								i++;
							}
							if (!currEnchUnlocked){
								// player unlocked list doesn't have current enchantment
								unlocksOutputList.add(foundEnchName+":"+getUnlockedValueOfEnchLvl(world, 0d, foundEnchLvl));
							}
						} else {
							// player unlocked list is empty
							// skip lists and go straight for the end string
							if (enchUnlocksOutputStrBuilder.toString().equals("hard luck")){
								// end string is empty
								enchUnlocksOutputStrBuilder = new StringBuilder("Enchantment Cappy:1," + foundEnchName + ":" + getUnlockedValueOfEnchLvl(world, 0d, foundEnchLvl));
							} else {
								// end string is not empty
								enchUnlocksOutputStrBuilder.append(",").append(foundEnchName).append(":").append(getUnlockedValueOfEnchLvl(world, 0d, foundEnchLvl));
								enchUnlocksOutputStrBuilder.append(",Enchantment Cappy:1");
							}
						}
					}
				}
			}
			enchUnlocksOutputStr = enchUnlocksOutputStrBuilder.toString();


			if (!foundUnlockedEnchList[0].equals("hard luck")) {
				enchUnlocksOutputStr = convertArrayListToStringWithCommas(unlocksOutputList);
			}


			// output string not empty
			if (!enchUnlocksOutputStr.equals("hard luck")){
				// saves enhancement list
				ConvAddPlayerSavedData.setPlayerDataOnWorldFile(svrLevel, plyr, "unlockedEnchantList", enchUnlocksOutputStr);

				// removes item and experience
				if ((int) getExpCost(world, resTablePos) > -1 && plyr.experienceLevel >= getExpCost(world, resTablePos)) {
					plyr.giveExperienceLevels((int) -getExpCost(world, resTablePos));
					menu1.getSlots().get(0).set(ItemStack.EMPTY);
				}
			} else {
				System.out.println("AH HA! There is no such thing as 'Enchantments'!");
			}

			// Send updates to player and block
			plyr.containerMenu.broadcastChanges();
            Level level = (Level) world;
			level.sendBlockUpdated(resTablePos, resTableState, resTableState, 3);
        }
	}



	public static void pressViewUnlocksButton(LevelAccessor lvlAcc, double x, double y, double z, Entity entity){
		//region Stardust Advancement Check
		if (lvlAcc instanceof ServerLevel svrLvl && entity instanceof ServerPlayer svrPlayer){
			String[] foundUnlockedEnchArrList = ConvAddPlayerSavedData.getPlayerStringDataFromServer(svrLvl, svrPlayer, "unlockedEnchantList").split(",");
			ArrayList<String> updateUnlockedLList = new ArrayList<>(Arrays.asList(foundUnlockedEnchArrList));

			if (!foundUnlockedEnchArrList[0].equals("hard luck")) {
				int j = 0;
				ArrayList<Integer> idToRemove = new ArrayList<>();
				boolean origCappyFound = false;
				for (String currUnlockedEnchData : updateUnlockedLList) {
					String currUnlockedEnchName = currUnlockedEnchData.substring(0, currUnlockedEnchData.indexOf(":"));

					if (currUnlockedEnchName.equals("Enchantment Cappy")) {
						// upgrade cappy enchantment
						// each entry structure - "Enchantment <name>:<level>,"
						if (origCappyFound) {
							idToRemove.add(j);
						} else {
							origCappyFound = true;
						}
					}

					j++;
				}

				if (!idToRemove.isEmpty()) {
					int l = 0;
					for (int k : idToRemove) {
						k -= l;
						updateUnlockedLList.remove(k);
						l++;
					}
					String unlkSendToServer = convertArrayListToStringWithCommas(updateUnlockedLList);
					ConvAddPlayerSavedData.setPlayerDataOnWorldFile(svrLvl, svrPlayer, "unlockedEnchantList", unlkSendToServer);

					foundUnlockedEnchArrList = ConvAddPlayerSavedData.getPlayerStringDataFromServer(svrLvl, svrPlayer, "unlockedEnchantList").split(",");
					updateUnlockedLList = new ArrayList<>(Arrays.asList(foundUnlockedEnchArrList));
				}
			}

			MinecraftServer mcServer = svrLvl.getServer();
			if ( !(updateUnlockedLList.contains("Enchantment Cappy:2")) &&
					(AdvancementChecker.playerHasAdvancementFromMCServer(svrPlayer, mcServer,"convenient_extras:embers/stardust")
					|| AdvancementChecker.playerHasAdvancementFromMCServer(svrPlayer, mcServer,"convenient_extras:stardust"))) {
				if (updateUnlockedLList.get(0).equals("hard luck")) {
					// somehow I guess it is a possibility
					ConvAddPlayerSavedData.setPlayerDataOnWorldFile(svrLvl, svrPlayer, "unlockedEnchantList", "Enchantment Cappy:2");
				} else {
					int i = 0;
					boolean cappyFound = false;
					for (String currUnlockedEnchData : updateUnlockedLList) {
						String currUnlockedEnchName = currUnlockedEnchData.substring(0, currUnlockedEnchData.indexOf(":"));

						if (currUnlockedEnchName.equals("Enchantment Cappy")) {
							// upgrade cappy enchantment
							// each entry structure - "Enchantment <name>:<level>,"
							if (!cappyFound){
								updateUnlockedLList.set(i, "Enchantment Cappy:2");
								cappyFound = true;
							}
						}

						i++;
					}
					if (cappyFound){
						String unlkSendToServer = convertArrayListToStringWithCommas(updateUnlockedLList);
						ConvAddPlayerSavedData.setPlayerDataOnWorldFile(svrLvl, svrPlayer, "unlockedEnchantList", unlkSendToServer);
					}
				}
			}
		}
		//endregion
	}


	public static String convertArrayListToStringWithCommas(ArrayList<String> arrList) {
		// Converts ArrayList to string
		StringBuilder str = new StringBuilder();
		// Traversing the unlocked output ArrayList
		for (String eachstring : arrList) {
			// Each element in ArrayList is appended
			// followed by comma
			str.append(eachstring).append(",");
		}
		// StringBuilder buffer to String conversion
		String commaSeparatedList = str.toString();
		// Condition check to remove the last comma
		if (!commaSeparatedList.isEmpty()) {
			return commaSeparatedList.substring(0, commaSeparatedList.length() - 1);
		}

		return "hard luck";
	}



	// takes both full item enchantments and unlocked enchantments lists as strings
	// returns the XP amount required to unlock
	public static int getXpCostFromEnch(LevelAccessor world, String currEnchStr, String plrUnlockedList){
		String[] itemJumbledList = currEnchStr.split(",");
		String[] unlockedEnchList = plrUnlockedList.split(",");
		int outputExpVal = 0;
		double expMult = 2d;

		if (world instanceof ServerLevel srvLvl){
			expMult = srvLvl.getGameRules().get(ConvenientAdditionsModGameRules.ENCHANTING_SCIENCE_RESEARCH_DIFFICULTY);
		}
		
		for (String itemJumbledData : itemJumbledList){
			// for item input
			String itemEnchantName = itemJumbledData.substring(itemJumbledData.indexOf("Enchantment "), itemJumbledData.length()-4); 	// get name
			int itemEnchantLvl = Integer.parseInt(itemJumbledData.substring(itemJumbledData.length()-1));						// get level

			if (plrUnlockedList.equals("hard luck")){
				// unlocked is empty
				if (getUnlockedValueOfEnchLvl(world, 0d, itemEnchantLvl) > 1){
					outputExpVal += (int) Math.ceil(getUnlockedValueOfEnchLvl(world, 0d, itemEnchantLvl)*expMult);			// increase xp cost
				}
			} else {
				// unlocked not empty
				boolean itemEnchIsUnlocked = false;
				boolean hasEnchsToUnlock = false;
				for (String unlockedEnchData : unlockedEnchList){
					// for unlocked enhancements
					String unlkdEnchName = unlockedEnchData.substring(0, unlockedEnchData.indexOf(":"));								// get unlocked name
					double unlkdEnchVal = Double.parseDouble(unlockedEnchData.substring(unlockedEnchData.indexOf(":")+1));	// get unlocked research value

					if (unlkdEnchName.equals(itemEnchantName)){
						// discount XP cost if already at maximum level or disallow
						if (convertEnchantmentStrToMaxLvl(unlkdEnchName) <= unlkdEnchVal){
							outputExpVal--;
						} else if (getUnlockedValueOfEnchLvl(world, unlkdEnchVal, itemEnchantLvl) > 1){
							outputExpVal += (int) Math.ceil((getUnlockedValueOfEnchLvl(world, unlkdEnchVal, itemEnchantLvl)-unlkdEnchVal)*expMult);
							hasEnchsToUnlock = true;
						}
						itemEnchIsUnlocked = true;
					}
				}
				if (!itemEnchIsUnlocked && getUnlockedValueOfEnchLvl(world, 0d, itemEnchantLvl) > 1){
					outputExpVal += (int) Math.ceil(getUnlockedValueOfEnchLvl(world, 0d, itemEnchantLvl)*expMult);
				}
				if (hasEnchsToUnlock && outputExpVal < 0){
					outputExpVal = 0;
				}
			}
		}

		return outputExpVal;
	}


	// for converting the level stated on an enchantment to its research value
	public static double getUnlockedValueOfEnchLvl(LevelAccessor world, double existingVal, int enchLvlInt){
        double costMult = 2d;

		if (world instanceof ServerLevel srvLvl){
			costMult = srvLvl.getGameRules().get(ConvenientAdditionsModGameRules.ENCHANTING_SCIENCE_RESEARCH_DIFFICULTY);
		}
		
		if (existingVal == 0d){
			if (enchLvlInt <= costMult){
				return (double) enchLvlInt /costMult;
			}
			if (enchLvlInt <= costMult+(costMult*2d)){
				return 1+(((double) enchLvlInt -costMult)/(costMult*2d));
			}
			return 2;
		}

		double goldenRatioBankBill = (double) enchLvlInt /(Math.ceil(existingVal)*costMult);
		
		if (existingVal + goldenRatioBankBill > Math.floor(existingVal) + 1d){
			// Works out remaining value of inputted enchantment level ... IDK tbh
			double remainingLvlVal = (goldenRatioBankBill-(1-(existingVal - Math.floor(existingVal))))*((Math.floor(existingVal)+1d)*costMult);
			double ratio = remainingLvlVal/((Math.floor(existingVal)+2d)*costMult);
			double L = Math.floor(existingVal) + 1d;
			// true ending
			return L+ratio;
		}

		if (existingVal + goldenRatioBankBill >= Math.floor(existingVal) + 0.998d){
			return Math.floor(existingVal) + 1d;
		}
		
		return existingVal + goldenRatioBankBill;
	}


	// returns the max level of the enchantment string input
	public static int convertEnchantmentStrToMaxLvl(String inputEnchant){
		if(inputEnchant.contains(" ")){
			inputEnchant = inputEnchant.replace(" ","_").replaceFirst(".*:","").replace("Enchantment_","").toLowerCase();
		}

		// config replacement or new enhancements :o
		if (!ConAddCommonConfig.CUSTOM_ENHANCE_ENCH_LIST.getRaw().isEmpty()){
			String[] fullConfiguredList = ConAddCommonConfig.CUSTOM_ENHANCE_ENCH_LIST.getRaw().split("\\|");

			for (String configuredListStr : fullConfiguredList){
				String[] subConfList = configuredListStr.split(",");
				String configEnchName = subConfList[0].replaceAll("\s*", "").toLowerCase();
				int configEnchMaxLvl;
				try {
					configEnchMaxLvl = Integer.parseInt(subConfList[3].replaceAll("\s*", ""));
					if (inputEnchant.equals(configEnchName.replaceFirst(".+:", ""))){
						return configEnchMaxLvl;
					}
				} catch (Exception e){
					System.out.println("ERROR! found config max level or name was invalid, exception="+e);
					System.out.println("configuredListStr="+configuredListStr);
				}
			}
		}

        return switch (inputEnchant) {
            case "aqua_affinity", "channeling", "flame", "infinity", "mending", "multishot", "silk_touch" -> 1;
            case "fire_aspect", "frost_walker", "knockback", "punch", "cappy" -> 2;
            case "depth_strider", "fortune", "looting", "loyalty", "luck_of_the_sea", "lunge", "lure", "quick_charge", "respiration", "riptide", "soul_speed", "sweeping_edge", "swift_sneak", "thorns", "unbreaking", "wind_burst", "dwarvern_instincts" -> 3;
            case "blast_protection", "fire_protection", "breach", "feather_falling", "piercing", "projectile_protection" -> 4;
            case "bane_of_arthropods", "density", "efficiency", "impaling", "power", "protection", "sharpness", "smite", "infusion" -> 5;
            default -> 225;
        };
	}

	// called on starting any void function in this class
	private static boolean initTestBool(LevelAccessor lvlAcc, Entity ent, BlockEntity tblEnt){
		return ent != null && !lvlAcc.isClientSide() && tblEnt != null;
	}

	// other functions
	private static double getExpCost(LevelAccessor world, BlockPos pos) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null){
			return blockEntity.getPersistentData().getDoubleOr("xpCost", 0);
			}
		return -1;
	}
}