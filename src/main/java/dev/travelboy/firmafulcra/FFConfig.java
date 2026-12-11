package dev.travelboy.firmafulcra;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Config. Reach, post heights, spans and cure time are data, not config (see the README): reach in
 * {@code data/firmafulcra/tfc/support/*.json}, the rest in {@code data/firmafulcra/firmafulcra/support_kind/*.json}.
 * The options here switch behaviours on and off.
 */
public final class FFConfig {
    public static final Server SERVER;
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        SERVER = new Server(b);
        SERVER_SPEC = b.build();
        ForgeConfigSpec.Builder c = new ForgeConfigSpec.Builder();
        CLIENT = new Client(c);
        CLIENT_SPEC = c.build();
    }

    public static final class Server {
        public final ForgeConfigSpec.BooleanValue fixSupportDirection;
        public final ForgeConfigSpec.BooleanValue archFallsWhenOpen;
        public final ForgeConfigSpec.BooleanValue returnFormwork;

        Server(ForgeConfigSpec.Builder b) {
            fixSupportDirection = b.comment(
                    "Make TFC's Support.isSupported read support_up as the reach above a support and support_down as",
                    "the reach below it, the same way TFC's collapse check on mining already does. TFC 4.2.16 has them",
                    "the wrong way round there, which only shows for supports that reach further up than down",
                    "(capitals, arches, vaults, trusses). Affects random rock collapses, landslides and support",
                    "indicators. Symmetric supports such as TFC's timber beam are unchanged. Default: true")
                .define("fixSupportDirection", true);
            archFallsWhenOpen = b.comment(
                    "An arch with a missing stone or pier falls as blocks of its rock's bricks.",
                    "If false, the loose stones simply break and drop their item. Default: true")
                .define("archFallsWhenOpen", true);
            returnFormwork = b.comment(
                    "When a vault cures, the formwork drops back out as an item so it can be used again. Default: true")
                .define("returnFormwork", true);
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.BooleanValue showTooltips;

        Client(ForgeConfigSpec.Builder b) {
            showTooltips = b.comment("Show post height, span and supported area in item tooltips. Default: true")
                .define("showTooltips", true);
        }
    }

    private FFConfig() {}
}
