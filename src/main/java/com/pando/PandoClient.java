package com.pando;

import com.mojang.blaze3d.platform.InputConstants;
import com.pando.config.PandoConfig;
import com.pando.module.ModuleManager;
import com.pando.ui.PandoMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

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

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pando.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.pando"
        ));

        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pando.zoom",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.pando"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            // Open Floating Liquid Glass Menu with Right Shift
            while (openMenuKey.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new PandoMenuScreen());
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
