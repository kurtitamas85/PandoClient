package com.pando.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pando.config.PandoConfig;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    @Inject(method = "renderFire", at = @At("HEAD"), require = 0)
    private static void pando$lowFireStart(PoseStack poseStack, CallbackInfo ci) {
        if (PandoConfig.get().lowFireEnabled) {
            poseStack.pushPose();
            poseStack.translate(0.0, -PandoConfig.get().lowFireOffset, 0.0);
        }
    }

    @Inject(method = "renderFire", at = @At("RETURN"), require = 0)
    private static void pando$lowFireEnd(PoseStack poseStack, CallbackInfo ci) {
        if (PandoConfig.get().lowFireEnabled) {
            poseStack.popPose();
        }
    }
}
