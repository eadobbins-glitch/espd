package util.mixin;

import util.Utility;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

@Mixin(KeyboardInput.class)
public class InputMixin extends ClientInput {
    @Inject(method = "tick", at = @At("TAIL"))
    private void holdStill(CallbackInfo ci) {
        if (!Utility.freecam) return;
        keyPresses = Input.EMPTY;
        moveVector = Vec2.ZERO;
    }
}
