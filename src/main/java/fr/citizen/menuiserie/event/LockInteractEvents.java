package fr.citizen.menuiserie.event;

import fr.citizen.menuiserie.CitizenMenuiserie;
import fr.citizen.menuiserie.block.KeyedDoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Les portes à clé gèrent elles-mêmes leur accès : seule la bonne clé les ouvre.
 * Ce gestionnaire passe donc AVANT les protections de zone (WorldGuard, claims…) :
 * priorité maximale, et il reçoit aussi les clics déjà annulés par un plugin.
 * Il ne concerne QUE les portes à clé de la menuiserie ; tous les autres blocs
 * restent soumis aux protections normales.
 */
@EventBusSubscriber(modid = CitizenMenuiserie.MODID)
public final class LockInteractEvents {
    private LockInteractEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onRightClickDoor(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof KeyedDoorBlock door)) return;

        Player player = event.getEntity();
        if (player.isSpectator()) return;

        // Le clic est entièrement pris en charge ici : la suite (plugins, vanilla) est ignorée.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));

        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!level.isClientSide) door.tryUse(state, level, pos, player);
    }
}
