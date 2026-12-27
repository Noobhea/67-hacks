package dev.sk.mixin;

import dev.sk.SurvivalKit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    /** Stop vanilla from pushing the player back out of walls. */
    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    private void sk$noPush(double x, double z, CallbackInfo ci) {
        if (SurvivalKit.noclipping()) ci.cancel();
    }
}
