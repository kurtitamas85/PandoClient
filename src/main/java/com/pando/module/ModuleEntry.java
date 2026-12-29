package com.pando.module;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class ModuleEntry {
    public final String name;
    public final String description;
    public final ModuleCategory category;
    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;

    // Optional inline slider
    public final String sliderLabel;
    public final double sliderMin;
    public final double sliderMax;
    private final DoubleSupplier sliderGetter;
    private final DoubleConsumer sliderSetter;

    // Smooth UI animation state (0.0 = off, 1.0 = on)
    public float toggleAnim;

    public ModuleEntry(String name, String description, ModuleCategory category,
                       BooleanSupplier getter, Consumer<Boolean> setter) {
        this(name, description, category, getter, setter, null, 0, 1, null, null);
    }

    public ModuleEntry(String name, String description, ModuleCategory category,
                       BooleanSupplier getter, Consumer<Boolean> setter,
                       String sliderLabel, double sliderMin, double sliderMax,
                       DoubleSupplier sliderGetter, DoubleConsumer sliderSetter) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.getter = getter;
        this.setter = setter;
        this.sliderLabel = sliderLabel;
        this.sliderMin = sliderMin;
        this.sliderMax = sliderMax;
        this.sliderGetter = sliderGetter;
        this.sliderSetter = sliderSetter;
        this.toggleAnim = getter.getAsBoolean() ? 1.0f : 0.0f;
    }

    public boolean isEnabled() {
        return getter.getAsBoolean();
    }

    public void toggle() {
        setter.accept(!isEnabled());
    }

    public boolean hasSlider() {
        return sliderLabel != null && sliderGetter != null && sliderSetter != null;
    }

    public double getSliderValue() {
        return sliderGetter.getAsDouble();
    }

    public void setSliderValue(double value) {
        double clamped = Math.max(sliderMin, Math.min(sliderMax, value));
        sliderSetter.accept(clamped);
    }

    public float getNormalizedSlider() {
        return (float) ((getSliderValue() - sliderMin) / (sliderMax - sliderMin));
    }

    public void setNormalizedSlider(float norm) {
        double clamped = Math.max(0.0, Math.min(1.0, norm));
        setSliderValue(sliderMin + clamped * (sliderMax - sliderMin));
    }
}
