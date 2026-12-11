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
 * Column drums and capitals (masonry, or a modpack's custom column). Drums refuse to stack past their kind's
 * {@code post_height}; the tooltip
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
        if (getBlock() instanceof ColumnBlock column) {
            Kind kind = column.kind();
            int max = Math.max(1, kind.stats().postHeight());
            if (ColumnBlock.stackHeight(ctx.getLevel(), ctx.getClickedPos().below()) >= max) {
                return SpanBuilder.refuse(ctx.getPlayer(), Component.translatable("firmafulcra.msg.too_tall", kind.displayName(), max));
            }
        }
        return super.place(ctx);
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> lines, TooltipFlag flag) {
        SupportTooltips.add(lines, ((dev.travelboy.firmafulcra.kind.KindPart) getBlock()).kind().stats(), capital, getBlock() instanceof ColumnBlock, false);
    }
}
