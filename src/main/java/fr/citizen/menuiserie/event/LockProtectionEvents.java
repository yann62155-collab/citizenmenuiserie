package fr.citizen.menuiserie.event;

import fr.citizen.menuiserie.CitizenMenuiserie;
import fr.citizen.menuiserie.ModRegistry;
import fr.citizen.menuiserie.block.KeyedDoorBlock;
import fr.citizen.menuiserie.block.KeyedDoorBlockEntity;
import fr.citizen.menuiserie.item.KeyItem;
import fr.citizen.menuiserie.lock.LockData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.UUID;

/**
 * Empêche de démonter une porte à clé sans posséder la bonne clé dans son inventaire.
 * Les joueurs en créatif et les opérateurs (niveau 2+) ne sont pas bloqués.
 */
@EventBusSubscriber(modid = CitizenMenuiserie.MODID)
public final class LockProtectionEvents {
    private LockProtectionEvents() {}

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getState().getBlock() instanceof KeyedDoorBlock)) return;
        if (!(event.getLevel() instanceof Level level)) return;
        Player player = event.getPlayer();
        if (player.isCreative() || player.hasPermissions(2)) return;

        KeyedDoorBlockEntity door = KeyedDoorBlock.getDoorEntity(level, event.getState(), event.getPos());
        if (door == null || door.getLockId() == null) return;

        if (!hasKey(player, door.getLockId())) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal(
                "Cette porte est verrouillée : il faut posséder sa clé pour la démonter.")
                .withStyle(ChatFormatting.RED), true);
        }
    }

    private static boolean hasKey(Player player, UUID lockId) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() instanceof KeyItem) {
                LockData data = s.get(ModRegistry.LOCK_DATA.get());
                if (data != null && lockId.equals(data.lockId())) return true;
            }
        }
        return false;
    }
}
