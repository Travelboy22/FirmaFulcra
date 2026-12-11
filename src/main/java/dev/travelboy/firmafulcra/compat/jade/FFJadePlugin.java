package dev.travelboy.firmafulcra.compat.jade;

import net.dries007.tfc.util.Support;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.block.ArchBlock;
import dev.travelboy.firmafulcra.block.FormworkBlock;
import dev.travelboy.firmafulcra.block.FormworkBlockEntity;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;
import dev.travelboy.firmafulcra.kind.KindStats;

/**
 * Optional Jade integration (loaded by Jade only when Jade is installed): looking at a support shows its kind,
 * the area it supports (from TFC's support data), its span and post height, and the time left on curing formwork.
 */
@WailaPlugin
public class FFJadePlugin implements IWailaPlugin {
    private static final ResourceLocation UID = FirmaFulcra.id("support");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(FormworkData.INSTANCE, FormworkBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(SupportInfo.INSTANCE, Block.class);
    }

    enum SupportInfo implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            Block block = accessor.getBlock();
            Kind kind = block instanceof ArchBlock ? Kind.MASONRY_ARCH : block instanceof KindPart p ? p.kind() : null;
            if (kind == null && !(block instanceof FormworkBlock)) return;
            if (block instanceof FormworkBlock) kind = Kind.ROMAN_CONCRETE;
            KindStats stats = kind.stats();
            tooltip.add(kind.displayName().copy().withStyle(ChatFormatting.GOLD));
            Support s = Support.get(accessor.getBlockState());
            if (s != null) {
                tooltip.add(Component.translatable("firmafulcra.tooltip.reach", s.getSupportUp(), s.getSupportDown(), s.getSupportHorizontal()));
            }
            if (stats.span() > 0 && !(block instanceof dev.travelboy.firmafulcra.block.ColumnBlock) && !(block instanceof dev.travelboy.firmafulcra.block.CapitalBlock)) {
                tooltip.add(stats.spanWithShoes() > stats.span()
                    ? Component.translatable("firmafulcra.tooltip.span_shoes", stats.span(), stats.spanWithShoes())
                    : Component.translatable("firmafulcra.tooltip.span", stats.span()));
            }
            if (stats.postHeight() > 0 && kind != Kind.MASONRY_ARCH) {
                tooltip.add(Component.translatable("firmafulcra.tooltip.post_height", stats.postHeight()));
            }
            CompoundTag data = accessor.getServerData();
            if (block instanceof FormworkBlock && data.contains("ticksLeft")) {
                long left = data.getLong("ticksLeft");
                tooltip.add(left < 0 ? Component.translatable("firmafulcra.jade.formwork_empty", data.getInt("amount"), FormworkBlockEntity.CAPACITY)
                    : Component.translatable("firmafulcra.jade.curing", Math.max(1, (left + 1199) / 1200)));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    enum FormworkData implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof FormworkBlockEntity be) {
                data.putLong("ticksLeft", be.ticksLeft());
                data.putInt("amount", be.tank().getFluidAmount());
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
