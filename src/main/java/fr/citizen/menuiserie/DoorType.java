package fr.citizen.menuiserie;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

import java.util.LinkedHashMap;
import java.util.Map;

/** Les différents modèles de portes à clé fabricables à l'établi de menuiserie. */
public enum DoorType {
    OAK("oak", "Chêne", Items.OAK_PLANKS, 6, true, MapColor.WOOD),
    SPRUCE("spruce", "Épicéa", Items.SPRUCE_PLANKS, 6, true, MapColor.PODZOL),
    BIRCH("birch", "Bouleau", Items.BIRCH_PLANKS, 6, true, MapColor.SAND),
    DARK_OAK("dark_oak", "Chêne noir", Items.DARK_OAK_PLANKS, 6, true, MapColor.COLOR_BROWN),
    IRON("iron", "Fer forgé", Items.IRON_INGOT, 6, false, MapColor.METAL);

    private final String id;
    private final String displayName;
    private final Item mainMaterial;
    private final int mainCount;
    private final boolean wooden;
    private final MapColor mapColor;
    private BlockSetType blockSetType;

    DoorType(String id, String displayName, Item mainMaterial, int mainCount, boolean wooden, MapColor mapColor) {
        this.id = id;
        this.displayName = displayName;
        this.mainMaterial = mainMaterial;
        this.mainCount = mainCount;
        this.wooden = wooden;
        this.mapColor = mapColor;
    }

    public String id() { return id; }
    public String blockId() { return "locked_" + id + "_door"; }
    public String displayName() { return displayName; }
    public boolean wooden() { return wooden; }
    public MapColor mapColor() { return mapColor; }
    public SoundType soundType() { return wooden ? SoundType.WOOD : SoundType.METAL; }

    /** Matériaux de la porte (hors clé). */
    public Map<Item, Integer> cost() {
        Map<Item, Integer> map = new LinkedHashMap<>();
        map.put(mainMaterial, mainCount);
        // La serrure : un lingot de fer (les portes en fer forgé en ont déjà 6).
        map.merge(Items.IRON_INGOT, 1, Integer::sum);
        return map;
    }

    /**
     * Jeu de sons/comportements de la porte. canOpenByHand = false : les zombies et villageois
     * ne peuvent ni l'ouvrir ni la défoncer, et la charge de vent ne l'ouvre pas.
     */
    public BlockSetType blockSetType() {
        if (blockSetType == null) {
            blockSetType = wooden
                ? new BlockSetType(CitizenMenuiserie.MODID + "_locked_" + id, false, false, false,
                    BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundType.WOOD,
                    SoundEvents.WOODEN_DOOR_CLOSE, SoundEvents.WOODEN_DOOR_OPEN,
                    SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundEvents.WOODEN_TRAPDOOR_OPEN,
                    SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF, SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON,
                    SoundEvents.WOODEN_BUTTON_CLICK_OFF, SoundEvents.WOODEN_BUTTON_CLICK_ON)
                : new BlockSetType(CitizenMenuiserie.MODID + "_locked_" + id, false, false, false,
                    BlockSetType.PressurePlateSensitivity.MOBS, SoundType.METAL,
                    SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN,
                    SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
                    SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
                    SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON);
            BlockSetType.register(blockSetType);
        }
        return blockSetType;
    }

    public static DoorType byIndex(int index) {
        DoorType[] v = values();
        return index >= 0 && index < v.length ? v[index] : null;
    }
}
