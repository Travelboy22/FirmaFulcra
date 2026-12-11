package dev.travelboy.firmafulcra.mixin;

import net.dries007.tfc.util.Support;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.travelboy.firmafulcra.FFConfig;

/**
 * Why this exists: TFC 4.2.16 has two ways of asking "does this support hold that block", and they disagree
 * when a support reaches further up than down:
 * <ul>
 *   <li>{@code Support.getSupportedArea} (used by the collapse check when you mine) covers {@code support_up}
 *       blocks above the support and {@code support_down} below it, as the field names say.</li>
 *   <li>{@code Support.canSupport} (used by {@code Support.isSupported}: random raw rock collapses, landslides,
 *       and the TFC Support Indicator) compares the offset the other way round, so it applies
 *       {@code support_up} below the support and {@code support_down} above it.</li>
 * </ul>
 * The box both checks search for supports in ({@code getMaximumSupportedAreaAround}) has the same swap: it
 * looks {@code support_down} blocks below the tested block for supports, when a support reaching up sits up to
 * {@code support_up} blocks below it. We search {@code max(up, down)} both ways instead; searching a little
 * more is harmless, because every support found is then checked exactly.
 *
 * <p>TFC's own timber beam is 2 up and 2 down, so nobody noticed. Our capital (4 up, 2 down), arch, vault and
 * steel truss are not symmetric, so we make {@code canSupport} match {@code getSupportedArea}. With symmetric
 * values the result is exactly TFC's, so TFC's own supports are unaffected.
 */
@Mixin(value = Support.class, remap = false)
public abstract class SupportCheckMixin {
    @Inject(method = "canSupport", at = @At("HEAD"), cancellable = true)
    private void firmafulcra$checkLikeSupportedArea(BlockPos supportPos, BlockPos testPos, CallbackInfoReturnable<Boolean> cir) {
        if (!enabled()) return;
        Support self = (Support) (Object) this;
        int dx = testPos.getX() - supportPos.getX();
        int dy = testPos.getY() - supportPos.getY();
        int dz = testPos.getZ() - supportPos.getZ();
        cir.setReturnValue(Math.abs(dx) <= self.getSupportHorizontal() && Math.abs(dz) <= self.getSupportHorizontal()
            && -self.getSupportDown() <= dy && dy <= self.getSupportUp());
    }

    @Inject(method = "getMaximumSupportedAreaAround", at = @At("HEAD"), cancellable = true)
    private static void firmafulcra$searchBothWays(BlockPos minPoint, BlockPos maxPoint, CallbackInfoReturnable<Iterable<BlockPos>> cir) {
        if (!enabled()) return;
        Support.SupportRange r = Support.getSupportCheckRange();
        int v = Math.max(r.up(), r.down());
        cir.setReturnValue(BlockPos.betweenClosed(minPoint.offset(-r.horizontal(), -v, -r.horizontal()),
            maxPoint.offset(r.horizontal(), v, r.horizontal())));
    }

    private static boolean enabled() {
        try {
            return !FFConfig.SERVER_SPEC.isLoaded() || FFConfig.SERVER.fixSupportDirection.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }
}
