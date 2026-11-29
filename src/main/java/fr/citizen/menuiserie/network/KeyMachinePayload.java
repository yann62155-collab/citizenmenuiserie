package fr.citizen.menuiserie.network;

import fr.citizen.menuiserie.CitizenMenuiserie;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client → serveur : action de la machine à clés (dupliquer / forger des clés vierges). */
public record KeyMachinePayload(int action, String holder) implements CustomPacketPayload {
    public static final Type<KeyMachinePayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(CitizenMenuiserie.MODID, "key_machine"));

    public static final StreamCodec<ByteBuf, KeyMachinePayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, KeyMachinePayload::action,
        ByteBufCodecs.stringUtf8(64), KeyMachinePayload::holder,
        KeyMachinePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
