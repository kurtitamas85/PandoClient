package com.pando.ui;

import com.pando.config.PandoConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Pure GuiGraphicsExtractor iOS-style Liquid Glass renderer.
 * Uses only standard 2D fills so it never conflicts with Sodium, Lithium, or Iris.
 */
public final class LiquidRenderer {
    private LiquidRenderer() {}

    public static int primaryTextColor() {
        return PandoConfig.get().lightGlassMode ? 0xFF101828 : 0xFFF4F7FF;
    }

    public static int secondaryTextColor() {
        return PandoConfig.get().lightGlassMode ? 0xFF475467 : 0xFFB4C2D9;
    }

    public static int accentColor() {
        return PandoConfig.get().lightGlassMode ? 0xFF0A84FF : 0xFF38BDF8;
    }

    public static void drawLiquidPanel(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius) {
        PandoConfig c = PandoConfig.get();
        drawLiquidPanel(g, x, y, w, h, radius, c.lightGlassMode, c.glassOpacity);
    }

    public static void drawLiquidPanel(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius,
                                       boolean lightMode, float opacity) {
        int r = Math.max(2, Math.min(radius, Math.min(w, h) / 2));

        // 1. Soft ambient drop shadow
        drawRoundedRect(g, x - 2, y + 3, w + 4, h + 2, r + 2, 0x22000000);
        drawRoundedRect(g, x - 1, y + 2, w + 2, h + 1, r + 1, 0x2E000000);

        // 2. Frosted base glass body
        int alpha = Math.max(40, Math.min(235, Math.round(opacity * 215)));
        int baseRgb = lightMode ? 0xEEF4FF : 0x111927;
        int baseColor = (alpha << 24) | baseRgb;
        drawRoundedRect(g, x, y, w, h, r, baseColor);

        // 3. Liquid specular sheen (top 38% translucent white highlight)
        int sheenHeight = Math.max(4, (int) (h * 0.38f));
        int sheenAlpha = lightMode ? 0x48 : 0x1E;
        drawTopRoundedRect(g, x + 1, y + 1, w - 2, sheenHeight, Math.max(1, r - 1), (sheenAlpha << 24) | 0xFFFFFF);

        // 4. Luminous iOS glass rim (top & left brighter, bottom & right softer)
        int topRim = lightMode ? 0xCCFFFFFF : 0x66FFFFFF;
        int bottomRim = lightMode ? 0x55B8D0F0 : 0x2A94A3B8;

        // Top & bottom horizontal borders
        g.fill(x + r, y, x + w - r, y + 1, topRim);
        g.fill(x + r, y + h - 1, x + w - r, y + h, bottomRim);

        // Left & right vertical borders
        g.fill(x, y + r, x + 1, y + h - r, topRim);
        g.fill(x + w - 1, y + r, x + w, y + h - r, bottomRim);
    }

    public static void drawLiquidCard(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, boolean hovered) {
        boolean light = PandoConfig.get().lightGlassMode;
        int bg;
        if (light) {
            bg = hovered ? 0xAAFFFFFF : 0x78FFFFFF;
        } else {
            bg = hovered ? 0x55FFFFFF : 0x2EFFFFFF;
        }
        drawRoundedRect(g, x, y, w, h, radius, bg);

        int border = light ? (hovered ? 0xEEFFFFFF : 0x99FFFFFF) : (hovered ? 0x66FFFFFF : 0x33FFFFFF);
        g.fill(x + radius, y, x + w - radius, y + 1, border);
        g.fill(x + radius, y + h - 1, x + w - radius, y + h, border);
    }

    public static void drawPillButton(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean active, boolean hovered) {
        int r = h / 2;
        boolean light = PandoConfig.get().lightGlassMode;
        int color;
        if (active) {
            color = accentColor();
        } else if (light) {
            color = hovered ? 0xAAFFFFFF : 0x66FFFFFF;
        } else {
            color = hovered ? 0x48FFFFFF : 0x24FFFFFF;
        }
        drawRoundedRect(g, x, y, w, h, r, color);
        if (active) {
            drawTopRoundedRect(g, x + 2, y + 1, w - 4, Math.max(2, h / 3), Math.max(1, r - 1), 0x44FFFFFF);
        }
    }

    public static void drawIosToggle(GuiGraphicsExtractor g, int x, int y, int w, int h, float anim) {
        int r = h / 2;
        int offColor = PandoConfig.get().lightGlassMode ? 0x88CBD5E1 : 0x55475569;
        int onColor = 0xFF30D158; // iOS Liquid Green
        int trackColor = lerpColor(offColor, onColor, anim);

        drawRoundedRect(g, x, y, w, h, r, trackColor);

        int knobSize = h - 4;
        int knobX = x + 2 + Math.round((w - knobSize - 4) * anim);
        int knobY = y + 2;

        // Subtle knob shadow + crisp white glass knob
        drawRoundedRect(g, knobX, knobY + 1, knobSize, knobSize, knobSize / 2, 0x33000000);
        drawRoundedRect(g, knobX, knobY, knobSize, knobSize, knobSize / 2, 0xFFFFFFFF);
    }

    public static void drawLiquidSlider(GuiGraphicsExtractor g, int x, int y, int w, int h, float norm) {
        float clamped = Math.max(0.0f, Math.min(1.0f, norm));
        int trackH = Math.max(4, h / 2);
        int trackY = y + (h - trackH) / 2;
        int trackColor = PandoConfig.get().lightGlassMode ? 0x6694A3B8 : 0x44CBD5E1;

        drawRoundedRect(g, x, trackY, w, trackH, trackH / 2, trackColor);

        int fillW = Math.max(trackH, Math.round(w * clamped));
        drawRoundedRect(g, x, trackY, fillW, trackH, trackH / 2, accentColor());

        int thumbSize = h;
        int thumbX = x + Math.round((w - thumbSize) * clamped);
        drawRoundedRect(g, thumbX, y + 1, thumbSize, thumbSize, thumbSize / 2, 0x33000000);
        drawRoundedRect(g, thumbX, y, thumbSize, thumbSize, thumbSize / 2, 0xFFFFFFFF);
    }

    public static void drawRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        // Center body
        g.fill(x, y + r, x + w, y + h - r, color);
        // Rounded top & bottom scanlines
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int dx = (int) Math.floor(r - Math.sqrt(Math.max(0.0, r * r - dy * dy)));
            g.fill(x + dx, y + i, x + w - dx, y + i + 1, color);
            g.fill(x + dx, y + h - 1 - i, x + w - dx, y + h - i, color);
        }
    }

    public static void drawTopRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w / 2, h)));
        if (r < h) {
            g.fill(x, y + r, x + w, y + h, color);
        }
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int dx = (int) Math.floor(r - Math.sqrt(Math.max(0.0, r * r - dy * dy)));
            g.fill(x + dx, y + i, x + w - dx, y + i + 1, color);
        }
    }

    private static int lerpColor(int a, int b, float t) {
        float c = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >>> 16) & 0xFF, ag = (a >>> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >>> 16) & 0xFF, bg = (b >>> 8) & 0xFF, bb = b & 0xFF;
        int oa = Math.round(aa + (ba - aa) * c);
        int or = Math.round(ar + (br - ar) * c);
        int og = Math.round(ag + (bg - ag) * c);
        int ob = Math.round(ab + (bb - ab) * c);
        return (oa << 24) | (or << 16) | (og << 8) | ob;
    }
}
