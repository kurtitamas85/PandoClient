package com.pando.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.pando.module.CpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "onPress", at = @At("HEAD"), require = 0)
    private void pando$trackCps(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (action == InputConstants.PRESS && minecraft.gui.screen() == null) {
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                CpsTracker.recordLeftClick();
            } else if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
                CpsTracker.recordRightClick();
            }
        }
    }
}
