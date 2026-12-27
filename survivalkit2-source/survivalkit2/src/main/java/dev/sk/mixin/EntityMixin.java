package dev.sk.mixin;

import dev.sk.SurvivalKit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void sk$turn(double x, double y, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer && SurvivalKit.camera != null) {
            SurvivalKit.camera.turn(x, y);
            ci.cancel();
        }
    }

    /** NoClip: walls and ceilings are passable; the floor only while flying. */
    @Inject(method = "collide", at = @At("HEAD"), cancellable = true)
    private void sk$collide(Vec3 move, CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof LocalPlayer p) || !SurvivalKit.noclipping()) return;
        if (p.getAbilities().flying || move.y >= 0) {
            cir.setReturnValue(move);
            return;
        }
        Vec3 down = Entity.collideBoundingBox(p, new Vec3(0, move.y, 0), p.getBoundingBox(), p.level(), List.of());
        cir.setReturnValue(new Vec3(move.x, down.y, move.z));
    }
}
