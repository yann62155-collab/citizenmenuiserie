package fr.citizen.menuiserie.item;

import fr.citizen.menuiserie.KeyStyle;
import fr.citizen.menuiserie.ModRegistry;
import fr.citizen.menuiserie.lock.LockData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Clé taillée : ouvre la porte dont la serrure porte le même identifiant. */
public class KeyItem extends Item {
    private final KeyStyle style;

    public KeyItem(KeyStyle style, Properties properties) {
        super(properties);
        this.style = style;
    }

    public KeyStyle getStyle() { return style; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LockData data = stack.get(ModRegistry.LOCK_DATA.get());
        if (data == null) {
            tooltip.add(Component.literal("Non taillée").withStyle(ChatFormatting.GRAY));
            return;
        }
        String name = data.lockName().isEmpty() ? "Serrure sans nom" : data.lockName();
        tooltip.add(Component.literal("Serrure : " + name).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Gravure n° " + data.shortCode()).withStyle(ChatFormatting.DARK_GRAY));
        if (!data.holder().isEmpty()) {
            tooltip.add(Component.literal("Porteur : " + data.holder()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal("Tenez-la en main pour ouvrir la porte.").withStyle(ChatFormatting.DARK_GRAY));
    }
}
