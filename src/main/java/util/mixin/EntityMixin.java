package util.mixin;

import util.Utility;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void look(double x, double y, CallbackInfo ci) {
        if (!Utility.freecam || (Object) this != Minecraft.getInstance().player) return;
        Utility.yaw += (float) x * 0.15f;
        Utility.pitch = Math.clamp(Utility.pitch + (float) y * 0.15f, -90f, 90f);
        ci.cancel();
    }
}
