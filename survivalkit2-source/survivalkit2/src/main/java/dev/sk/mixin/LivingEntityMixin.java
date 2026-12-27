package dev.sk.mixin;

import dev.sk.SurvivalKit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    /** Server side: no suffocation and no rubber-banding. The floor is enforced by the client. */
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void sk$noclip(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer p && p.getUUID().equals(SurvivalKit.host)
                && SurvivalKit.config.noclip) p.noPhysics = true;
    }
}
