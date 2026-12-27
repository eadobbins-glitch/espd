package util.mixin;

import util.Utility;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public class CameraMixin {
    @Shadow private boolean detached;
    @Unique private float partial;

    @Inject(method = "alignWithEntity", at = @At("HEAD"))
    private void start(float partialTicks, CallbackInfo ci) { partial = partialTicks; }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void showBody(float partialTicks, CallbackInfo ci) {
        if (Utility.freecam) detached = true;
    }

    @ModifyArgs(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
    private void position(Args args) {
        if (!Utility.freecam) return;
        var p = Utility.prev.lerp(Utility.pos, partial);
        args.set(0, p.x);
        args.set(1, p.y);
        args.set(2, p.z);
    }

    @ModifyArgs(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private void rotation(Args args) {
        if (!Utility.freecam) return;
        args.set(0, Utility.yaw);
        args.set(1, Utility.pitch);
    }

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
    private boolean noCulling(boolean original) { return original || Utility.freecam; }
}
