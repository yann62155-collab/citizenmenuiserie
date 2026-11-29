package fr.citizen.menuiserie.block;

import fr.citizen.menuiserie.DoorType;
import fr.citizen.menuiserie.ModRegistry;
import fr.citizen.menuiserie.item.BlankKeyItem;
import fr.citizen.menuiserie.item.KeyItem;
import fr.citizen.menuiserie.lock.LockData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Porte verrouillée : elle ne s'ouvre qu'avec la bonne clé tenue en main.
 * Ni la redstone, ni les mobs, ni la charge de vent ne peuvent l'ouvrir.
 */
public class KeyedDoorBlock extends DoorBlock implements EntityBlock {
    private final DoorType doorType;

    public KeyedDoorBlock(DoorType doorType, Properties properties) {
        super(doorType.blockSetType(), properties);
        this.doorType = doorType;
    }

    public DoorType getDoorType() { return doorType; }

    // ------------------------------------------------------------------ Bloc-entité

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new KeyedDoorBlockEntity(pos, state) : null;
    }

    public static BlockPos lowerPos(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
    }

    @Nullable
    public static KeyedDoorBlockEntity getDoorEntity(Level level, BlockState state, BlockPos pos) {
        return level.getBlockEntity(lowerPos(state, pos)) instanceof KeyedDoorBlockEntity be ? be : null;
    }

    // ------------------------------------------------------------------ Pose / casse

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        LockData data = stack.get(ModRegistry.LOCK_DATA.get());
        if (data != null && level.getBlockEntity(pos) instanceof KeyedDoorBlockEntity be) {
            be.setLock(data.lockId(), data.lockName());
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        // Une porte à clé se pose toujours fermée, même à côté d'un signal de redstone.
        return state == null ? null : state.setValue(OPEN, false).setValue(POWERED, false);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (state.getValue(HALF) != DoubleBlockHalf.LOWER) return List.of();
        ItemStack stack = new ItemStack(this.asItem());
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof KeyedDoorBlockEntity door && door.getLockId() != null) {
            // La porte démontée garde sa serrure : les clés existantes l'ouvriront toujours.
            stack.set(ModRegistry.LOCK_DATA.get(), new LockData(door.getLockId(), door.getLockName(), ""));
        }
        return List.of(stack);
    }

    // ------------------------------------------------------------------ Verrouillage

    /** La redstone n'a aucun effet sur une porte à clé. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
    }

    /** Appelé par les mobs (zombies, villageois…) : refusé. */
    @Override
    public void setOpen(@Nullable Entity entity, Level level, BlockState state, BlockPos pos, boolean open) {
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) tryUse(state, level, pos, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide) tryUse(state, level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Ouvre ou ferme la porte si le joueur tient la bonne clé.
     * Public : aussi appelé par {@link fr.citizen.menuiserie.event.LockInteractEvents}
     * pour passer avant les plugins de protection (WorldGuard…).
     */
    public void tryUse(BlockState state, Level level, BlockPos pos, Player player) {
        KeyedDoorBlockEntity door = getDoorEntity(level, state, pos);
        if (door == null) return;

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        ItemStack key = main.getItem() instanceof KeyItem ? main
            : off.getItem() instanceof KeyItem ? off : ItemStack.EMPTY;

        if (key.isEmpty()) {
            if (main.getItem() instanceof BlankKeyItem || off.getItem() instanceof BlankKeyItem) {
                deny(level, pos, player, "Une clé vierge n'ouvre rien : faites-la tailler à la machine à clés.");
            } else {
                deny(level, pos, player, "Cette porte est verrouillée. Il vous faut une clé en main pour l'ouvrir.");
            }
            return;
        }

        LockData data = key.get(ModRegistry.LOCK_DATA.get());
        if (data == null) {
            deny(level, pos, player, "Cette clé n'est taillée pour aucune serrure.");
            return;
        }

        if (door.getLockId() == null) {
            // Porte posée depuis le mode créatif : la serrure s'ajuste à la première clé.
            door.setLock(data.lockId(), data.lockName());
            player.displayClientMessage(Component.literal("La serrure s'est ajustée à cette clé ("
                + data.shortCode() + ").").withStyle(ChatFormatting.GOLD), true);
        } else if (!door.getLockId().equals(data.lockId())) {
            deny(level, pos, player, "Ce n'est pas la bonne clé.");
            return;
        }

        boolean open = !state.getValue(OPEN);
        level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        level.playSound(null, pos, open ? type().doorOpen() : type().doorClose(), SoundSource.BLOCKS,
            1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    private static void deny(Level level, BlockPos pos, Player player, String message) {
        player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.RED), true);
        level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.8F, 1.0F);
    }
}
