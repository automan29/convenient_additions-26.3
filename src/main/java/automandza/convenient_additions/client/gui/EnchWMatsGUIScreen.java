package automandza.convenient_additions.client.gui;

import automandza.convenient_additions.init.ConvenientAdditionsModMenus;
import automandza.convenient_additions.network.EnchResearchGUIButtonMessage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import automandza.convenient_additions.world.inventory.EnchWMatsGUIMenu;
import automandza.convenient_additions.init.ConvenientAdditionsModScreens;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.NonNull;

public class EnchWMatsGUIScreen extends AbstractContainerScreen<EnchWMatsGUIMenu> implements ConvenientAdditionsModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z, imageWidth, imageHeight;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	private static final Identifier IMAGE_0 = Identifier.parse("convenient_additions:textures/screens/ench_mats_machine_bg.png");
	private static final Identifier IMAGE_1 = Identifier.parse("convenient_additions:textures/screens/amethest_box_overlay.png");
	private static final Identifier FUEL_SLOT_IMG = Identifier.parse("convenient_additions:textures/screens/fuel_slot_overlay.png");

	public EnchWMatsGUIScreen(EnchWMatsGUIMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 194;
		this.imageHeight = 180;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		menuStateUpdateActive = false;
	}

	@Override
	public void extractRenderState(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
		this.extractTooltip(guiGraphics, mouseX, mouseY);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		Player plyr = this.entity;
		int timra = (int) plyr.tickCount % 60;
		int fuelSlotImgPos = 0;
		if (plyr.containerMenu instanceof ConvenientAdditionsModMenus.MenuAccessor menuAcc) {
			if (menuAcc.getSlots().get(1).getItem().getItem() == Items.LAPIS_LAZULI){
				fuelSlotImgPos = 16;
			} else if (menuAcc.getSlots().get(1).getItem().getItem() != Items.AMETHYST_SHARD){
				fuelSlotImgPos = timra <= 29 ? 0 : 16;
			}
		}

		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_0, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 194, 180);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, IMAGE_1, this.leftPos + 24, this.topPos + 55, 0, 0, 16, 16, 16, 16);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, FUEL_SLOT_IMG, this.leftPos + 24, this.topPos + 55, 0, fuelSlotImgPos, 16, 16, 16, 32);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
		guiGraphics.text(this.font, Component.translatable("gui.convenient_additions.ench_w_mats_gui.label_inventory"), 49, 75, -6843986, true);
	}

	@Override
	public void init() {
		super.init();

		// button to apply enhancements
		ImageButton imagebutton_enhancement_machine_modify = new ImageButton(this.leftPos + 150, this.topPos + 26, 20, 20,
				new WidgetSprites(Identifier.parse("convenient_additions:textures/screens/enhancement_machine_modify_button.png"), Identifier.parse("convenient_additions:textures/screens/enhancement_machine_modify_button_pressed.png")),
				_ -> {
					int x = EnchWMatsGUIScreen.this.x;
					int y = EnchWMatsGUIScreen.this.y;
					int id = 3;
					ClientPacketDistributor.sendToServer(new EnchResearchGUIButtonMessage(id, x, y, z));
					EnchResearchGUIButtonMessage.handleButtonAction(entity, id, x, y, z);
				}
		) {
			@Override
			public void extractContents(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
				guiGraphics.blit(RenderPipelines.GUI_TEXTURED, sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_enhancement_machine_modify);
	}
}