package dev.travelboy.firmafulcra.item;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** A block item with one line of help text plus the block's reach from TFC's support data, if it has one. */
public class TooltipBlockItem extends BlockItem {
    private final String help;

    public TooltipBlockItem(Block block, String help, Properties properties) {
        super(block, properties);
        this.help = help;
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(help).withStyle(net.minecraft.ChatFormatting.GRAY));
        SupportTooltips.addReach(lines, getBlock());
    }
}
