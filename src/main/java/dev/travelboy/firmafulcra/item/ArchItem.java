package dev.travelboy.firmafulcra.item;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

import dev.travelboy.firmafulcra.block.ArchBlock;
import dev.travelboy.firmafulcra.block.CapitalBlock;
import dev.travelboy.firmafulcra.block.ColumnBlock;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindStats;

/**
 * Arch stones of one rock. Used on the side of a pier (a column drum or capital), they build a whole arch to
 * the next pier in line, at most the arch's span away. Each pier may be at most the arch's {@code post_height}
 * drums tall (counted down from the block the arch springs from). One item per arch stone.
 */
public class ArchItem extends Item {
    private final Supplier<? extends ArchBlock> arch;

    public ArchItem(Supplier<? extends ArchBlock> arch, Properties properties) {
        super(properties);
        this.arch = arch;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        BlockState clicked = ctx.getLevel().getBlockState(ctx.getClickedPos());
        if (!ctx.getClickedFace().getAxis().isHorizontal() || !ArchBlock.isPier(clicked)) {
            return SpanBuilder.refuse(ctx.getPlayer(), Component.translatable("firmafulcra.msg.arch_needs_pier"));
        }
        KindStats stats = Kind.MASONRY_ARCH.stats();
        int maxPier = Math.max(1, stats.postHeight());
        if (pierHeight(ctx, ctx.getClickedPos()) > maxPier) {
            return SpanBuilder.refuse(ctx.getPlayer(), Component.translatable("firmafulcra.msg.pier_too_tall", maxPier));
        }
        Component tooTall = Component.translatable("firmafulcra.msg.pier_too_tall", maxPier);
        return SpanBuilder.build(ctx, Kind.MASONRY_ARCH, ArchBlock::isPier,
            (a, b) -> stats.span(), stats.span(),
            (i, n, dir, existing) -> arch.get().defaultBlockState()
                .setValue(ArchBlock.AXIS, dir.getAxis()).setValue(ArchBlock.DEPTH, ArchBlock.depthFor(i, n)),
            getDescription(), null,
            far -> pierHeight(ctx, far) > maxPier ? tooTall : null);
    }

    private static int pierHeight(UseOnContext ctx, net.minecraft.core.BlockPos top) {
        BlockState s = ctx.getLevel().getBlockState(top);
        net.minecraft.core.BlockPos start = s.getBlock() instanceof CapitalBlock ? top.below() : top;
        return ColumnBlock.stackHeight(ctx.getLevel(), start) + (s.getBlock() instanceof CapitalBlock ? 1 : 0);
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> lines, TooltipFlag flag) {
        SupportTooltips.add(lines, Kind.MASONRY_ARCH.stats(), arch.get(), false, true);
        lines.add(Component.translatable("firmafulcra.tooltip.pier_height", Kind.MASONRY_ARCH.stats().postHeight())
            .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
