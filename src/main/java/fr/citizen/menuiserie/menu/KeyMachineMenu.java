package fr.citizen.menuiserie.menu;

import fr.citizen.menuiserie.KeyStyle;
import fr.citizen.menuiserie.ModRegistry;
import fr.citizen.menuiserie.item.BlankKeyItem;
import fr.citizen.menuiserie.item.KeyItem;
import fr.citizen.menuiserie.lock.LockData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Machine à clés.
 * Emplacement 0 : clé à copier (rendue intacte).
 * Emplacement 1 : clé vierge (pour dupliquer) ou lingot de fer/cuivre/or (pour forger 2 clés vierges).
 */
public class KeyMachineMenu extends AbstractContainerMenu {
    public static final int ACTION_DUPLICATE = 0;
    public static final int ACTION_FORGE_BLANKS = 1;

    public static final int SLOT_KEY = 0;
    public static final int SLOT_MATERIAL = 1;

    private final ContainerLevelAccess access;
    private final Container machine = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            KeyMachineMenu.this.slotsChanged(this);
        }
    };

    public KeyMachineMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public KeyMachineMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModRegistry.KEY_MACHINE_MENU.get(), containerId);
        this.access = access;

        addSlot(new Slot(machine, SLOT_KEY, 18, 30) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof KeyItem;
            }
        });
        addSlot(new Slot(machine, SLOT_MATERIAL, 18, 64) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isMaterial(stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 104 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 162));
        }
    }

    public static boolean isMaterial(ItemStack stack) {
        return stack.getItem() instanceof BlankKeyItem || KeyStyle.byIngot(stack.getItem()) != null;
    }

    public ItemStack getKeySlot() { return getSlot(SLOT_KEY).getItem(); }
    public ItemStack getMaterialSlot() { return getSlot(SLOT_MATERIAL).getItem(); }

    // ------------------------------------------------------------------ Actions (serveur)

    public void handleAction(ServerPlayer player, int action, String rawHolder) {
        if (action == ACTION_DUPLICATE) duplicate(player, LockData.sanitize(rawHolder));
        else if (action == ACTION_FORGE_BLANKS) forgeBlanks(player);
    }

    private void duplicate(ServerPlayer player, String holder) {
        ItemStack original = machine.getItem(SLOT_KEY);
        ItemStack blank = machine.getItem(SLOT_MATERIAL);
        LockData data = original.get(ModRegistry.LOCK_DATA.get());
        if (!(original.getItem() instanceof KeyItem) || data == null) {
            fail(player, "Placez la clé à copier dans l'emplacement du haut.");
            return;
        }
        if (!(blank.getItem() instanceof BlankKeyItem blankItem)) {
            fail(player, "Placez une clé vierge dans l'emplacement du bas.");
            return;
        }
        KeyStyle style = blankItem.getStyle();
        blank.shrink(1);
        machine.setChanged();

        ItemStack copy = new ItemStack(ModRegistry.keyItem(style));
        copy.set(ModRegistry.LOCK_DATA.get(), data.withHolder(holder.isEmpty() ? "Double" : holder));
        InventoryHelper.give(player, copy);

        playSound();
        player.displayClientMessage(Component.literal("Clé dupliquée" + (holder.isEmpty() ? "" : " pour " + holder)
            + " (n° " + data.shortCode() + ").").withStyle(ChatFormatting.GOLD), true);
    }

    private void forgeBlanks(ServerPlayer player) {
        ItemStack material = machine.getItem(SLOT_MATERIAL);
        KeyStyle style = KeyStyle.byIngot(material.getItem());
        if (style == null) {
            fail(player, "Placez un lingot de fer, de cuivre ou d'or dans l'emplacement du bas.");
            return;
        }
        material.shrink(1);
        machine.setChanged();
        InventoryHelper.give(player, new ItemStack(ModRegistry.blankKeyItem(style), 2));
        playSound();
        player.displayClientMessage(Component.literal("2 clés vierges en " + style.displayName().toLowerCase()
            + " forgées.").withStyle(ChatFormatting.GOLD), true);
    }

    private void fail(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.RED), true);
    }

    private void playSound() {
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.GRINDSTONE_USE,
            SoundSource.BLOCKS, 1.0F, 1.2F));
    }

    // ------------------------------------------------------------------ Conteneur

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, 38, true)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof KeyItem) {
            if (!moveItemStackTo(stack, SLOT_KEY, SLOT_KEY + 1, false)) return ItemStack.EMPTY;
        } else if (isMaterial(stack)) {
            if (!moveItemStackTo(stack, SLOT_MATERIAL, SLOT_MATERIAL + 1, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, machine));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModRegistry.KEY_MACHINE.get());
    }
}
