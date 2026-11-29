package fr.citizen.menuiserie;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Les styles de clés au choix du joueur. */
public enum KeyStyle {
    IRON("iron", "Fer", Items.IRON_INGOT),
    COPPER("copper", "Cuivre", Items.COPPER_INGOT),
    GOLD("gold", "Or", Items.GOLD_INGOT);

    private final String id;
    private final String displayName;
    private final Item ingot;

    KeyStyle(String id, String displayName, Item ingot) {
        this.id = id;
        this.displayName = displayName;
        this.ingot = ingot;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    /** Lingot nécessaire pour tailler une clé de ce style. */
    public Item ingot() { return ingot; }

    public static KeyStyle byIndex(int index) {
        KeyStyle[] v = values();
        return index >= 0 && index < v.length ? v[index] : null;
    }

    public static KeyStyle byIngot(Item item) {
        for (KeyStyle s : values()) if (s.ingot == item) return s;
        return null;
    }
}
