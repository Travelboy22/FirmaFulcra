package dev.travelboy.firmafulcra.client;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.registry.FFFluids;

/** Client-only setup: the Roman concrete fluid's textures. Block render types are set in the model JSONs. */
@EventBusSubscriber(modid = FirmaFulcra.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FFClient {
    private static final ResourceLocation STILL = FirmaFulcra.id("block/roman_concrete_still");
    private static final ResourceLocation FLOW = FirmaFulcra.id("block/roman_concrete_flow");

    @SubscribeEvent
    static void clientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return STILL;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOW;
            }
        }, FFFluids.ROMAN_CONCRETE_TYPE.get());
    }

    private FFClient() {}
}
