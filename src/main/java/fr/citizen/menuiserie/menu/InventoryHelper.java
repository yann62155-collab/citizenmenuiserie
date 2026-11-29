package fr.citizen.menuiserie.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

/** Outils pour compter / retirer des matériaux dans l'inventaire du joueur. */
public final class InventoryHelper {
    private InventoryHelper() {}

    public static int count(Player player, Item item) {
        Inventory inv = player.getInventory();
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(item) && !s.isDamaged()) total += s.getCount();
        }
        return total;
    }

    public static boolean hasAll(Player player, Map<Item, Integer> cost) {
        for (Map.Entry<Item, Integer> e : cost.entrySet()) {
            if (count(player, e.getKey()) < e.getValue()) return false;
        }
        return true;
    }

    /** Retire les matériaux (à n'appeler qu'après {@link #hasAll}). */
    public static void removeAll(Player player, Map<Item, Integer> cost) {
        Inventory inv = player.getInventory();
        for (Map.Entry<Item, Integer> e : cost.entrySet()) {
            int remaining = e.getValue();
            for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
                ItemStack s = inv.getItem(i);
                if (s.is(e.getKey()) && !s.isDamaged()) {
                    int take = Math.min(remaining, s.getCount());
                    s.shrink(take);
                    remaining -= take;
                }
            }
        }
        inv.setChanged();
    }

    public static Map<Item, Integer> merge(Map<Item, Integer> a, Map<Item, Integer> b) {
        Map<Item, Integer> out = new LinkedHashMap<>(a);
        b.forEach((k, v) -> out.merge(k, v, Integer::sum));
        return out;
    }

    public static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
