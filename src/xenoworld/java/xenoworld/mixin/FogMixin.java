package xenoworld.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xenoworld.client.XenoFog;

@Mixin(FogRenderer.class)
public abstract class FogMixin {
    @org.spongepowered.asm.mixin.Shadow private static float fogRed, fogGreen, fogBlue;

    @Inject(method = "setupColor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V"))
    private static void xenoworld$color(Camera camera, float pt, net.minecraft.client.multiplayer.ClientLevel level, int rd, float boss, CallbackInfo ci) {
        float[] c = XenoFog.color(camera, level, pt, fogRed, fogGreen, fogBlue);
        if (c != null) { fogRed = c[0]; fogGreen = c[1]; fogBlue = c[2]; }
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void xenoworld$fog(Camera camera, FogRenderer.FogMode mode, float far, boolean thick, float pt, CallbackInfo ci) {
        XenoFog.apply(camera, mode, far, pt);
    }
}
