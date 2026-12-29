package com.pando.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PandoConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pando_client.json");

    private static PandoConfig instance;

    // Liquid Glass UI Appearance
    public boolean lightGlassMode = true;
    public float glassOpacity = 0.76f;

    // FPS & Visuals Modules
    public boolean fpsEnabled = true;
    public boolean fullbrightEnabled = true;
    public boolean zoomEnabled = true;
    public boolean noHurtCamEnabled = true;
    public boolean lowFireEnabled = true;
    public boolean minimalParticlesEnabled = true;

    // PvP HUD & QoL Modules
    public boolean toggleSprintEnabled = true;
    public boolean keystrokesEnabled = true;
    public boolean cpsEnabled = true;
    public boolean armorHudEnabled = true;
    public boolean potionHudEnabled = true;
    public boolean pingCoordsEnabled = true;
    public boolean watermarkEnabled = true;

    // Sliders & Fine-tuning
    public float zoomFovMultiplier = 0.25f;   // 0.10 - 0.50
    public float lowFireOffset = 0.35f;       // 0.00 - 0.60 (how much lower)
    public int particleKeepPercent = 30;      // 0 - 100 %
    public float fullbrightGamma = 15.0f;     // 2.0 - 15.0

    // HUD Element Positions (X, Y)
    public int watermarkX = 10;
    public int watermarkY = 10;

    public int fpsX = 10;
    public int fpsY = 34;

    public int cpsX = 10;
    public int cpsY = 58;

    public int pingCoordsX = 10;
    public int pingCoordsY = 82;

    public int keystrokesX = 10;
    public int keystrokesY = 126;

    public int armorX = 10;
    public int armorY = 235;

    public int potionX = 240;
    public int potionY = 10;

    public static PandoConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                PandoConfig loaded = GSON.fromJson(json, PandoConfig.class);
                if (loaded != null) {
                    instance = loaded;
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        instance = new PandoConfig();
        save();
    }

    public static void save() {
        if (instance == null) return;
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void resetHudPositions() {
        watermarkX = 10;   watermarkY = 10;
        fpsX = 10;         fpsY = 34;
        cpsX = 10;         cpsY = 58;
        pingCoordsX = 10;  pingCoordsY = 82;
        keystrokesX = 10;  keystrokesY = 126;
        armorX = 10;       armorY = 235;
        potionX = 240;     potionY = 10;
        save();
    }
}
