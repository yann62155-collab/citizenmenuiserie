package fr.citizen.menuiserie.network;

import fr.citizen.menuiserie.CitizenMenuiserie;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> serveur : fabriquer une creation speciale de l'etabli (ex. « citihub »). */
public record CraftExtraPayload(String id) implements CustomPacketPayload {
    public static final Type<CraftExtraPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(CitizenMenuiserie.MODID, "craft_extra"));

    public static final StreamCodec<ByteBuf, CraftExtraPayload> STREAM_CODEC =
        ByteBufCodecs.stringUtf8(32).map(CraftExtraPayload::new, CraftExtraPayload::id);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
