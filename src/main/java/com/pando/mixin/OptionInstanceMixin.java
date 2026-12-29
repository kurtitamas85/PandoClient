package com.pando.mixin;

import com.pando.config.PandoConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OptionInstance.class)
public class OptionInstanceMixin<T> {
    @SuppressWarnings("unchecked")
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void pando$fullbright(CallbackInfoReturnable<T> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null
                && (Object) this == mc.options.gamma()
                && PandoConfig.get().fullbrightEnabled) {
            cir.setReturnValue((T) Double.valueOf(PandoConfig.get().fullbrightGamma));
        }
    }
}
