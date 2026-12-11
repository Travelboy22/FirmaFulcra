package dev.travelboy.firmafulcra.gametest;

import java.util.Map;
import java.util.Set;

import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.Support;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.block.ArchBlock;
import dev.travelboy.firmafulcra.block.FormworkBlock;
import dev.travelboy.firmafulcra.block.FormworkBlockEntity;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindStats;
import dev.travelboy.firmafulcra.kind.KindStatsManager;
import dev.travelboy.firmafulcra.registry.FFBlocks;
import dev.travelboy.firmafulcra.registry.FFFluids;
import dev.travelboy.firmafulcra.registry.FFItems;

/**
 * Dev-only tests (not in the mod jar), one per support kind: build it with the real items as a survival player,
 * check the span limit is enforced, then ask TFC's own {@link Support} which rock is supported. Positions inside
 * the reach from {@code data/firmafulcra/tfc/support} must be supported; the next block out must be one TFC's
 * collapse check would treat as unsupported. Run with {@code gradlew runGameTestServer}.
 *
 * <p>Layout: the "floor" template is 32 x 16 x 32 of air; each test lays a stone floor at y=1 itself.
 */
@GameTestHolder(FirmaFulcra.MOD_ID)
@PrefixGameTestTemplate(false)
public class SupportGameTests {
    private static final String T = "floor";

    // ---------- helpers ----------

    private static void floor(GameTestHelper h) {
        for (int x = 0; x < 32; x++) for (int z = 0; z < 32; z++) h.setBlock(x, 1, z, Blocks.STONE);
    }

    /** Uses {@code item} (count {@code count}) as a survival player clicking {@code face} of the block at {@code rel}. */
    private static InteractionResult use(GameTestHelper h, Item item, int count, BlockPos rel, Direction face) {
        Player player = h.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item, count));
        BlockPos abs = h.absolutePos(rel);
        Vec3 hit = Vec3.atCenterOf(abs).relative(face, 0.5);
        return item.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, abs, false)));
    }

    private static boolean supported(GameTestHelper h, int x, int y, int z) {
        return Support.isSupported(h.getLevel(), h.absolutePos(new BlockPos(x, y, z)));
    }

    /** True if TFC's collapse search (the same call {@code CollapseRecipe} makes) sees the position as unsupported. */
    private static boolean unsupportedForCollapse(GameTestHelper h, int x, int y, int z) {
        BlockPos p = h.absolutePos(new BlockPos(x, y, z));
        Set<BlockPos> loose = Support.findUnsupportedPositions(h.getLevel(), p.offset(-1, -1, -1), p.offset(1, 1, 1));
        return loose.contains(p);
    }

    private static void check(GameTestHelper h, boolean ok, String what) {
        if (!ok) h.fail(what);
    }

    private static Block block(GameTestHelper h, int x, int y, int z) {
        return h.getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    // ---------- tests ----------

    @GameTest(template = T)
    public static void supportRangeCacheGrows(GameTestHelper h) {
        Support.SupportRange r = Support.getSupportCheckRange();
        check(h, r.horizontal() >= 8 && r.up() >= 4 && r.down() >= 3,
            "TFC's support search range should cover the steel truss (8 around, 3 down) and capital (4 up), got " + r);
        h.succeed();
    }

    @GameTest(template = T)
    public static void timberFrame(GameTestHelper h) {
        floor(h);
        Item frame = FFItems.TIMBER_FRAMES.get(Wood.OAK).get();
        // posts stack to 4 from one click
        check(h, use(h, frame, 16, new BlockPos(4, 1, 10), Direction.UP).consumesAction(), "post placement");
        for (int y = 2; y <= 5; y++) check(h, block(h, 4, y, 10) == FFBlocks.FRAME_POSTS.get(Wood.OAK).get(), "post at y=" + y);
        check(h, block(h, 4, 6, 10) == Blocks.AIR, "posts stop at height 4");
        use(h, frame, 16, new BlockPos(10, 1, 10), Direction.UP);   // gap of 5 between x=4 and x=10
        use(h, frame, 16, new BlockPos(17, 1, 10), Direction.UP);   // gap of 6 between x=10 and x=17
        check(h, use(h, frame, 16, new BlockPos(10, 5, 10), Direction.EAST) == InteractionResult.FAIL, "a 6 gap must be refused");
        check(h, block(h, 12, 5, 10) == Blocks.AIR, "refused span places nothing");
        check(h, use(h, frame, 4, new BlockPos(4, 5, 10), Direction.EAST) == InteractionResult.FAIL, "4 items cannot fill a 5 span");
        check(h, use(h, frame, 5, new BlockPos(4, 5, 10), Direction.EAST).consumesAction(), "a 5 gap with 5 items works");
        for (int x = 5; x <= 9; x++) check(h, block(h, x, 5, 10) == FFBlocks.FRAME_BEAMS.get(Wood.OAK).get(), "beam at x=" + x);

        // beam reach 2 up / 2 down / 5 around: beam x 5..9, y 5, z 10
        check(h, supported(h, 9 + 5, 7, 10 + 5), "corner of the frame's reach is supported");
        check(h, supported(h, 5 - 5, 3, 10), "low far end is supported");
        check(h, !supported(h, 9 + 6, 7, 10), "one past the reach is not supported");
        check(h, unsupportedForCollapse(h, 9 + 6, 7, 10), "TFC's collapse search sees it as loose");
        check(h, !unsupportedForCollapse(h, 9 + 5, 7, 10), "TFC's collapse search sees the inside as held");

        // breaking a post brings the span down
        h.getLevel().destroyBlock(h.absolutePos(new BlockPos(4, 2, 10)), true);
        h.succeedWhen(() -> {
            h.assertBlockNotPresent(FFBlocks.FRAME_BEAMS.get(Wood.OAK).get(), new BlockPos(7, 5, 10));
            h.assertBlockNotPresent(FFBlocks.FRAME_POSTS.get(Wood.OAK).get(), new BlockPos(4, 5, 10));
        });
    }

    @GameTest(template = T)
    public static void masonryArchAndColumn(GameTestHelper h) {
        floor(h);
        Item drum = FFItems.COLUMNS.get(Rock.GRANITE).get();
        // columns: drums stack one at a time, at most 8
        for (int y = 1; y <= 8; y++) use(h, drum, 1, new BlockPos(3, y, 10), Direction.UP);
        check(h, use(h, drum, 1, new BlockPos(3, 9, 10), Direction.UP) == InteractionResult.FAIL, "a 9th drum must be refused");
        check(h, use(h, FFItems.CAPITALS.get(Rock.GRANITE).get(), 1, new BlockPos(3, 9, 10), Direction.UP).consumesAction(), "capital");
        // capital at y=10 reaches 4 up and 3 around
        check(h, block(h, 3, 10, 10) == FFBlocks.CAPITALS.get(Rock.GRANITE).get(), "capital placed at y=10");
        check(h, supported(h, 6, 14, 10), "capital supports 4 up and 3 across");
        check(h, !supported(h, 7, 14, 10), "capital does not reach 4 across");
        check(h, !supported(h, 3, 15, 10), "capital does not reach 5 up");

        // arch piers: 3 drums at x=12 and x=20 (gap 7), and x=29 (gap 8)
        for (int x : new int[] {12, 20, 29}) for (int y = 1; y <= 3; y++) use(h, drum, 1, new BlockPos(x, y, 20), Direction.UP);
        Item stones = FFItems.ARCH_STONES.get(Rock.GRANITE).get();
        check(h, use(h, stones, 16, new BlockPos(20, 4, 20), Direction.EAST) == InteractionResult.FAIL, "an 8 gap arch must be refused");
        check(h, use(h, stones, 16, new BlockPos(12, 4, 20), Direction.EAST).consumesAction(), "a 7 gap arch works");
        BlockState crown = h.getBlockState(new BlockPos(16, 4, 20));
        check(h, crown.getBlock() == FFBlocks.ARCHES.get(Rock.GRANITE).get() && crown.getValue(ArchBlock.DEPTH) == 0, "thin crown");
        check(h, h.getBlockState(new BlockPos(13, 4, 20)).getValue(ArchBlock.DEPTH) == 3, "full springer next to the pier");
        // arch reach 3 up, 2 down, 5 around (stones x 13..19, y 4)
        check(h, supported(h, 19 + 5, 7, 25) && !supported(h, 19 + 6, 7, 20) && !supported(h, 16, 8, 20 + 6), "arch reach");

        // a pier taller than 5 refuses an arch
        for (int y = 1; y <= 6; y++) use(h, drum, 1, new BlockPos(3, y, 26), Direction.UP);
        for (int y = 1; y <= 6; y++) use(h, drum, 1, new BlockPos(8, y, 26), Direction.UP);
        check(h, use(h, stones, 16, new BlockPos(3, 7, 26), Direction.EAST) == InteractionResult.FAIL, "6 high pier must be refused");

        // knocking out the crown brings the arch down as falling bricks
        h.getLevel().removeBlock(h.absolutePos(new BlockPos(16, 4, 20)), false);
        h.succeedWhen(() -> {
            h.assertBlockNotPresent(FFBlocks.ARCHES.get(Rock.GRANITE).get(), new BlockPos(13, 4, 20));
            h.assertBlockNotPresent(FFBlocks.ARCHES.get(Rock.GRANITE).get(), new BlockPos(19, 4, 20));
        });
    }

    @GameTest(template = T)
    public static void wroughtIronGirder(GameTestHelper h) {
        floor(h);
        Item girder = FFItems.WROUGHT_IRON_GIRDER.get();
        use(h, girder, 16, new BlockPos(2, 1, 10), Direction.UP);
        use(h, girder, 16, new BlockPos(12, 1, 10), Direction.UP);   // gap 9
        use(h, girder, 16, new BlockPos(23, 1, 10), Direction.UP);   // gap 10
        check(h, block(h, 2, 5, 10) == FFBlocks.WROUGHT_IRON_POST.get() && block(h, 2, 6, 10) == Blocks.AIR, "iron posts stop at 4");
        check(h, use(h, girder, 16, new BlockPos(12, 5, 10), Direction.EAST) == InteractionResult.FAIL, "a 10 gap must be refused");
        check(h, use(h, girder, 16, new BlockPos(2, 5, 10), Direction.EAST).consumesAction(), "a 9 gap works");
        // girder x 3..11, y 5: reach 2/2/6
        check(h, supported(h, 11 + 6, 7, 16) && !supported(h, 11 + 7, 7, 10) && !supported(h, 6, 8, 10), "girder reach");
        h.succeed();
    }

    @GameTest(template = T)
    public static void steelTruss(GameTestHelper h) {
        floor(h);
        Item truss = FFItems.STEEL_TRUSS.get();
        use(h, truss, 16, new BlockPos(1, 1, 15), Direction.UP);
        use(h, truss, 16, new BlockPos(15, 1, 15), Direction.UP);    // gap 13
        check(h, block(h, 1, 7, 15) == FFBlocks.STEEL_POST.get() && block(h, 1, 8, 15) == Blocks.AIR, "steel posts stop at 6");
        check(h, use(h, truss, 16, new BlockPos(1, 7, 15), Direction.EAST) == InteractionResult.FAIL, "13 without shoes must be refused");
        Item shoe = FFItems.STEEL_TRUSS_SHOE.get();
        check(h, use(h, shoe, 1, new BlockPos(1, 7, 15), Direction.UP).consumesAction(), "shoe 1");
        check(h, use(h, shoe, 1, new BlockPos(15, 7, 15), Direction.UP).consumesAction(), "shoe 2");
        check(h, use(h, truss, 16, new BlockPos(1, 8, 15), Direction.EAST).consumesAction(), "13 with shoes works");
        // truss x 2..14, y 8: reach 3/3/8, a 29 wide hall
        check(h, supported(h, 14 + 8, 11, 15 + 8) && supported(h, 2 - 2, 5, 15) && !supported(h, 14 + 9, 8, 15)
            && !supported(h, 8, 12, 15), "truss reach");
        h.succeed();
    }

    @GameTest(template = T, timeoutTicks = 200)
    public static void romanConcreteVault(GameTestHelper h) {
        floor(h);
        Map<Kind, KindStats> original = new java.util.HashMap<>(KindStatsManager.all());
        Map<Kind, KindStats> fast = new java.util.HashMap<>(original);
        fast.put(Kind.ROMAN_CONCRETE, new KindStats(0, 0, 0, 40));
        KindStatsManager.set(fast);

        BlockPos rel = new BlockPos(16, 6, 16);
        h.setBlock(rel, FFBlocks.FORMWORK.get());
        FormworkBlockEntity be = (FormworkBlockEntity) h.getBlockEntity(rel);
        int part = be.tank().fill(new FluidStack(FFFluids.ROMAN_CONCRETE.get(), 375), IFluidHandler.FluidAction.EXECUTE);
        check(h, part == 375 && h.getBlockState(rel).getValue(FormworkBlock.LEVEL) == 3, "375 mB shows the mould 3/8 full");
        int filled = part + be.tank().fill(new FluidStack(FFFluids.ROMAN_CONCRETE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        check(h, filled == 1000 && h.getBlockState(rel).getValue(FormworkBlock.LEVEL) == 8, "a full mould shows level 8");
        check(h, be.tank().fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 100), IFluidHandler.FluidAction.SIMULATE) == 0,
            "formwork refuses other fluids");
        h.succeedWhen(() -> {
            h.assertBlockPresent(FFBlocks.ROMAN_CONCRETE_VAULT.get(), rel);
            h.assertItemEntityPresent(FFBlocks.FORMWORK.get().asItem(), rel, 3.0);
            // vault reach 4 up, 2 down, 6 around
            if (!supported(h, 22, 10, 22)) throw new net.minecraft.gametest.framework.GameTestAssertException("vault holds 4 up, 6 across");
            if (supported(h, 23, 10, 16)) throw new net.minecraft.gametest.framework.GameTestAssertException("vault reaches 7 across");
            if (supported(h, 16, 11, 16)) throw new net.minecraft.gametest.framework.GameTestAssertException("vault reaches 5 up");
            KindStatsManager.set(original);
        });
    }

    /** Addon woods (ArborFirmaCraft, Beneath): frames exist only when the addon is loaded, and hold like TFC woods. */
    @GameTest(template = T)
    public static void addonWoodFrames(GameTestHelper h) {
        floor(h);
        boolean afc = net.minecraftforge.fml.ModList.get().isLoaded("afc");
        boolean beneath = net.minecraftforge.fml.ModList.get().isLoaded("beneath");
        check(h, FFItems.COMPAT_TIMBER_FRAMES.containsKey("baobab") == afc, "baobab frame registered only with ArborFirmaCraft");
        check(h, FFItems.COMPAT_TIMBER_FRAMES.containsKey("crimson") == beneath, "crimson frame registered only with Beneath");
        int z = 4;
        for (String wood : FFItems.COMPAT_TIMBER_FRAMES.keySet()) {
            if (!wood.equals("baobab") && !wood.equals("crimson")) continue;
            Item frame = FFItems.COMPAT_TIMBER_FRAMES.get(wood).get();
            use(h, frame, 16, new BlockPos(4, 1, z), Direction.UP);
            use(h, frame, 16, new BlockPos(10, 1, z), Direction.UP);
            check(h, use(h, frame, 16, new BlockPos(4, 5, z), Direction.EAST).consumesAction(), wood + " span of 5");
            check(h, supported(h, 14, 7, z) && !supported(h, 15, 7, z), wood + " frame reach 5 around");
            BlockState beam = h.getBlockState(new BlockPos(7, 5, z));
            boolean burns = beam.isFlammable(h.getLevel(), h.absolutePos(new BlockPos(7, 5, z)), Direction.UP);
            check(h, burns == wood.equals("baobab"), wood + (wood.equals("baobab") ? " should burn" : " is Nether wood and should not burn"));
            z += 14;
        }
        h.succeed();
    }

    @GameTest(template = T)
    public static void rubbleSupport(GameTestHelper h) {
        floor(h);
        Item rubble = FFItems.RUBBLE_SUPPORTS.get(Rock.GRANITE).get();
        check(h, use(h, rubble, 16, new BlockPos(4, 1, 10), Direction.UP).consumesAction(), "rubble post");
        check(h, block(h, 4, 4, 10) == FFBlocks.RUBBLE_POSTS.get(Rock.GRANITE).get() && block(h, 4, 5, 10) == Blocks.AIR,
            "rubble posts stop at 3, like TFC's");
        use(h, rubble, 16, new BlockPos(10, 1, 10), Direction.UP);   // gap 5
        use(h, rubble, 16, new BlockPos(17, 1, 10), Direction.UP);   // gap 6
        check(h, use(h, rubble, 16, new BlockPos(10, 4, 10), Direction.EAST) == InteractionResult.FAIL, "a 6 gap must be refused");
        check(h, use(h, rubble, 16, new BlockPos(4, 4, 10), Direction.EAST).consumesAction(), "a 5 gap works");
        // beam x 5..9, y 4: reach 2 up, 2 down, 4 around
        check(h, supported(h, 9 + 4, 6, 10 + 4) && !supported(h, 9 + 5, 6, 10) && !supported(h, 7, 7, 10), "rubble reach 2/2/4");
        BlockPos beam = h.absolutePos(new BlockPos(7, 4, 10));
        check(h, !h.getLevel().getBlockState(beam).isFlammable(h.getLevel(), beam, Direction.UP), "stone does not burn");
        check(h, h.getLevel().getRecipeManager().byKey(FirmaFulcra.id("crafting/rock/rubble_support/granite")).isPresent(),
            "rubble support recipe loaded");
        h.succeed();
    }

    /**
     * A custom support from {@code config/firmafulcra/supports/}: run-gametest's config holds {@code fftest:iron_brace}
     * (span type, posts 5, span 7, reach 3 up, 1 down, 6 around, metal). Passes trivially if that file is absent.
     */
    @GameTest(template = T)
    public static void customSupportFromConfig(GameTestHelper h) {
        var reg = dev.travelboy.firmafulcra.custom.CustomSupports.registered().stream()
            .filter(r -> r.def().id.toString().equals("fftest:iron_brace")).findFirst();
        if (reg.isEmpty()) {
            h.succeed();
            return;
        }
        floor(h);
        Item item = reg.get().item().get();
        check(h, use(h, item, 32, new BlockPos(2, 1, 10), Direction.UP).consumesAction(), "custom post");
        check(h, h.getBlockState(new BlockPos(2, 6, 10)).getBlock() == reg.get().main().get()
            && h.getBlockState(new BlockPos(2, 7, 10)).isAir(), "custom posts stop at 5");
        use(h, item, 32, new BlockPos(10, 1, 10), Direction.UP);   // gap 7
        use(h, item, 32, new BlockPos(19, 1, 10), Direction.UP);   // gap 8
        check(h, use(h, item, 32, new BlockPos(10, 6, 10), Direction.EAST) == InteractionResult.FAIL, "a gap of 8 must be refused");
        check(h, use(h, item, 32, new BlockPos(2, 6, 10), Direction.EAST).consumesAction(), "a gap of 7 works");
        check(h, h.getBlockState(new BlockPos(6, 6, 10)).getBlock() == reg.get().second().get(), "custom beam placed");
        // beam x 3..9, y 6: reach 3 up, 1 down, 6 around
        check(h, supported(h, 9 + 6, 9, 16), "custom reach: 3 up, 6 around");
        check(h, !supported(h, 9 + 7, 9, 10), "custom reach stops at 6 around");
        check(h, !supported(h, 6, 10, 10), "custom reach stops at 3 up");
        check(h, supported(h, 6, 5, 10) && !supported(h, 6, 4, 13), "custom reach: 1 down");
        h.succeed();
    }
    private static java.util.Optional<dev.travelboy.firmafulcra.custom.CustomSupports.Registered> custom(String id) {
        return dev.travelboy.firmafulcra.custom.CustomSupports.registered().stream()
            .filter(r -> r.def().id.toString().equals(id)).findFirst();
    }

    /**
     * A custom column from run-gametest's config: {@code fftest:test_column}, drums stack to 6, capital reach 5 up,
     * 1 down, 2 around. Custom drums also carry TFC arches. Passes trivially if the file is absent.
     */
    @GameTest(template = T)
    public static void customColumnFromConfig(GameTestHelper h) {
        var reg = custom("fftest:test_column");
        if (reg.isEmpty()) {
            h.succeed();
            return;
        }
        floor(h);
        Item drum = reg.get().item().get();
        Item capital = reg.get().secondItem().get();
        for (int y = 1; y <= 6; y++) check(h, use(h, drum, 1, new BlockPos(3, y, 4), Direction.UP).consumesAction(), "drum " + y);
        check(h, use(h, drum, 1, new BlockPos(3, 7, 4), Direction.UP) == InteractionResult.FAIL, "a 7th drum must be refused");
        check(h, use(h, capital, 1, new BlockPos(3, 7, 4), Direction.UP).consumesAction(), "custom capital");
        check(h, h.getBlockState(new BlockPos(3, 8, 4)).getBlock() == reg.get().second().get(), "capital at y=8");
        check(h, supported(h, 5, 13, 6), "custom capital holds 5 up, 2 around");
        check(h, !supported(h, 6, 13, 4), "custom capital stops at 2 around");
        check(h, !supported(h, 3, 14, 4), "custom capital stops at 5 up");

        // custom drums as arch piers (gap 7, 3 high)
        for (int x : new int[] {12, 20}) for (int y = 1; y <= 3; y++) use(h, drum, 1, new BlockPos(x, y, 20), Direction.UP);
        check(h, use(h, FFItems.ARCH_STONES.get(Rock.GRANITE).get(), 16, new BlockPos(12, 4, 20), Direction.EAST).consumesAction(),
            "arch on custom piers");
        check(h, block(h, 16, 4, 20) == FFBlocks.ARCHES.get(Rock.GRANITE).get(), "arch crown on custom piers");
        h.succeed();
    }

    /** Breaking a custom post brings its beam down, like the built-in supports. */
    @GameTest(template = T)
    public static void customSupportCollapses(GameTestHelper h) {
        var reg = custom("fftest:iron_brace");
        if (reg.isEmpty()) {
            h.succeed();
            return;
        }
        floor(h);
        Item item = reg.get().item().get();
        use(h, item, 32, new BlockPos(2, 1, 20), Direction.UP);
        use(h, item, 32, new BlockPos(8, 1, 20), Direction.UP);
        check(h, use(h, item, 32, new BlockPos(2, 6, 20), Direction.EAST).consumesAction(), "custom span");
        Block beam = reg.get().second().get();
        check(h, block(h, 5, 6, 20) == beam, "custom beam placed");
        h.getLevel().destroyBlock(h.absolutePos(new BlockPos(2, 2, 20)), true);
        h.succeedWhen(() -> h.assertBlockNotPresent(beam, new BlockPos(5, 6, 20)));
    }

    /** Every block of the mod (and of the test's custom supports) has a loot table that drops something. */
    @GameTest(template = T)
    public static void everyBlockDrops(GameTestHelper h) {
        java.util.List<String> missing = new java.util.ArrayList<>();
        int checked = 0;
        for (Block b : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b);
            if (!id.getNamespace().equals(FirmaFulcra.MOD_ID) && !id.getNamespace().equals("fftest")) continue;
            // the vault drops nothing on purpose (it is cured stone, not an item); the fluid block is a fluid
            if (b == FFBlocks.ROMAN_CONCRETE_VAULT.get() || b instanceof net.minecraft.world.level.block.LiquidBlock) continue;
            checked++;
            BlockPos abs = h.absolutePos(new BlockPos(1, 2, 1));
            var drops = Block.getDrops(b.defaultBlockState(), h.getLevel(), abs, null);
            if (drops.isEmpty()) missing.add(id.toString());
        }
        check(h, checked > 100, "only " + checked + " blocks checked");
        check(h, missing.isEmpty(), "blocks that drop nothing: " + missing);
        h.succeed();
    }

    /** Every item of the mod is the result of at least one loaded recipe. */
    @GameTest(template = T)
    public static void everyItemHasRecipe(GameTestHelper h) {
        var access = h.getLevel().registryAccess();
        Set<Item> made = new java.util.HashSet<>();
        for (var recipe : h.getLevel().getRecipeManager().getRecipes()) {
            try {
                ItemStack out = recipe.getResultItem(access);
                if (!out.isEmpty()) made.add(out.getItem());
            } catch (RuntimeException ignored) {
                // some modded recipes have no fixed result
            }
        }
        java.util.List<String> missing = new java.util.ArrayList<>();
        for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(FirmaFulcra.MOD_ID)) continue;
            if (item instanceof net.minecraft.world.item.BucketItem) continue;   // filled from a barrel, not crafted
            if (item == FFBlocks.ROMAN_CONCRETE_VAULT.get().asItem()) continue;   // cured from formwork, not crafted
            if (!made.contains(item)) missing.add(id.toString());
        }
        check(h, missing.isEmpty(), "items with no recipe: " + missing);
        h.succeed();
    }

    // ---------- server config options (own batch: they change global settings) ----------

    /** fixSupportDirection: on, a capital (4 up, 2 down) holds 4 up; off, TFC's swapped reading holds only 2 up. */
    @GameTest(template = T, batch = "config")
    public static void configFixSupportDirection(GameTestHelper h) {
        floor(h);
        for (int y = 1; y <= 3; y++) use(h, FFItems.COLUMNS.get(Rock.GRANITE).get(), 1, new BlockPos(5, y, 5), Direction.UP);
        check(h, use(h, FFItems.CAPITALS.get(Rock.GRANITE).get(), 1, new BlockPos(5, 4, 5), Direction.UP).consumesAction(), "capital");
        check(h, block(h, 5, 5, 5) == FFBlocks.CAPITALS.get(Rock.GRANITE).get(), "capital at y=5");
        var opt = dev.travelboy.firmafulcra.FFConfig.SERVER.fixSupportDirection;
        boolean was = opt.get();
        try {
            opt.set(true);
            check(h, supported(h, 5, 9, 5), "fix on: capital holds 4 up");
            opt.set(false);
            check(h, !supported(h, 5, 9, 5), "fix off: TFC's reading holds only 2 up");
            check(h, supported(h, 5, 7, 5), "fix off: 2 up still held");
        } finally {
            opt.set(was);
        }
        h.succeed();
    }

    /** archFallsWhenOpen false: an opened arch breaks into items instead of falling bricks. */
    @GameTest(template = T, batch = "config")
    public static void configArchBreaksWhenOpen(GameTestHelper h) {
        floor(h);
        var opt = dev.travelboy.firmafulcra.FFConfig.SERVER.archFallsWhenOpen;
        boolean was = opt.get();
        opt.set(false);
        Item drum = FFItems.COLUMNS.get(Rock.GRANITE).get();
        for (int x : new int[] {4, 12}) for (int y = 1; y <= 3; y++) use(h, drum, 1, new BlockPos(x, y, 10), Direction.UP);
        check(h, use(h, FFItems.ARCH_STONES.get(Rock.GRANITE).get(), 16, new BlockPos(4, 4, 10), Direction.EAST).consumesAction(), "arch");
        h.getLevel().removeBlock(h.absolutePos(new BlockPos(8, 4, 10)), false);
        h.succeedWhen(() -> {
            h.assertBlockNotPresent(FFBlocks.ARCHES.get(Rock.GRANITE).get(), new BlockPos(5, 4, 10));
            h.assertEntityNotPresent(net.minecraft.world.entity.EntityType.FALLING_BLOCK);
            h.assertItemEntityPresent(FFItems.ARCH_STONES.get(Rock.GRANITE).get(), new BlockPos(8, 4, 10), 8.0);
            opt.set(was);
        });
    }

    /** returnFormwork false: the formwork is used up when the vault cures (true, the default, is checked in romanConcreteVault). */
    @GameTest(template = T, batch = "config", timeoutTicks = 200)
    public static void configReturnFormwork(GameTestHelper h) {
        floor(h);
        Map<Kind, KindStats> original = new java.util.HashMap<>(KindStatsManager.all());
        Map<Kind, KindStats> fast = new java.util.HashMap<>(original);
        fast.put(Kind.ROMAN_CONCRETE, new KindStats(0, 0, 0, 40));
        KindStatsManager.set(fast);
        var opt = dev.travelboy.firmafulcra.FFConfig.SERVER.returnFormwork;
        boolean was = opt.get();
        opt.set(false);
        BlockPos keep = new BlockPos(6, 6, 6);
        for (BlockPos rel : new BlockPos[] {keep}) {
            h.setBlock(rel, FFBlocks.FORMWORK.get());
            ((FormworkBlockEntity) h.getBlockEntity(rel)).tank().fill(new FluidStack(FFFluids.ROMAN_CONCRETE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        }
        h.succeedWhen(() -> {
            h.assertBlockPresent(FFBlocks.ROMAN_CONCRETE_VAULT.get(), keep);
            h.assertItemEntityCountIs(FFBlocks.FORMWORK.get().asItem(), keep.below(), 2.0, 0);
            KindStatsManager.set(original);
            opt.set(was);
        });
    }

    /** The rubble recipe keeps the chisel (one point of wear) and uses up the rocks and mortar. */
    @GameTest(template = T)
    public static void rubbleRecipeKeepsChisel(GameTestHelper h) {
        ItemStack rock = new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("tfc:rock/loose/granite")));
        ItemStack chisel = new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("tfc:metal/chisel/copper")));
        ItemStack mortar = new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("tfc:mortar")));
        var menu = new net.minecraft.world.inventory.AbstractContainerMenu(null, -1) {
            @Override public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
            @Override public boolean stillValid(Player p) { return true; }
        };
        var input = new net.minecraft.world.inventory.TransientCraftingContainer(menu, 3, 2);
        ItemStack[] grid = {rock, chisel, rock.copy(), mortar, rock.copy(), mortar.copy()};
        for (int i = 0; i < grid.length; i++) input.setItem(i, grid[i]);
        var found = h.getLevel().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, h.getLevel());
        check(h, found.isPresent(), "rubble recipe matches rock, chisel, rock / mortar, rock, mortar");
        ItemStack out = found.get().assemble(input, h.getLevel().registryAccess());
        check(h, out.getItem() == FFItems.RUBBLE_SUPPORTS.get(Rock.GRANITE).get() && out.getCount() == 8, "makes 8 granite rubble supports");
        var left = found.get().getRemainingItems(input);
        check(h, left.get(1).getItem() == chisel.getItem() && left.get(1).getDamageValue() == 1, "chisel stays, worn by 1: " + left.get(1));
        check(h, left.get(0).isEmpty() && left.get(3).isEmpty(), "rocks and mortar are used up");
        h.succeed();
    }
}
