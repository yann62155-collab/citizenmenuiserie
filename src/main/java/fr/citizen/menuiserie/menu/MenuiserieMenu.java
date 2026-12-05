package fr.citizen.menuiserie.menu;

import fr.citizen.menuiserie.DoorType;
import fr.citizen.menuiserie.KeyStyle;
import fr.citizen.menuiserie.ModRegistry;
import fr.citizen.menuiserie.lock.LockData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.UUID;

/**
 * Menu de l'établi de menuiserie. Pas d'emplacements : le joueur choisit un modèle de porte
 * et un style de clé, les matériaux sont pris dans son inventaire.
 */
public class MenuiserieMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;

    public MenuiserieMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public MenuiserieMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModRegistry.MENUISERIE_MENU.get(), containerId);
        this.access = access;
    }

    /** Coût total : porte + clé fournie avec. */
    public static Map<Item, Integer> totalCost(DoorType door, KeyStyle key) {
        return InventoryHelper.merge(door.cost(), Map.of(key.ingot(), 1));
    }

    /** Côté serveur : fabrique la porte ET sa clé (impossible d'oublier la clé). */
    public void craft(ServerPlayer player, DoorType door, KeyStyle key, String rawName) {
        Map<Item, Integer> cost = totalCost(door, key);
        if (!player.isCreative() && !InventoryHelper.hasAll(player, cost)) {
            player.displayClientMessage(Component.literal("Il vous manque des matériaux.")
                .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!player.isCreative()) InventoryHelper.removeAll(player, cost);

        String name = LockData.sanitize(rawName);
        LockData lock = new LockData(UUID.randomUUID(), name, "");

        ItemStack doorStack = new ItemStack(ModRegistry.doorItem(door));
        doorStack.set(ModRegistry.LOCK_DATA.get(), lock);

        ItemStack keyStack = new ItemStack(ModRegistry.keyItem(key));
        keyStack.set(ModRegistry.LOCK_DATA.get(), lock.withHolder("Propriétaire"));

        InventoryHelper.give(player, doorStack);
        InventoryHelper.give(player, keyStack);

        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT,
            SoundSource.BLOCKS, 1.0F, 1.0F));
        player.displayClientMessage(Component.literal("Porte en " + door.displayName().toLowerCase()
            + " fabriquée avec sa clé (n° " + lock.shortCode() + ").").withStyle(ChatFormatting.GOLD), false);
    }

    /** Côté serveur : fabrique une création spéciale (ex. Citihub de guilde). */
    public void craftExtra(ServerPlayer player, String id) {
        Item result = ExtraCrafts.result(id);
        if (result == null) return;
        Map<Item, Integer> cost = ExtraCrafts.cost(id);
        if (!player.isCreative() && !InventoryHelper.hasAll(player, cost)) {
            player.displayClientMessage(Component.literal("Il vous manque des matériaux.")
                .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!player.isCreative()) InventoryHelper.removeAll(player, cost);
        ItemStack stack = new ItemStack(result);
        InventoryHelper.give(player, stack);
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT,
            SoundSource.BLOCKS, 1.0F, 0.8F));
        player.displayClientMessage(Component.literal("Vous avez fabriqué : ").append(stack.getHoverName())
            .withStyle(ChatFormatting.GOLD), false);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModRegistry.MENUISERIE_TABLE.get());
    }
}
