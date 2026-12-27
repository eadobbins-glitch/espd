package util.mixin;

import util.Utility;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector4f;

@Mixin(Lightmap.class)
public class LightmapMixin {
    @Shadow @Final private GpuTexture texture;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void fullbright(LightmapRenderState state, CallbackInfo ci) {
        if (!Utility.xray) return;
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(texture, new Vector4f(1));
        ci.cancel();
    }
}
