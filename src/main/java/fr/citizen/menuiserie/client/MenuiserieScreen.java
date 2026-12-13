package fr.citizen.menuiserie.client;

import fr.citizen.menuiserie.DoorType;
import fr.citizen.menuiserie.KeyStyle;
import fr.citizen.menuiserie.ModRegistry;
import fr.citizen.menuiserie.menu.ExtraCrafts;
import fr.citizen.menuiserie.menu.InventoryHelper;
import fr.citizen.menuiserie.menu.MenuiserieMenu;
import fr.citizen.menuiserie.network.CraftDoorPayload;
import fr.citizen.menuiserie.network.CraftExtraPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MenuiserieScreen extends AbstractContainerScreen<MenuiserieMenu> {
    private static final int BTN_W = 96;
    private static final int BTN_H = 18;

    private DoorType selectedDoor = DoorType.OAK;
    private KeyStyle selectedKey = KeyStyle.IRON;
    private final List<Button> doorButtons = new ArrayList<>();
    private final List<Button> keyButtons = new ArrayList<>();
    private EditBox nameBox;
    private Button craftButton;
    private Button citihubButton;
    private Button pilleurButton;
    /** Création spéciale sélectionnée (ex. « citihub »), ou null pour une porte. */
    private String extra;

    public MenuiserieScreen(MenuiserieMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 236;
        this.imageHeight = 210;
    }

    @Override
    protected void init() {
        super.init();
        doorButtons.clear();
        keyButtons.clear();

        DoorType[] doors = DoorType.values();
        for (int i = 0; i < doors.length; i++) {
            DoorType type = doors[i];
            Button b = Button.builder(Component.literal(type.displayName()), btn -> { selectedDoor = type; extra = null; })
                .bounds(leftPos + 12, topPos + 36 + i * 20, BTN_W, BTN_H).build();
            doorButtons.add(addRenderableWidget(b));
        }

        KeyStyle[] keys = KeyStyle.values();
        for (int i = 0; i < keys.length; i++) {
            KeyStyle style = keys[i];
            Button b = Button.builder(Component.literal("Clé en " + style.displayName().toLowerCase()),
                    btn -> selectedKey = style)
                .bounds(leftPos + 128, topPos + 36 + i * 20, BTN_W, BTN_H).build();
            keyButtons.add(addRenderableWidget(b));
        }

        nameBox = new EditBox(font, leftPos + 13, topPos + 184, 120, 16, Component.literal("Nom de la serrure"));
        nameBox.setMaxLength(32);
        nameBox.setHint(Component.literal("Nom gravé (ex : Boutique)"));
        addRenderableWidget(nameBox);

        if (ExtraCrafts.result(ExtraCrafts.CITIHUB) != null) {
            citihubButton = addRenderableWidget(Button.builder(Component.literal("Citihub ▸"),
                    btn -> extra = ExtraCrafts.CITIHUB)
                .bounds(leftPos + imageWidth - 72, topPos + 4, 64, 14).build());
        }
        if (ExtraCrafts.result(ExtraCrafts.PILLEUR) != null) {
            pilleurButton = addRenderableWidget(Button.builder(Component.literal("Pilleur ▸"),
                    btn -> extra = ExtraCrafts.PILLEUR)
                .bounds(leftPos + 8, topPos + 4, 58, 14).build());
        }

        craftButton = addRenderableWidget(Button.builder(Component.literal("Fabriquer"), btn -> craft())
            .bounds(leftPos + 142, topPos + 183, 82, 18).build());
    }

    private void craft() {
        if (extra != null) {
            PacketDistributor.sendToServer(new CraftExtraPayload(extra));
            return;
        }
        PacketDistributor.sendToServer(new CraftDoorPayload(selectedDoor.ordinal(), selectedKey.ordinal(),
            nameBox.getValue()));
    }

    private Map<Item, Integer> cost() {
        if (extra != null) return ExtraCrafts.cost(extra);
        return MenuiserieMenu.totalCost(selectedDoor, selectedKey);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        for (Button k : keyButtons) k.visible = extra == null;
        nameBox.visible = extra == null;
        if (minecraft != null && minecraft.player != null) {
            craftButton.active = minecraft.player.isCreative() || InventoryHelper.hasAll(minecraft.player, cost());
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        CitizenStyle.frame(g, leftPos, topPos, imageWidth, imageHeight);
        CitizenStyle.parchment(g, leftPos + 12, topPos + 150, imageWidth - 24, 26);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, (imageWidth - font.width(title)) / 2, 7, CitizenStyle.GOLD_LIGHT, false);
        g.drawString(font, "Modèle de porte", 12, 25, CitizenStyle.GOLD, false);
        if (extra == null) {
            g.drawString(font, "Style de clé", 128, 25, CitizenStyle.GOLD, false);
            g.drawString(font, "porte + clé", 166, 124, CitizenStyle.PARCHMENT_DARK, false);
        } else if (ExtraCrafts.PILLEUR.equals(extra)) {
            g.drawString(font, "Citizen Pilleur", 128, 25, CitizenStyle.GOLD, false);
            g.drawString(font, "À poser à côté du", 128, 40, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "Citihub d'une autre", 128, 51, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "guilde : corrompt", 128, 66, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "sa protection.", 128, 77, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "Pilleur", 148, 124, CitizenStyle.PARCHMENT_DARK, false);
        } else {
            g.drawString(font, "Citihub de guilde", 128, 25, CitizenStyle.GOLD, false);
            g.drawString(font, "Cœur de la base", 128, 40, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "de votre guilde.", 128, 51, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "Posé par le chef", 128, 66, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "ou un officier.", 128, 77, CitizenStyle.PARCHMENT_DARK, false);
            g.drawString(font, "Citihub", 148, 124, CitizenStyle.PARCHMENT_DARK, false);
        }
        g.drawString(font, "Vous obtiendrez :", 128, 106, CitizenStyle.GOLD, false);
        g.drawString(font, "Matériaux", 12, 140, CitizenStyle.GOLD, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);

        // Sélections actuelles
        if (extra == null) {
            Button d = doorButtons.get(selectedDoor.ordinal());
            CitizenStyle.selected(g, d.getX(), d.getY(), d.getWidth(), d.getHeight());
            Button k = keyButtons.get(selectedKey.ordinal());
            CitizenStyle.selected(g, k.getX(), k.getY(), k.getWidth(), k.getHeight());
        } else {
            Button sel = ExtraCrafts.PILLEUR.equals(extra) ? pilleurButton : citihubButton;
            if (sel != null) CitizenStyle.selected(g, sel.getX(), sel.getY(), sel.getWidth(), sel.getHeight());
        }

        // Matériaux requis, sur le parchemin
        int x = leftPos + 18;
        int y = topPos + 155;
        List<Map.Entry<Item, Integer>> entries = new ArrayList<>(cost().entrySet());
        for (Map.Entry<Item, Integer> e : entries) {
            ItemStack icon = new ItemStack(e.getKey());
            int have = minecraft.player == null ? 0 : InventoryHelper.count(minecraft.player, e.getKey());
            g.renderItem(icon, x, y);
            String txt = have + "/" + e.getValue();
            int color = have >= e.getValue() ? CitizenStyle.OK : CitizenStyle.MISSING;
            g.drawString(font, txt, x + 18, y + 4, color, false);
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                g.renderTooltip(font, icon, mouseX, mouseY);
            }
            x += 18 + font.width(txt) + 10;
        }

        // Aperçu de ce qui sera obtenu
        int px = leftPos + 128;
        if (extra != null) {
            Item r = ExtraCrafts.result(extra);
            if (r != null) g.renderItem(new ItemStack(r), px, topPos + 120);
        } else {
            g.renderItem(new ItemStack(ModRegistry.doorItem(selectedDoor)), px, topPos + 120);
            g.renderItem(new ItemStack(ModRegistry.keyItem(selectedKey)), px + 18, topPos + 120);
        }

        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { // Échap
            onClose();
            return true;
        }
        if (nameBox.isFocused()) {
            return nameBox.keyPressed(keyCode, scanCode, modifiers) || nameBox.canConsumeInput();
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
