package com.pando.module;

public enum ModuleCategory {
    ALL("Mind"),
    FPS("FPS"),
    PVP("PvP"),
    HUD("HUD");

    private final String label;

    ModuleCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
