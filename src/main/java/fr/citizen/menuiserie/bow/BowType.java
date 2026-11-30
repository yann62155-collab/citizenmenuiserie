package fr.citizen.menuiserie.bow;

import net.minecraft.world.item.Rarity;

/** Les arcs de la menuiserie : temps de bandage, degats, vitesse et precision. */
public enum BowType {
    //            id               nom                         bandage  degats  vitesse  dispersion durabilite rarete
    COURT        ("arc_court",     "Arc court du braconnier",  14, 0.85F, 0.95F, 1.2F,  300,  Rarity.COMMON),
    LONG         ("arc_long",      "Arc long en if",           28, 1.30F, 1.15F, 0.8F,  450,  Rarity.COMMON),
    COMPOSITE    ("arc_composite", "Arc composite en corne",   20, 1.20F, 1.05F, 0.9F,  520,  Rarity.UNCOMMON),
    SYLVESTRE    ("arc_sylvestre", "Arc sylvestre",            16, 1.05F, 1.30F, 0.4F,  420,  Rarity.UNCOMMON),
    GUERRE       ("arc_de_guerre", "Arc de guerre renforcé",   26, 1.50F, 1.00F, 1.0F,  780,  Rarity.RARE),
    JADE         ("arc_jade",      "Arc de jade",              18, 1.65F, 1.25F, 0.5F, 1200,  Rarity.EPIC);

    private final String id, displayName;
    private final int drawTicks, durability;
    private final float damage, velocity, inaccuracy;
    private final Rarity rarity;

    BowType(String id, String displayName, int drawTicks, float damage, float velocity, float inaccuracy, int durability, Rarity rarity) {
        this.id = id; this.displayName = displayName; this.drawTicks = drawTicks; this.damage = damage;
        this.velocity = velocity; this.inaccuracy = inaccuracy; this.durability = durability; this.rarity = rarity;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    /** ticks pour bander l'arc a fond (arc vanilla : 20) */
    public int drawTicks() { return drawTicks; }
    /** multiplicateur des degats de la fleche */
    public float damage() { return damage; }
    /** multiplicateur de la vitesse de la fleche (portee) */
    public float velocity() { return velocity; }
    /** dispersion du tir (arc vanilla : 1.0) */
    public float inaccuracy() { return inaccuracy; }
    public int durability() { return durability; }
    public Rarity rarity() { return rarity; }
}
