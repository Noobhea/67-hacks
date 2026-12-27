package dev.sk.mixin;

import dev.sk.SurvivalKit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PoseMixin {
    /** Do not force crouching/crawling inside walls. Optional: skipped if the method differs. */
    @Inject(method = "canPlayerFitWithinBlocksAndEntitiesWhen", at = @At("HEAD"), cancellable = true, require = 0)
    private void sk$pose(Pose pose, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalPlayer && SurvivalKit.noclipping()) cir.setReturnValue(true);
    }
}
