package automandza.convenient_additions.event;

//imports
import automandza.convenient_additions.ConvenientAdditionsMod;
import automandza.convenient_additions.entity.HamsterEntity;
import automandza.convenient_additions.init.ConvenientAdditionsModEntities;
import automandza.convenient_additions.network.ConvAddPacketHandler;
import automandza.convenient_additions.network.PlayerStringPacketC2S;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;


@EventBusSubscriber(modid = ConvenientAdditionsMod.MODID)
public class ConvenientAdditionsEvents {
    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event){
        final PayloadRegistrar registrar = event.registrar("1").executesOn(HandlerThread.MAIN);
        registrar.playToServer(PlayerStringPacketC2S.TYPE, PlayerStringPacketC2S.STREAMED_CODEX, ConvAddPacketHandler::handlePlayerStringPacket);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event){
        event.put(ConvenientAdditionsModEntities.HAMSTER.get(), HamsterEntity.createAttributes().build());
    }
}
