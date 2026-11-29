package fr.citizen.menuiserie.network;

import fr.citizen.menuiserie.CitizenMenuiserie;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client → serveur : fabriquer une porte (index du modèle, index du style de clé, nom de la serrure). */
public record CraftDoorPayload(int doorType, int keyStyle, String lockName) implements CustomPacketPayload {
    public static final Type<CraftDoorPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(CitizenMenuiserie.MODID, "craft_door"));

    public static final StreamCodec<ByteBuf, CraftDoorPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, CraftDoorPayload::doorType,
        ByteBufCodecs.VAR_INT, CraftDoorPayload::keyStyle,
        ByteBufCodecs.stringUtf8(64), CraftDoorPayload::lockName,
        CraftDoorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
