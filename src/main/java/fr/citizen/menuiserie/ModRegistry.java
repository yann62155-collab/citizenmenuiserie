package fr.citizen.menuiserie;

import fr.citizen.menuiserie.block.KeyMachineBlock;
import fr.citizen.menuiserie.bow.BowType;
import fr.citizen.menuiserie.bow.CitizenBowItem;
import fr.citizen.menuiserie.block.KeyedDoorBlock;
import fr.citizen.menuiserie.block.KeyedDoorBlockEntity;
import fr.citizen.menuiserie.block.MenuiserieTableBlock;
import fr.citizen.menuiserie.item.BlankKeyItem;
import fr.citizen.menuiserie.item.KeyItem;
import fr.citizen.menuiserie.item.KeyedDoorItem;
import fr.citizen.menuiserie.lock.LockData;
import fr.citizen.menuiserie.menu.KeyMachineMenu;
import fr.citizen.menuiserie.menu.MenuiserieMenu;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModRegistry {
    private ModRegistry() {}

    public static final String MODID = CitizenMenuiserie.MODID;

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // ---- Composant de données : serrure ----
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<LockData>> LOCK_DATA =
        DATA_COMPONENTS.register("lock_data", () -> DataComponentType.<LockData>builder()
            .persistent(LockData.CODEC)
            .networkSynchronized(LockData.STREAM_CODEC)
            .build());

    // ---- Meubles ----
    public static final DeferredBlock<MenuiserieTableBlock> MENUISERIE_TABLE = BLOCKS.register("menuiserie_table",
        () -> new MenuiserieTableBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<KeyMachineBlock> KEY_MACHINE = BLOCKS.register("key_machine",
        () -> new KeyMachineBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.METAL).noOcclusion()));

    public static final DeferredItem<BlockItem> MENUISERIE_TABLE_ITEM = ITEMS.registerSimpleBlockItem(MENUISERIE_TABLE);
    public static final DeferredItem<BlockItem> KEY_MACHINE_ITEM = ITEMS.registerSimpleBlockItem(KEY_MACHINE);

    // ---- Portes à clé ----
    public static final Map<DoorType, DeferredBlock<KeyedDoorBlock>> DOORS = new EnumMap<>(DoorType.class);
    public static final Map<DoorType, DeferredItem<KeyedDoorItem>> DOOR_ITEMS = new EnumMap<>(DoorType.class);

    // ---- Clés ----
    public static final Map<KeyStyle, DeferredItem<KeyItem>> KEYS = new EnumMap<>(KeyStyle.class);
    public static final Map<KeyStyle, DeferredItem<BlankKeyItem>> BLANK_KEYS = new EnumMap<>(KeyStyle.class);

    static {
        for (DoorType type : DoorType.values()) {
            DeferredBlock<KeyedDoorBlock> block = BLOCKS.register(type.blockId(), () -> {
                BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                    .mapColor(type.mapColor())
                    .strength(type.wooden() ? 5.0F : 8.0F, 1200.0F)
                    .sound(type.soundType())
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY);
                if (type.wooden()) props = props.ignitedByLava();
                return new KeyedDoorBlock(type, props);
            });
            DOORS.put(type, block);
            DOOR_ITEMS.put(type, ITEMS.register(type.blockId(),
                () -> new KeyedDoorItem(block.get(), new Item.Properties())));
        }
        for (KeyStyle style : KeyStyle.values()) {
            KEYS.put(style, ITEMS.register(style.id() + "_key",
                () -> new KeyItem(style, new Item.Properties().stacksTo(1))));
            BLANK_KEYS.put(style, ITEMS.register("blank_" + style.id() + "_key",
                () -> new BlankKeyItem(style, new Item.Properties().stacksTo(16))));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KeyedDoorBlockEntity>> KEYED_DOOR_BE =
        BLOCK_ENTITIES.register("keyed_door", () -> BlockEntityType.Builder.of(KeyedDoorBlockEntity::new,
            DOORS.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    // ---- Arcs ----
    public static final Map<BowType, DeferredItem<CitizenBowItem>> BOWS = new EnumMap<>(BowType.class);
    static {
        for (BowType type : BowType.values()) {
            BOWS.put(type, ITEMS.register(type.id(), () -> new CitizenBowItem(type,
                new Item.Properties().durability(type.durability()).rarity(type.rarity()))));
        }
    }

    // ---- Menus ----
    public static final DeferredHolder<MenuType<?>, MenuType<MenuiserieMenu>> MENUISERIE_MENU =
        MENUS.register("menuiserie", () -> new MenuType<>(MenuiserieMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<KeyMachineMenu>> KEY_MACHINE_MENU =
        MENUS.register("key_machine", () -> new MenuType<>(KeyMachineMenu::new, FeatureFlags.DEFAULT_FLAGS));

    // ---- Onglet créatif ----
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("menuiserie",
        () -> CreativeModeTab.builder()
            .title(Component.literal("Citizen Menuiserie"))
            .icon(() -> new ItemStack(KEYS.get(KeyStyle.GOLD).get()))
            .displayItems((params, output) -> {
                output.accept(MENUISERIE_TABLE_ITEM.get());
                output.accept(KEY_MACHINE_ITEM.get());
                for (KeyStyle s : KeyStyle.values()) output.accept(BLANK_KEYS.get(s).get());
                for (KeyStyle s : KeyStyle.values()) output.accept(KEYS.get(s).get());
                for (DoorType t : DoorType.values()) output.accept(DOOR_ITEMS.get(t).get());
                for (BowType b : BowType.values()) output.accept(BOWS.get(b).get());
            })
            .build());

    public static KeyItem keyItem(KeyStyle style) { return KEYS.get(style).get(); }
    public static BlankKeyItem blankKeyItem(KeyStyle style) { return BLANK_KEYS.get(style).get(); }
    public static KeyedDoorItem doorItem(DoorType type) { return DOOR_ITEMS.get(type).get(); }

    static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        DATA_COMPONENTS.register(modBus);
        TABS.register(modBus);
    }
}
