package automandza.convenient_additions.init;

import automandza.convenient_additions.client.model.animal.HamsterModel;
import automandza.convenient_additions.client.renderer.HamsterRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import automandza.convenient_additions.client.renderer.SnowCreeperRenderer;

@EventBusSubscriber(Dist.CLIENT)
public class ConvenientAdditionsModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ConvenientAdditionsModEntities.SNOW_CREEPER.get(), SnowCreeperRenderer::new);
	}

	@SubscribeEvent
	static void onClientSetup(FMLClientSetupEvent event){
		EntityRenderers.register(ConvenientAdditionsModEntities.HAMSTER.get(), HamsterRenderer::new);
	}

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event){
		event.registerLayerDefinition(ConvAddModCustomResourceLoc.HAMSTER, HamsterModel::createBodyLayer);
	}
}