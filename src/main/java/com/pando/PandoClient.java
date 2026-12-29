package com.pando;

import com.mojang.blaze3d.platform.InputConstants;
import com.pando.config.PandoConfig;
import com.pando.module.ModuleManager;
import com.pando.ui.PandoMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class PandoClient implements ClientModInitializer {
    public static final String MOD_ID = "pando";

    public static KeyMapping openMenuKey;
    public static KeyMapping zoomKey;

    private static boolean sprintToggled = true;
    private static boolean wasSprintKeyDown = false;
    private static float currentZoomFactor = 1.0f;

    @Override
    public void onInitializeClient() {
        PandoConfig.load();
        ModuleManager.init();

        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.pando.menu",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                KeyMapping.Category.MISC
        ));

        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.pando.zoom",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_C,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            // Open Floating Liquid Glass Menu with Right Shift
            while (openMenuKey.consumeClick()) {
                if (mc.gui.screen() == null) {
                    mc.gui.setScreen(new PandoMenuScreen());
                }
            }

            // Toggle Sprint logic
            if (mc.player != null && PandoConfig.get().toggleSprintEnabled) {
                boolean sprintDown = mc.options.keySprint.isDown();
                if (sprintDown && !wasSprintKeyDown) {
                    sprintToggled = !sprintToggled;
                }
                wasSprintKeyDown = sprintDown;

                if (sprintToggled && mc.player.input != null && mc.player.zza > 0
                        && !mc.player.isShiftKeyDown() && !mc.player.horizontalCollision) {
                    mc.player.setSprinting(true);
                }
            }
        });
    }

    public static boolean isSprintToggled() {
        return PandoConfig.get().toggleSprintEnabled && sprintToggled;
    }

    public static boolean isZooming() {
        return PandoConfig.get().zoomEnabled && zoomKey != null && zoomKey.isDown();
    }

    public static float getSmoothedZoomMultiplier() {
        float target = isZooming() ? PandoConfig.get().zoomFovMultiplier : 1.0f;
        currentZoomFactor += (target - currentZoomFactor) * 0.22f;
        return currentZoomFactor;
    }
}
