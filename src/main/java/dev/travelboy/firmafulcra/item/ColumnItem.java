package dev.travelboy.firmafulcra.item;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

import dev.travelboy.firmafulcra.block.ColumnBlock;
import dev.travelboy.firmafulcra.kind.Kind;

/**
 * Column drums and capitals. Drums refuse to stack past the masonry column's {@code post_height}; the tooltip
 * shows the reach of the capital (the part TFC's support data lists).
 */
public class ColumnItem extends BlockItem {
    private final Block capital;

    public ColumnItem(Block block, Block capital, Properties properties) {
        super(block, properties);
        this.capital = capital;
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        if (getBlock() instanceof ColumnBlock) {
            int max = Math.max(1, Kind.MASONRY_COLUMN.stats().postHeight());
            if (ColumnBlock.stackHeight(ctx.getLevel(), ctx.getClickedPos().below()) >= max) {
                return SpanBuilder.refuse(ctx.getPlayer(), Component.translatable("firmafulcra.msg.too_tall", Kind.MASONRY_COLUMN.displayName(), max));
            }
        }
        return super.place(ctx);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        SupportTooltips.add(lines, Kind.MASONRY_COLUMN.stats(), capital, getBlock() instanceof ColumnBlock, false);
    }
}
