package fr.citizen.menuiserie.block;

import fr.citizen.menuiserie.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Mémorise la serrure d'une porte à clé (placée sur la moitié basse de la porte). */
public class KeyedDoorBlockEntity extends BlockEntity {
    @Nullable
    private UUID lockId;
    private String lockName = "";

    public KeyedDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.KEYED_DOOR_BE.get(), pos, state);
    }

    @Nullable
    public UUID getLockId() { return lockId; }

    public String getLockName() { return lockName; }

    public void setLock(UUID id, String name) {
        this.lockId = id;
        this.lockName = name == null ? "" : name;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (lockId != null) tag.putUUID("LockId", lockId);
        tag.putString("LockName", lockName);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lockId = tag.hasUUID("LockId") ? tag.getUUID("LockId") : null;
        lockName = tag.getString("LockName");
    }
}
