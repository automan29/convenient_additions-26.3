package automandza.convenient_additions.item;

import automandza.convenient_additions.ConvenientAdditionsMod;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.ArrayList;
import java.util.List;


@EventBusSubscriber(modid = ConvenientAdditionsMod.MODID)
public class ItemEntityOverride {
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player player) {
            List<String> despawnWarningItemList = new ArrayList<>();
            for (ItemEntity itemEntDrop : event.getDrops()) {
                if (noDespawnWhenKilled(itemEntDrop.getItem()) || itemEntDrop.fireImmune()) {
                    itemEntDrop.setUnlimitedLifetime();
                } else {
                    despawnWarningItemList.add(itemEntDrop.getItem().getItem().toString());
                }
            }
            if (!despawnWarningItemList.isEmpty()){
                String playerDeathLocation = "X="+Math.round(player.getX())+", Y="+Math.round(player.getY())+", Z="+Math.round(player.getZ());
                System.out.println(player.getName().toString().replaceFirst("literal\\{", "").replace("}", "") +" has died at position: " + playerDeathLocation + ". The following items are at risk of despawning:");
                System.out.println(despawnWarningItemList);
            }
        }
    }


    public static boolean noDespawnWhenKilled(ItemStack iStack) {
        TagKey<Item> toolTags = ItemTags.create(Identifier.parse("c:tools"));
        TagKey<Item> armourTags = ItemTags.create(Identifier.parse("c:armors/humanoid"));
        TagKey<Item> obsidianTags = ItemTags.create(Identifier.parse("c:obsidians"));
        TagKey<Item> gemTags = ItemTags.create(Identifier.parse("c:gems"));
        TagKey<Item> ingotTags = ItemTags.create(Identifier.parse("c:ingots"));

        String itemName = iStack.getItem().toString().substring(iStack.getItem().toString().indexOf(":")+1);


        if (iStack.is(obsidianTags) || iStack.is(gemTags)){
            return true;
        }

        if (itemName.startsWith("diamond") || itemName.startsWith("netherite") || itemName.startsWith("thasium") || itemName.startsWith("premium")){
            return true;
        }

        if (iStack.is(toolTags) || iStack.is(armourTags) || iStack.is(ingotTags)){
            return !(itemName.startsWith("wooden_") || itemName.startsWith("wodden_") || (itemName.startsWith("stone_") && !itemName.endsWith("drill")) || itemName.startsWith("copper_") || itemName.startsWith("iron_") || itemName.startsWith("gold_") || itemName.startsWith("golden_"));
        }


        return false;
    }
}
