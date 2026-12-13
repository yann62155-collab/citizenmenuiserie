package fr.citizen.menuiserie.menu;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Creations speciales de l'etabli qui viennent d'autres mods Citizen (aucune recette vanilla ailleurs).
 * Citihub : coeur de la base de guilde (Citizen Guilds). Citizen Pilleur : corrompt la protection d'une base.
 * Affiches seulement si Citizen Guilds est installe.
 */
public final class ExtraCrafts {
    public static final String CITIHUB = "citihub";
    public static final String PILLEUR = "citizenpilleur";
    private static final ResourceLocation CITIHUB_ID = ResourceLocation.fromNamespaceAndPath("citizenguilds", "citihub");
    private static final ResourceLocation PILLEUR_ID = ResourceLocation.fromNamespaceAndPath("citizenguilds", "citizenpilleur");

    private ExtraCrafts() {}

    /** Objet produit, ou null si le mod qui le fournit n'est pas installe. */
    public static Item result(String id) {
        ResourceLocation key = CITIHUB.equals(id) ? CITIHUB_ID : PILLEUR.equals(id) ? PILLEUR_ID : null;
        if (key == null) return null;
        Item item = BuiltInRegistries.ITEM.get(key);
        return item == Items.AIR ? null : item;
    }

    public static Map<Item, Integer> cost(String id) {
        Map<Item, Integer> map = new LinkedHashMap<>();
        if (CITIHUB.equals(id)) {
            map.put(Items.OAK_LOG, 16);
            map.put(Items.STONE_BRICKS, 32);
            map.put(Items.GOLD_INGOT, 4);
            map.put(Items.DIAMOND, 1);
        } else if (PILLEUR.equals(id)) {
            map.put(Items.DARK_OAK_LOG, 8);
            map.put(Items.OBSIDIAN, 4);
            map.put(Items.IRON_INGOT, 6);
            map.put(Items.ENDER_PEARL, 2);
        }
        return map;
    }
}
