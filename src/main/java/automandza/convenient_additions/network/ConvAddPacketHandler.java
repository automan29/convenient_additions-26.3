package automandza.convenient_additions.network;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Collections;
import java.util.List;

// When Client packets are sent to Server
public class ConvAddPacketHandler {
    // On the server side
    public static List<String> players = Collections.emptyList();
    public static List<String> stringDataNames = Collections.emptyList();
    public static List<List<String>> playerStrings = Collections.emptyList();

    public static void handlePlayerStringPacket(PlayerStringPacketC2S plrStrPacket, IPayloadContext context){
        if(players.contains(plrStrPacket.playerID()) && stringDataNames.contains(plrStrPacket.dataID())){
            playerStrings.get(players.indexOf(plrStrPacket.playerID())).set(stringDataNames.indexOf(plrStrPacket.dataID()), plrStrPacket.value());
        } else {
            stringDataNames.add(plrStrPacket.dataID());
            if(!playerStrings.get(players.indexOf(plrStrPacket.playerID())).isEmpty() && players.contains(plrStrPacket.playerID())){
                playerStrings.get(players.indexOf(plrStrPacket.playerID())).add(plrStrPacket.value());
            } else {
                players.add(plrStrPacket.playerID());
                playerStrings.add(Collections.emptyList());
                playerStrings.get(players.indexOf(plrStrPacket.playerID())).add(plrStrPacket.value());
            }
        }
    }

}
