package com.pando.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pando.PandoClient;
import com.pando.config.PandoConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void pando$noHurtCam(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
        if (PandoConfig.get().noHurtCamEnabled) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void pando$smoothZoom(Camera camera, float partialTicks, boolean useFOVSetting, CallbackInfoReturnable<Float> cir) {
        float mult = PandoClient.getSmoothedZoomMultiplier();
        if (mult < 0.999f) {
            cir.setReturnValue(cir.getReturnValue() * mult);
        }
    }
}
