package dev.sk.mixin;

import dev.sk.SurvivalKit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float sk$damage(float amount) {
        if (((ServerPlayer) (Object) this).getUUID().equals(SurvivalKit.host))
            return (float) (amount * SurvivalKit.config.damage);
        return amount;
    }
}
