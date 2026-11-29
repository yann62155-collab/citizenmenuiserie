package fr.citizen.menuiserie.lock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Locale;
import java.util.UUID;

/**
 * Données de serrure portées par une clé ou par un item de porte.
 *
 * @param lockId   identifiant unique de la serrure (partagé entre la porte et toutes ses clés)
 * @param lockName nom donné à la serrure par le menuisier (ex : « Boutique de Jean »)
 * @param holder   porteur de la clé (ex : « Propriétaire », « Employé : Paul »), vide pour une porte
 */
public record LockData(UUID lockId, String lockName, String holder) {

    public static final Codec<LockData> CODEC = RecordCodecBuilder.create(i -> i.group(
        UUIDUtil.CODEC.fieldOf("lock_id").forGetter(LockData::lockId),
        Codec.STRING.optionalFieldOf("lock_name", "").forGetter(LockData::lockName),
        Codec.STRING.optionalFieldOf("holder", "").forGetter(LockData::holder)
    ).apply(i, LockData::new));

    public static final StreamCodec<ByteBuf, LockData> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, LockData::lockId,
        ByteBufCodecs.STRING_UTF8, LockData::lockName,
        ByteBufCodecs.STRING_UTF8, LockData::holder,
        LockData::new);

    /** Code court lisible, gravé sur la clé et la porte (ex : « A3F2 »). */
    public String shortCode() {
        return shortCode(lockId);
    }

    public static String shortCode(UUID id) {
        return id.toString().substring(0, 4).toUpperCase(Locale.ROOT);
    }

    public LockData withHolder(String newHolder) {
        return new LockData(lockId, lockName, newHolder);
    }

    /** Nettoie un texte saisi par un joueur (longueur, codes couleur). */
    public static String sanitize(String raw) {
        if (raw == null) return "";
        String s = raw.replace("§", "").trim();
        return s.length() > 32 ? s.substring(0, 32) : s;
    }
}
