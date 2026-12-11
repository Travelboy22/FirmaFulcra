package dev.travelboy.firmafulcra;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

import dev.travelboy.firmafulcra.custom.CustomSupportPack;
import dev.travelboy.firmafulcra.custom.CustomSupports;
import dev.travelboy.firmafulcra.kind.KindStatsManager;
import dev.travelboy.firmafulcra.network.KindStatsPayload;
import dev.travelboy.firmafulcra.registry.FFBlockEntities;
import dev.travelboy.firmafulcra.registry.FFBlocks;
import dev.travelboy.firmafulcra.registry.FFCreativeTab;
import dev.travelboy.firmafulcra.registry.FFFluids;
import dev.travelboy.firmafulcra.registry.FFItems;

/**
 * Firma Fulcra: TerraFirmaCraft mine supports of other materials (timber frames, masonry arches and columns,
 * wrought iron girders, steel trusses, Roman concrete vaults), each with its own post height and span.
 *
 * <p>How it fits TFC: the supported area of every block comes from TFC's own {@code tfc/support} data (see
 * {@code data/firmafulcra/tfc/support/}), so TFC's collapses and other addons agree with us. Building rules
 * (post height, span, cure time) come from {@code firmafulcra/support_kind} data ({@link KindStatsManager}).
 * {@code mixin.SupportCheckMixin} fixes TFC's up/down mix-up in {@code Support.canSupport}.
 */
@Mod(FirmaFulcra.MOD_ID)
public class FirmaFulcra {
    public static final String MOD_ID = "firmafulcra";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FirmaFulcra(IEventBus modBus, ModContainer container) {
        FFBlocks.BLOCKS.register(modBus);
        FFItems.ITEMS.register(modBus);
        FFFluids.TYPES.register(modBus);
        FFFluids.FLUIDS.register(modBus);
        FFBlockEntities.TYPES.register(modBus);
        FFCreativeTab.TABS.register(modBus);
        // modpack supports: config/firmafulcra/supports/*.json and the KubeJS registerSupports startup event
        CustomSupports.load(modBus);
        // FFFluids registers its liquid block into FFBlocks.BLOCKS from its static initializer
        LOGGER.debug("Fluid block {}", FFFluids.ROMAN_CONCRETE_BLOCK.getId());

        container.registerConfig(ModConfig.Type.SERVER, FFConfig.SERVER_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, FFConfig.CLIENT_SPEC);

        modBus.addListener(this::registerCapabilities);
        modBus.addListener(this::registerPayloads);
        modBus.addListener(this::addCompatPacks);
        NeoForge.EVENT_BUS.addListener(this::addReloadListeners);
        NeoForge.EVENT_BUS.addListener(this::syncData);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Formwork takes concrete from buckets, TFC barrels' outputs, Create pipes and spouts
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FFBlockEntities.FORMWORK.get(), (be, side) -> be.tank());
    }

    /**
     * Support data for addon woods lives in built-in datapacks ({@code resourcepacks/compat_<mod>}) that are only
     * added when the addon is installed: TFC's support loader ignores {@code neoforge:conditions}, and a support
     * file naming blocks that are not registered fails to load.
     */
    private void addCompatPacks(net.neoforged.neoforge.event.AddPackFindersEvent event) {
        // models, names, loot, tags and TFC data of the modpack's custom supports, generated in memory
        net.minecraft.server.packs.repository.Pack custom = CustomSupportPack.create(event.getPackType());
        if (custom != null) event.addRepositorySource(consumer -> consumer.accept(custom));
        if (event.getPackType() != net.minecraft.server.packs.PackType.SERVER_DATA) return;
        for (String mod : new String[] {"afc", "beneath"}) {
            if (!net.neoforged.fml.ModList.get().isLoaded(mod)) continue;
            event.addPackFinders(id("resourcepacks/compat_" + mod), net.minecraft.server.packs.PackType.SERVER_DATA,
                net.minecraft.network.chat.Component.literal("Firma Fulcra: " + mod + " woods"),
                net.minecraft.server.packs.repository.PackSource.BUILT_IN, true,
                net.minecraft.server.packs.repository.Pack.Position.TOP);
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(KindStatsPayload.TYPE, KindStatsPayload.STREAM_CODEC, KindStatsPayload::handle);
    }

    private void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new KindStatsManager());
    }

    private void syncData(OnDatapackSyncEvent event) {
        KindStatsPayload payload = KindStatsPayload.current();
        if (event.getPlayer() != null) {
            PacketDistributor.sendToPlayer(event.getPlayer(), payload);
        } else {
            PacketDistributor.sendToAllPlayers(payload);
        }
    }
}
