package automandza.convenient_additions.network;

import automandza.convenient_additions.ConvenientAdditionsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record PlayerStringPacketC2S(String dataID, String playerID, String value) implements CustomPacketPayload {
    public static final Type<PlayerStringPacketC2S> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ConvenientAdditionsMod.MODID, "player_string_packet"));

    // Formatted as:
    // the 'Variable name'
    // Identifier for the player which will have to match exactly
    // the value as a String

    // most often used for unlocked enhancements
    // so that it doesn't get deleted on player respawn

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerStringPacketC2S> STREAMED_CODEX = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            PlayerStringPacketC2S::dataID,

            ByteBufCodecs.STRING_UTF8,
            PlayerStringPacketC2S::playerID,

            ByteBufCodecs.STRING_UTF8,
            PlayerStringPacketC2S::value,

            PlayerStringPacketC2S::new
    );


    @Override
    public Type<? extends CustomPacketPayload> type(){
        return TYPE;
    }
}
