package dev.travelboy.firmafulcra.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.Cancelable;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.firmafulcra.kind.Kind;

/**
 * Posted on {@code MinecraftForge.EVENT_BUS} (server side) just before a span is filled: a timber frame beam, an
 * arch, a wrought iron girder or a steel truss. Cancel it to refuse the span (for example to gate a kind behind
 * a quest or stage); {@link #setMessage} replaces the message shown to the player.
 *
 * <p>KubeJS (server script):
 * <pre>{@code
 * NativeEvents.onEvent('dev.travelboy.firmafulcra.api.SupportSpanEvent', e => {
 *   if (e.getKind().id() == 'steel_truss' && e.getGap() > 11) { e.setCanceled(true); e.setMessage('Not yet!') }
 * })
 * }</pre>
 */
@Cancelable
public class SupportSpanEvent extends Event {
    private final Level level;
    @Nullable private final Player player;
    private final Kind kind;
    private final BlockPos from;
    private final Direction direction;
    private final int gap;
    private final int maxSpan;
    @Nullable private String message;

    public SupportSpanEvent(Level level, @Nullable Player player, Kind kind, BlockPos from, Direction direction, int gap, int maxSpan) {
        this.level = level;
        this.player = player;
        this.kind = kind;
        this.from = from;
        this.direction = direction;
        this.gap = gap;
        this.maxSpan = maxSpan;
    }

    public Level getLevel() { return level; }
    @Nullable public Player getPlayer() { return player; }
    public Kind getKind() { return kind; }
    /** The anchor the span starts from (the block that was clicked). */
    public BlockPos getFrom() { return from; }
    /** The anchor the span ends on. */
    public BlockPos getTo() { return from.relative(direction, gap + 1); }
    public Direction getDirection() { return direction; }
    /** Number of blocks the span fills. */
    public int getGap() { return gap; }
    /** The longest span allowed here (already checked: {@code gap <= maxSpan}). */
    public int getMaxSpan() { return maxSpan; }
    @Nullable public String getMessage() { return message; }
    public void setMessage(@Nullable String message) { this.message = message; }
}
