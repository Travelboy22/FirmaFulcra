package dev.travelboy.firmafulcra.compat.kubejs;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import dev.travelboy.firmafulcra.api.SupportSpanEvent;

/**
 * {@code FirmaFulcraEvents.span(e => ...)}: a span (beam, arch, girder, truss or a custom support) is about to be
 * filled. {@code e.cancel()} refuses it; {@code e.setMessage('...')} sets what the player is told.
 * <pre>{@code
 * FirmaFulcraEvents.span(e => {
 *   if (e.kind == 'steel_truss' && e.gap > 11) { e.setMessage('Not yet'); e.cancel() }
 * })
 * }</pre>
 */
public class SpanKubeEvent implements KubeEvent {
    private final SupportSpanEvent event;

    public SpanKubeEvent(SupportSpanEvent event) {
        this.event = event;
    }

    /** The kind id: {@code timber_frame}, {@code steel_truss}, ... or {@code mypack:bamboo_support} for custom ones. */
    public String getKind() {
        return event.getKind().id();
    }

    public int getGap() {
        return event.getGap();
    }

    public int getMaxSpan() {
        return event.getMaxSpan();
    }

    public Player getPlayer() {
        return event.getPlayer();
    }

    public Level getLevel() {
        return event.getLevel();
    }

    public BlockPos getFrom() {
        return event.getFrom();
    }

    public BlockPos getTo() {
        return event.getTo();
    }

    public void setMessage(String message) {
        event.setMessage(message);
    }
}
