package automandza.convenient_additions.init;

import automandza.convenient_additions.ConvenientAdditionsMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public class ConvAddModCustomResourceLoc {
	public static final Identifier WHITE_PIXEL = Identifier.parse("convenient_additions:textures/screens/white_pixel.png");
	public static final Identifier INFO_ICON = Identifier.parse("convenient_additions:textures/screens/info_icon.png");
	public static final Identifier GENERIC_BAR_BACKGROUND = Identifier.parse("convenient_additions:textures/screens/generic_bar_bg.png");

	public static final ModelLayerLocation HAMSTER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(ConvenientAdditionsMod.MODID, "hamster_model"), "main");
}