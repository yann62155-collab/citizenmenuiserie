package fr.citizen.menuiserie.client;

import fr.citizen.menuiserie.KeyStyle;
import fr.citizen.menuiserie.item.BlankKeyItem;
import fr.citizen.menuiserie.item.KeyItem;
import fr.citizen.menuiserie.menu.KeyMachineMenu;
import fr.citizen.menuiserie.network.KeyMachinePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

public class KeyMachineScreen extends AbstractContainerScreen<KeyMachineMenu> {
    private EditBox holderBox;
    private Button duplicateButton;
    private Button forgeButton;

    public KeyMachineScreen(KeyMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 186;
        this.inventoryLabelY = 93;
    }

    @Override
    protected void init() {
        super.init();
        holderBox = new EditBox(font, leftPos + 52, topPos + 34, 116, 16, Component.literal("Porteur"));
        holderBox.setMaxLength(32);
        holderBox.setHint(Component.literal("Porteur (ex : Paul)"));
        addRenderableWidget(holderBox);

        duplicateButton = addRenderableWidget(Button.builder(Component.literal("Dupliquer la clé"),
                b -> send(KeyMachineMenu.ACTION_DUPLICATE))
            .bounds(leftPos + 52, topPos + 53, 116, 16).build());
        forgeButton = addRenderableWidget(Button.builder(Component.literal("Forger 2 clés vierges"),
                b -> send(KeyMachineMenu.ACTION_FORGE_BLANKS))
            .bounds(leftPos + 52, topPos + 73, 116, 16).build());
    }

    private void send(int action) {
        PacketDistributor.sendToServer(new KeyMachinePayload(action, holderBox.getValue()));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        boolean hasKey = menu.getKeySlot().getItem() instanceof KeyItem;
        boolean hasBlank = menu.getMaterialSlot().getItem() instanceof BlankKeyItem;
        boolean hasIngot = KeyStyle.byIngot(menu.getMaterialSlot().getItem()) != null;
        duplicateButton.active = hasKey && hasBlank;
        forgeButton.active = hasIngot;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        CitizenStyle.frame(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) {
            CitizenStyle.slot(g, leftPos + slot.x, topPos + slot.y);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 7, CitizenStyle.GOLD_LIGHT, false);
        g.drawString(font, "Clé", 18, 20, CitizenStyle.GOLD, false);
        g.drawString(font, "Vierge", 10, 54, CitizenStyle.GOLD, false);
        g.drawString(font, "ou lingot", 6, 83, CitizenStyle.PARCHMENT_DARK, false);
        g.drawString(font, "Nom du porteur", 52, 24, CitizenStyle.GOLD, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, CitizenStyle.GOLD, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            onClose();
            return true;
        }
        if (holderBox.isFocused()) {
            return holderBox.keyPressed(keyCode, scanCode, modifiers) || holderBox.canConsumeInput();
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
