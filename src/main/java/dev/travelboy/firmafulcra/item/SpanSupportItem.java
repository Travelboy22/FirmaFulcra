package dev.travelboy.firmafulcra.item;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import dev.travelboy.firmafulcra.block.KindBeamBlock;
import dev.travelboy.firmafulcra.block.KindPostBlock;
import dev.travelboy.firmafulcra.block.TrussShoeBlock;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;
import dev.travelboy.firmafulcra.kind.KindStats;

/**
 * The item for timber frames, wrought iron girders and steel trusses, working like TFC's support item:
 * <ul>
 *   <li>Used on top of a block: places a post, and keeps stacking posts upwards up to the kind's
 *       {@code post_height} while the stack lasts (sneak to place just one).</li>
 *   <li>Used on the side of a post (or truss shoe) of the same kind: fills the span to the next post in line
 *       with beam pieces, see {@link SpanBuilder}.</li>
 * </ul>
 */
public class SpanSupportItem extends BlockItem {
    private final Kind kind;
    private final Supplier<? extends KindBeamBlock> beam;

    public SpanSupportItem(KindPostBlock post, Kind kind, Supplier<? extends KindBeamBlock> beam, Properties properties) {
        super(post, properties);
        this.kind = kind;
        this.beam = beam;
    }

    public Kind kind() {
        return kind;
    }

    /** BlockItem names itself after its block (the post); this item has its own name, like TFC's support item. */
    @Override
    public String getDescriptionId() {
        return getOrCreateDescriptionId();
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        BlockState clicked = ctx.getLevel().getBlockState(ctx.getClickedPos());
        if (ctx.getClickedFace().getAxis().isHorizontal() && KindPart.isAnchorOf(clicked, kind)) {
            KindStats stats = kind.stats();
            int longest = Math.max(stats.span(), stats.spanWithShoes());
            Component hint = stats.spanWithShoes() > stats.span()
                ? Component.translatable("firmafulcra.msg.shoes_hint", stats.spanWithShoes()) : null;
            InteractionResult r = SpanBuilder.build(ctx, kind, s -> KindPart.isAnchorOf(s, kind),
                (a, b) -> (stats.spanWithShoes() > 0 && a.getBlock() instanceof TrussShoeBlock && b.getBlock() instanceof TrussShoeBlock)
                    ? stats.spanWithShoes() : stats.span(),
                longest, this::piece, getDescription(), hint, null);
            if (r != InteractionResult.PASS) return r;
        }
        return super.useOn(ctx);
    }

    private BlockState piece(int i, int n, Direction dir, BlockState existing) {
        KindBeamBlock b = beam.get();
        return b.defaultBlockState()
            .setValue(KindBeamBlock.PROPERTY_BY_DIRECTION.get(dir), true)
            .setValue(KindBeamBlock.PROPERTY_BY_DIRECTION.get(dir.getOpposite()), true)
            .setValue(b.getFluidProperty(), b.getFluidProperty().keyForOrEmpty(existing.getFluidState().getType()));
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        int max = Math.max(1, kind.stats().postHeight());
        int below = countPosts(level, pos.below());
        if (below >= max) {
            return SpanBuilder.refuse(ctx.getPlayer(), Component.translatable("firmafulcra.msg.too_tall", kind.displayName(), max));
        }
        ItemStack stack = ctx.getItemInHand();
        InteractionResult result = super.place(ctx);
        Player player = ctx.getPlayer();
        if (!result.consumesAction() || level.isClientSide || player == null || player.isShiftKeyDown()) return result;

        boolean free = player.getAbilities().instabuild;
        int height = below + 1;
        BlockPos.MutableBlockPos p = pos.mutable();
        while (height < max && (free || !stack.isEmpty())) {
            p.move(Direction.UP);
            BlockState at = level.getBlockState(p);
            if (!SpanBuilder.isOpen(at) || !level.getEntities(null, new net.minecraft.world.phys.AABB(p)).isEmpty()) break;
            KindPostBlock post = (KindPostBlock) getBlock();
            level.setBlock(p, post.defaultBlockState().setValue(post.getFluidProperty(),
                post.getFluidProperty().keyForOrEmpty(at.getFluidState().getType())), Block.UPDATE_ALL);
            if (!free) stack.shrink(1);
            height++;
        }
        return result;
    }

    private int countPosts(Level level, BlockPos top) {
        int n = 0;
        BlockPos.MutableBlockPos p = top.mutable();
        while (n < 256 && level.getBlockState(p).getBlock() instanceof KindPostBlock k && k.kind() == kind) {
            n++;
            p.move(Direction.DOWN);
        }
        return n;
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> lines, TooltipFlag flag) {
        SupportTooltips.add(lines, kind.stats(), beam.get(), true, true);
    }
}
