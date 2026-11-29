package fr.citizen.menuiserie.item;

import fr.citizen.menuiserie.KeyStyle;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Clé vierge : forgée à la machine à clés, puis taillée sur le modèle d'une clé existante. */
public class BlankKeyItem extends Item {
    private final KeyStyle style;

    public BlankKeyItem(KeyStyle style, Properties properties) {
        super(properties);
        this.style = style;
    }

    public KeyStyle getStyle() { return style; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("À tailler à la machine à clés").withStyle(ChatFormatting.GRAY));
    }
}
