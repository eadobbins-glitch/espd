package util.mixin;

import util.Utility;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.BlockPos;

@Mixin(VisGraph.class)
public class VisGraphMixin {
    @Inject(method = "setOpaque", at = @At("HEAD"), cancellable = true)
    private void xray(BlockPos pos, CallbackInfo ci) {
        if (Utility.xray) ci.cancel();
    }
}
