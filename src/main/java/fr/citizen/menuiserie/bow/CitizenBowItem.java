package fr.citizen.menuiserie.bow;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

import java.util.List;

/** Arc de la menuiserie : meme fonctionnement qu'un arc vanilla, avec ses propres reglages. */
public class CitizenBowItem extends BowItem {
    private final BowType type;

    public CitizenBowItem(BowType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public BowType type() { return type; }

    /** Puissance de 0 a 1 selon le temps de bandage propre a cet arc. */
    public float power(int chargeTicks) {
        float t = chargeTicks / (float) type.drawTicks();
        t = (t * t + t * 2.0F) / 3.0F;
        return Math.min(t, 1.0F);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return;
        ItemStack ammo = player.getProjectile(stack);
        if (ammo.isEmpty()) return;
        int charge = this.getUseDuration(stack, entity) - timeLeft;
        charge = EventHooks.onArrowLoose(stack, level, player, charge, true);
        if (charge < 0) return;
        float f = power(charge);
        if (f < 0.1F) return;
        List<ItemStack> projectiles = draw(stack, ammo, player);
        if (level instanceof ServerLevel server && !projectiles.isEmpty()) {
            this.shoot(server, player, player.getUsedItemHand(), stack, projectiles,
                    f * 3.0F * type.velocity(), type.inaccuracy(), f == 1.0F, null);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS,
                1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + f * 0.5F);
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        Projectile p = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        if (p instanceof AbstractArrow arrow) arrow.setBaseDamage(arrow.getBaseDamage() * type.damage());
        return p;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Dégâts : x" + fmt(type.damage()) + "  ·  Portée : x" + fmt(type.velocity())).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Bandage : " + fmt(type.drawTicks() / 20.0F) + " s  ·  Précision : " + precision()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Façonné par la Menuiserie").withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.ITALIC));
    }

    private String precision() {
        float i = type.inaccuracy();
        return i <= 0.5F ? "excellente" : i <= 0.9F ? "bonne" : i <= 1.0F ? "normale" : "faible";
    }

    private static String fmt(float v) {
        String s = String.format(java.util.Locale.ROOT, "%.2f", v);
        while (s.endsWith("0")) s = s.substring(0, s.length() - 1);
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }
}
