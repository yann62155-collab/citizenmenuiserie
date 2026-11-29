package fr.citizen.menuiserie.item;

import fr.citizen.menuiserie.ModRegistry;
import fr.citizen.menuiserie.lock.LockData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class KeyedDoorItem extends DoubleHighBlockItem {
    public KeyedDoorItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LockData data = stack.get(ModRegistry.LOCK_DATA.get());
        if (data == null) {
            tooltip.add(Component.literal("Serrure libre : s'ajustera à la première clé utilisée")
                .withStyle(ChatFormatting.GRAY));
            return;
        }
        String name = data.lockName().isEmpty() ? "Serrure sans nom" : data.lockName();
        tooltip.add(Component.literal("Serrure : " + name).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Gravure n° " + data.shortCode()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
