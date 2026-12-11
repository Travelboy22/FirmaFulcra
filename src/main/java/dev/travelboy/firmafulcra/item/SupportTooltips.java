package dev.travelboy.firmafulcra.item;

import java.util.List;

import net.dries007.tfc.util.Support;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import dev.travelboy.firmafulcra.FFConfig;
import dev.travelboy.firmafulcra.kind.KindStats;

/**
 * Shared tooltip lines: the post height and span from the kind's data, and the supported area read live from
 * TFC's support data (which TFC syncs to clients), so a datapack change shows up after {@code /reload}.
 */
public final class SupportTooltips {
    private SupportTooltips() {}

    public static void add(List<Component> lines, KindStats stats, Block supportBlock, boolean posts, boolean spans) {
        if (!FFConfig.CLIENT.showTooltips.get()) return;
        if (posts && stats.postHeight() > 0) {
            lines.add(Component.translatable("firmafulcra.tooltip.post_height", stats.postHeight()).withStyle(ChatFormatting.GRAY));
        }
        if (spans && stats.span() > 0) {
            if (stats.spanWithShoes() > stats.span()) {
                lines.add(Component.translatable("firmafulcra.tooltip.span_shoes", stats.span(), stats.spanWithShoes()).withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(Component.translatable("firmafulcra.tooltip.span", stats.span()).withStyle(ChatFormatting.GRAY));
            }
        }
        addReach(lines, supportBlock);
    }

    public static void addReach(List<Component> lines, Block supportBlock) {
        if (supportBlock == null) return;
        Support s = Support.get(supportBlock.defaultBlockState());
        if (s != null) {
            lines.add(Component.translatable("firmafulcra.tooltip.reach", s.getSupportUp(), s.getSupportDown(), s.getSupportHorizontal())
                .withStyle(ChatFormatting.GRAY));
        }
    }
}
