package com.pando.module;

import com.pando.config.PandoConfig;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<ModuleEntry> MODULES = new ArrayList<>();

    private ModuleManager() {}

    public static void init() {
        MODULES.clear();
        PandoConfig c = PandoConfig.get();

        // FPS & Visuals
        MODULES.add(new ModuleEntry("Fullbright", "Maximalis fenyero sotetben is", ModuleCategory.FPS,
                () -> c.fullbrightEnabled, v -> { c.fullbrightEnabled = v; PandoConfig.save(); },
                "Fenyero", 2.0, 15.0,
                () -> c.fullbrightGamma, v -> { c.fullbrightGamma = (float) v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Zoom (C gomb)", "OptiFine-szeru kozelites", ModuleCategory.FPS,
                () -> c.zoomEnabled, v -> { c.zoomEnabled = v; PandoConfig.save(); },
                "Zoom FOV", 0.12, 0.50,
                () -> c.zoomFovMultiplier, v -> { c.zoomFovMultiplier = (float) v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Minimal Particles", "Kevesebb reszecske a tobb FPS-ert", ModuleCategory.FPS,
                () -> c.minimalParticlesEnabled, v -> { c.minimalParticlesEnabled = v; PandoConfig.save(); },
                "Reszecske %", 0, 100,
                () -> c.particleKeepPercent, v -> { c.particleKeepPercent = (int) Math.round(v); PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("No Hurt Cam", "Nincs kamerarazkodas sebzesnel", ModuleCategory.PVP,
                () -> c.noHurtCamEnabled, v -> { c.noHurtCamEnabled = v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Low Fire", "Alacsonyabb tuz effekt PvP-hez", ModuleCategory.PVP,
                () -> c.lowFireEnabled, v -> { c.lowFireEnabled = v; PandoConfig.save(); },
                "Tuz sullyesztes", 0.0, 0.55,
                () -> c.lowFireOffset, v -> { c.lowFireOffset = (float) v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Toggle Sprint", "Folyamatos futas egy gombnyomasra", ModuleCategory.PVP,
                () -> c.toggleSprintEnabled, v -> { c.toggleSprintEnabled = v; PandoConfig.save(); }));

        // HUD Modules
        MODULES.add(new ModuleEntry("FPS Szamlalo", "Aktualis FPS kijelzese", ModuleCategory.HUD,
                () -> c.fpsEnabled, v -> { c.fpsEnabled = v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("CPS Szamlalo", "Bal / Jobb klikk masodpercenkent", ModuleCategory.HUD,
                () -> c.cpsEnabled, v -> { c.cpsEnabled = v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Keystrokes", "WASD + Space + Egergombok", ModuleCategory.HUD,
                () -> c.keystrokesEnabled, v -> { c.keystrokesEnabled = v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Armor HUD", "Pancel es tartossag kijelzes", ModuleCategory.HUD,
                () -> c.armorHudEnabled, v -> { c.armorHudEnabled = v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Potion HUD", "Aktiv bajitalok es hatralevo ido", ModuleCategory.HUD,
                () -> c.potionHudEnabled, v -> { c.potionHudEnabled = v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Ping & Koordinatak", "Szerver ping + XYZ helyzet", ModuleCategory.HUD,
                () -> c.pingCoordsEnabled, v -> { c.pingCoordsEnabled = v; PandoConfig.save(); }));

        MODULES.add(new ModuleEntry("Pando Vizjel", "Pando Client jelveny a kepernyon", ModuleCategory.HUD,
                () -> c.watermarkEnabled, v -> { c.watermarkEnabled = v; PandoConfig.save(); }));
    }

    public static List<ModuleEntry> getModules(ModuleCategory category) {
        if (category == ModuleCategory.ALL) {
            return MODULES;
        }
        List<ModuleEntry> filtered = new ArrayList<>();
        for (ModuleEntry entry : MODULES) {
            if (entry.category == category) {
                filtered.add(entry);
            }
        }
        return filtered;
    }
}
