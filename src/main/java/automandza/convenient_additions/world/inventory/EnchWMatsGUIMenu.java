package automandza.convenient_additions.world.inventory;

import automandza.convenient_additions.block.EnchScienceResearchTableBlock;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

import automandza.convenient_additions.procedures.EnchWMatsOpenTickProcedure;
import automandza.convenient_additions.network.EnchWMatsGUISlotMessage;
import automandza.convenient_additions.init.ConvenientAdditionsModMenus;

@EventBusSubscriber
public class EnchWMatsGUIMenu extends AbstractContainerMenu implements ConvenientAdditionsModMenus.MenuAccessor {
	public final Map<String, Object> menuState = new HashMap<>() {
		@Override
		public Object put(String key, Object value) {
			if (!this.containsKey(key) && this.size() >= 8)
				return null;
			return super.put(key, value);
		}
	};
	public final Level world;
	public final Player entity;
	public int x, y, z;
	public static final int slotCount = 3;

	private ContainerLevelAccess access = ContainerLevelAccess.NULL;
	private Container internal;
	private final Map<Integer, Slot> customSlots = new HashMap<>();
	private boolean bound = false;
	private Supplier<Boolean> boundItemMatcher = null;
	private Entity boundEntity = null;
	private BlockEntity boundBlockEntity = null;

	public EnchWMatsGUIMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
		super(ConvenientAdditionsModMenus.ENCH_W_MATS_GUI.get(), id);
		this.entity = inv.player;
		this.world = inv.player.level();
		this.internal = new SimpleContainer(slotCount);
		BlockPos pos = null;
		if (extraData != null) {
			pos = extraData.readBlockPos();
			this.x = pos.getX();
			this.y = pos.getY();
			this.z = pos.getZ();
			access = ContainerLevelAccess.create(world, pos);
		}
		if (pos != null) {
			if (extraData.readableBytes() == 1) { // bound to item
				byte hand = extraData.readByte();
				ItemStack itemstack = hand == 0 ? this.entity.getMainHandItem() : this.entity.getOffhandItem();
				this.boundItemMatcher = () -> itemstack == (hand == 0 ? this.entity.getMainHandItem() : this.entity.getOffhandItem());
			} else if (extraData.readableBytes() > 1) { // bound to entity
				extraData.readByte(); // drop padding
				boundEntity = world.getEntity(extraData.readVarInt());
				if (boundEntity != null && boundEntity instanceof Container contr) {
					this.internal = contr;
					this.bound = true;
				}
			} else { // might be bound to block
				boundBlockEntity = this.world.getBlockEntity(pos);
				if (boundBlockEntity instanceof BaseContainerBlockEntity baseContainerBlockEntity) {
					this.internal = baseContainerBlockEntity;
					this.bound = true;
				}
			}
		}

		this.customSlots.put(0, this.addSlot(new Slot(internal, 0, 24, 27) {
			private final int slot = 0;
		}));

		this.customSlots.put(1, this.addSlot(new Slot(internal, 1, 24, 55) {
			private final int slot = 1;

			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.getItem() == Items.LAPIS_LAZULI || stack.getItem() == Items.AMETHYST_SHARD;
			}
		}));

		this.customSlots.put(2, this.addSlot(new Slot(internal, 2, 72, 27) {
			private final int slot = 2;
		}));

		/*
		this.customSlots.put(3, this.addSlot(new Slot(internal, 3, 149, 27) {
			private final int slot = 3;
			private int x = EnchWMatsGUIMenu.this.x;
			private int y = EnchWMatsGUIMenu.this.y;

			@Override
			public void onTake(Player entity, ItemStack stack) {
				super.onTake(entity, stack);
				slotChanged(3, 1, stack.getCount());
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		}));
		*/


		// player inventory innit
		for (int slotY = 0; slotY < 3; ++slotY) {
			for (int slotX = 0; slotX < 9; ++slotX) {
				this.addSlot(new Slot(inv, slotX + (slotY + 1) * 9, 9 + 8 + slotX * 18, 7 + 84 + slotY * 18));
			}
		}
		// hotbar
		for (int slotX = 0; slotX < 9; ++slotX) {
			this.addSlot(new Slot(inv, slotX, 9 + 8 + slotX * 18, 7 + 142));
		}
	}

	@Override
	public boolean stillValid(Player player) {
		if (this.bound) {
			if (this.boundItemMatcher != null)
				return this.boundItemMatcher.get();
			else if (this.boundBlockEntity != null)
				return AbstractContainerMenu.stillValid(this.access, player, this.boundBlockEntity.getBlockState().getBlock());
			else if (this.boundEntity != null)
				return this.boundEntity.isAlive();
		}
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		ItemStack iStackClone = ItemStack.EMPTY;
		Slot slot = (Slot) this.slots.get(index);
		if (slot.hasItem()) {
			ItemStack itemStack = slot.getItem();
			iStackClone = itemStack.copy();

			if (index < slotCount) {
				// within machine slots
				if (!this.moveItemStackTo(itemStack, slotCount, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
				slot.onQuickCraft(itemStack, iStackClone);

			} else if ((itemStack.getItem() == Items.AMETHYST_SHARD || iStackClone.getItem() == Items.LAPIS_LAZULI) && this.moveItemStackTo(itemStack, 1, slotCount, false)){ // if lapis or amethest tries moving to fuel slot
				return ItemStack.EMPTY;
			} else if (itemStack.getCount() > 1 && this.moveItemStackTo(itemStack, 2, slotCount, false)){ // if more than 1 item, probably material so tries moving to material slot
				return ItemStack.EMPTY;
			} else if (!this.moveItemStackTo(itemStack, 0, slotCount, false)) { // tries to move to first slot
				// could not move to first slot
				if (index < slotCount + 27) {
					if (!this.moveItemStackTo(itemStack, slotCount + 27, this.slots.size(), true)) {
						return ItemStack.EMPTY;
					}
				} else {
					if (!this.moveItemStackTo(itemStack, slotCount, slotCount + 27, false)) {
						return ItemStack.EMPTY;
					}
				}
				return ItemStack.EMPTY;
			}
			if (itemStack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			if (itemStack.getCount() == iStackClone.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(playerIn, itemStack);
		}
		return iStackClone;
	}


	@Override
	protected boolean moveItemStackTo(ItemStack iStack, int slotPos, int maxSlotPos, boolean movingFromMachine) {
		boolean flag = false;
		int i = slotPos;
		if (movingFromMachine) {
			i = maxSlotPos - 1;
		}
		if (iStack.isStackable()) {
			while (!iStack.isEmpty() && (movingFromMachine ? i >= slotPos : i < maxSlotPos)) {
				Slot slot = this.slots.get(i);
				ItemStack itemstack = slot.getItem();
				if (slot.mayPlace(itemstack) && !itemstack.isEmpty() && ItemStack.isSameItemSameComponents(iStack, itemstack)) {
					int j = itemstack.getCount() + iStack.getCount();
					int k = slot.getMaxStackSize(itemstack);
					if (j <= k) {
						iStack.setCount(0);
						itemstack.setCount(j);
						slot.set(itemstack);
						flag = true;
					} else if (itemstack.getCount() < k) {
						iStack.shrink(k - itemstack.getCount());
						itemstack.setCount(k);
						slot.set(itemstack);
						flag = true;
					}
				}
				if (movingFromMachine) {
					i--;
				} else {
					i++;
				}
			}
		}
		if (!iStack.isEmpty()) {
			if (movingFromMachine) {
				i = maxSlotPos - 1;
			} else {
				i = slotPos;
			}
			while (movingFromMachine ? i >= slotPos : i < maxSlotPos) {
				Slot slot1 = this.slots.get(i);
				ItemStack itemstack1 = slot1.getItem();
				if (itemstack1.isEmpty() && slot1.mayPlace(iStack)) {
					int l = slot1.getMaxStackSize(iStack);
					slot1.setByPlayer(iStack.split(Math.min(iStack.getCount(), l)));
					slot1.setChanged();
					flag = true;
					break;
				}
				if (movingFromMachine) {
					i--;
				} else {
					i++;
				}
			}
		}
		return flag;
	}

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);
		if (!bound && playerIn instanceof ServerPlayer serverPlayer) {
			if (!serverPlayer.isAlive() || serverPlayer.hasDisconnected()) {
				for (int j = 0; j < internal.getContainerSize(); ++j) {
					playerIn.drop(internal.getItem(j), false, Prediction.SERVER_ONLY);
					internal.setItem(j, ItemStack.EMPTY);
				}
			} else {
				for (int i = 0; i < internal.getContainerSize(); ++i) {
					playerIn.getInventory().placeItemBackInInventory(internal.getItem(i), Prediction.SERVER_ONLY);
					internal.setItem(i, ItemStack.EMPTY);
				}
			}
		}
	}

	private void slotChanged(int slotid, int ctype, int meta) {
		if (this.world != null && this.world.isClientSide()) {
			ClientPacketDistributor.sendToServer(new EnchWMatsGUISlotMessage(slotid, x, y, z, ctype, meta));
			EnchWMatsGUISlotMessage.handleSlotAction(entity, slotid, ctype, meta, x, y, z);
		}
	}

	@Override
	public Map<Integer, Slot> getSlots() {
		return Collections.unmodifiableMap(customSlots);
	}

	@Override
	public Map<String, Object> getMenuState() {
		return menuState;
	}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		Player entity = event.getEntity();
		if (entity.containerMenu instanceof EnchWMatsGUIMenu menu) {
			Level world = menu.world;
			double x = menu.x;
			double y = menu.y;
			double z = menu.z;
			EnchWMatsOpenTickProcedure.execute(world, x, y, z, entity);
		}
	}
}