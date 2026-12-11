package dev.travelboy.firmafulcra;

import java.nio.file.Path;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.PacketDistributor;
import org.slf4j.Logger;

import dev.travelboy.firmafulcra.custom.CustomSupportPack;
import dev.travelboy.firmafulcra.custom.CustomSupports;
import dev.travelboy.firmafulcra.kind.KindStatsManager;
import dev.travelboy.firmafulcra.network.FFNetwork;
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
 * <p>How it fits TFC: the supported area of every block comes from TFC's own {@code tfc/supports} data (see
 * {@code data/firmafulcra/tfc/supports/}), so TFC's collapses and other addons agree with us. Building rules
 * (post height, span, cure time) come from {@code firmafulcra/support_kind} data ({@link KindStatsManager}).
 * {@code mixin.SupportCheckMixin} fixes TFC's up/down mix-up in {@code Support.canSupport}.
 */
@Mod(FirmaFulcra.MOD_ID)
public class FirmaFulcra {
    public static final String MOD_ID = "firmafulcra";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FirmaFulcra() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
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
        FFNetwork.register();

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, FFConfig.SERVER_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, FFConfig.CLIENT_SPEC);

        modBus.addListener(this::addPacks);
        MinecraftForge.EVENT_BUS.addListener(this::addReloadListeners);
        MinecraftForge.EVENT_BUS.addListener(this::syncData);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    /**
     * The generated pack for the modpack's custom supports, and the support data for addon woods: that lives in
     * built-in datapacks ({@code resourcepacks/compat_<mod>}) added only when the addon is installed, because TFC's
     * support loader ignores load conditions and a support file naming unregistered blocks fails to load.
     */
    private void addPacks(AddPackFindersEvent event) {
        Pack custom = CustomSupportPack.create(event.getPackType());
        if (custom != null) event.addRepositorySource(consumer -> consumer.accept(custom));
        if (event.getPackType() != PackType.SERVER_DATA) return;
        for (String mod : new String[] {"afc", "beneath"}) {
            if (!ModList.get().isLoaded(mod)) continue;
            Path root = ModList.get().getModFileById(MOD_ID).getFile().findResource("resourcepacks/compat_" + mod);
            Pack pack = Pack.readMetaAndCreate("firmafulcra_compat_" + mod, Component.literal("Firma Fulcra: " + mod + " woods"), true,
                name -> new PathPackResources(name, root, true), PackType.SERVER_DATA, Pack.Position.TOP, PackSource.BUILT_IN);
            if (pack != null) event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    private void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new KindStatsManager());
    }

    private void syncData(OnDatapackSyncEvent event) {
        KindStatsPayload payload = KindStatsPayload.current();
        if (event.getPlayer() != null) {
            FFNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(event::getPlayer), payload);
        } else {
            FFNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), payload);
        }
    }
}
