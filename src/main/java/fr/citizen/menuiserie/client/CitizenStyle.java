package fr.citizen.menuiserie.client;

import net.minecraft.client.gui.GuiGraphics;

/** Identité visuelle Citizen : noir, or ancien, rouge sombre, parchemin. */
public final class CitizenStyle {
    private CitizenStyle() {}

    public static final int BLACK = 0xFF15110D;
    public static final int GOLD = 0xFFB8933F;
    public static final int GOLD_LIGHT = 0xFFE3C27A;
    public static final int DARK_RED = 0xFF6E1A1A;
    public static final int PARCHMENT = 0xFFE6D5AC;
    public static final int PARCHMENT_DARK = 0xFFC9B27E;
    public static final int INK = 0xFF3B2A1A;
    public static final int OK = 0xFF2E6B2E;
    public static final int MISSING = 0xFF9A2020;

    /** Cadre principal : fond noir, double filet or, bandeau rouge sombre pour le titre. */
    public static void frame(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, GOLD);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, BLACK);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, GOLD);
        g.fill(x + 4, y + 4, x + w - 4, y + h - 4, BLACK);
        g.fill(x + 4, y + 4, x + w - 4, y + 18, DARK_RED);
        g.fill(x + 4, y + 18, x + w - 4, y + 19, GOLD);
    }

    /** Panneau parchemin. */
    public static void parchment(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, GOLD);
        g.fill(x, y, x + w, y + h, PARCHMENT);
        g.fill(x, y + h - 2, x + w, y + h, PARCHMENT_DARK);
    }

    /** Fond d'emplacement d'inventaire (18×18 autour de la position de l'item). */
    public static void slot(GuiGraphics g, int itemX, int itemY) {
        g.fill(itemX - 1, itemY - 1, itemX + 17, itemY + 17, GOLD);
        g.fill(itemX, itemY, itemX + 16, itemY + 16, 0xFF2A221A);
    }

    /** Liseré doré autour du choix sélectionné. */
    public static void selected(GuiGraphics g, int x, int y, int w, int h) {
        g.renderOutline(x - 2, y - 2, w + 4, h + 4, GOLD_LIGHT);
        g.renderOutline(x - 1, y - 1, w + 2, h + 2, GOLD);
    }
}
