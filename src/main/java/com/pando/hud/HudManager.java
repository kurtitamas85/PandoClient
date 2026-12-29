package com.pando.hud;

import com.pando.PandoClient;
import com.pando.config.PandoConfig;
import com.pando.module.CpsTracker;
import com.pando.ui.LiquidRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class HudManager {
    private HudManager() {}

    public static class HudBox {
        public final String id;
        public final String title;
        public int x, y, width, height;

        public HudBox(String id, String title, int x, int y, int width, int height) {
            this.id = id;
            this.title = title;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    public static void renderAll(GuiGraphicsExtractor g, boolean editorMode) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        PandoConfig c = PandoConfig.get();
        Font font = mc.font;

        if (c.watermarkEnabled) {
            renderWatermark(g, font, c.watermarkX, c.watermarkY);
        }
        if (c.fpsEnabled) {
            renderFps(g, font, mc, c.fpsX, c.fpsY);
        }
        if (c.cpsEnabled) {
            renderCps(g, font, c.cpsX, c.cpsY);
        }
        if (c.pingCoordsEnabled) {
            renderPingCoords(g, font, mc, c.pingCoordsX, c.pingCoordsY);
        }
        if (c.keystrokesEnabled) {
            renderKeystrokes(g, font, mc, c.keystrokesX, c.keystrokesY);
        }
        if (c.armorHudEnabled) {
            renderArmor(g, font, mc, c.armorX, c.armorY, editorMode);
        }
        if (c.potionHudEnabled) {
            renderPotions(g, font, mc, c.potionX, c.potionY, editorMode);
        }
    }

    public static List<HudBox> getActiveBoxes() {
        Minecraft mc = Minecraft.getInstance();
        PandoConfig c = PandoConfig.get();
        Font font = mc.font;
        List<HudBox> boxes = new ArrayList<>();

        if (c.watermarkEnabled) {
            String text = "Pando Client";
            boxes.add(new HudBox("watermark", "Vizjel", c.watermarkX, c.watermarkY, font.width(text) + 16, 18));
        }
        if (c.fpsEnabled) {
            boxes.add(new HudBox("fps", "FPS", c.fpsX, c.fpsY, 68, 18));
        }
        if (c.cpsEnabled) {
            boxes.add(new HudBox("cps", "CPS", c.cpsX, c.cpsY, 82, 18));
        }
        if (c.pingCoordsEnabled) {
            boxes.add(new HudBox("pingCoords", "Ping & XYZ", c.pingCoordsX, c.pingCoordsY, 138, 36));
        }
        if (c.keystrokesEnabled) {
            boxes.add(new HudBox("keystrokes", "Keystrokes", c.keystrokesX, c.keystrokesY, 96, 98));
        }
        if (c.armorHudEnabled) {
            boxes.add(new HudBox("armor", "Armor HUD", c.armorX, c.armorY, 96, 28));
        }
        if (c.potionHudEnabled) {
            boxes.add(new HudBox("potion", "Potion HUD", c.potionX, c.potionY, 118, 44));
        }
        return boxes;
    }

    public static void setPosition(String id, int x, int y) {
        PandoConfig c = PandoConfig.get();
        switch (id) {
            case "watermark" -> { c.watermarkX = x; c.watermarkY = y; }
            case "fps" -> { c.fpsX = x; c.fpsY = y; }
            case "cps" -> { c.cpsX = x; c.cpsY = y; }
            case "pingCoords" -> { c.pingCoordsX = x; c.pingCoordsY = y; }
            case "keystrokes" -> { c.keystrokesX = x; c.keystrokesY = y; }
            case "armor" -> { c.armorX = x; c.armorY = y; }
            case "potion" -> { c.potionX = x; c.potionY = y; }
        }
    }

    private static void renderWatermark(GuiGraphicsExtractor g, Font font, int x, int y) {
        String text = "Pando Client";
        int w = font.width(text) + 16;
        LiquidRenderer.drawLiquidPanel(g, x, y, w, 18, 6);
        g.text(font, text, x + 8, y + 5, LiquidRenderer.primaryTextColor(), false);
    }

    private static void renderFps(GuiGraphicsExtractor g, Font font, Minecraft mc, int x, int y) {
        String text = mc.getFps() + " FPS";
        int w = Math.max(68, font.width(text) + 16);
        LiquidRenderer.drawLiquidPanel(g, x, y, w, 18, 6);
        g.text(font, text, x + 8, y + 5, LiquidRenderer.primaryTextColor(), false);
    }

    private static void renderCps(GuiGraphicsExtractor g, Font font, int x, int y) {
        String text = CpsTracker.getLeftCps() + " | " + CpsTracker.getRightCps() + " CPS";
        int w = Math.max(82, font.width(text) + 16);
        LiquidRenderer.drawLiquidPanel(g, x, y, w, 18, 6);
        g.text(font, text, x + 8, y + 5, LiquidRenderer.primaryTextColor(), false);
    }

    private static void renderPingCoords(GuiGraphicsExtractor g, Font font, Minecraft mc, int x, int y) {
        int px = (int) Math.floor(mc.player.getX());
        int py = (int) Math.floor(mc.player.getY());
        int pz = (int) Math.floor(mc.player.getZ());
        Direction dir = mc.player.getDirection();
        String xyz = "XYZ: " + px + ", " + py + ", " + pz + " (" + dir.getName().substring(0, 1).toUpperCase() + ")";

        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) {
                ping = info.getLatency();
            }
        }
        String sprintTag = PandoClient.isSprintToggled() ? " | Sprint" : "";
        String line2 = "Ping: " + ping + " ms" + sprintTag;

        int w = Math.max(138, Math.max(font.width(xyz), font.width(line2)) + 16);
        LiquidRenderer.drawLiquidPanel(g, x, y, w, 36, 7);
        g.text(font, xyz, x + 8, y + 6, LiquidRenderer.primaryTextColor(), false);
        g.text(font, line2, x + 8, y + 20, LiquidRenderer.secondaryTextColor(), false);
    }

    private static void renderKeystrokes(GuiGraphicsExtractor g, Font font, Minecraft mc, int x, int y) {
        int k = 30;
        int gap = 3;

        drawKeyBox(g, font, x + k + gap, y, k, k, "W", mc.options.keyUp.isDown());
        drawKeyBox(g, font, x, y + k + gap, k, k, "A", mc.options.keyLeft.isDown());
        drawKeyBox(g, font, x + k + gap, y + k + gap, k, k, "S", mc.options.keyDown.isDown());
        drawKeyBox(g, font, x + (k + gap) * 2, y + k + gap, k, k, "D", mc.options.keyRight.isDown());

        int fullW = k * 3 + gap * 2;
        int halfW = (fullW - gap) / 2;
        int row3Y = y + (k + gap) * 2;
        drawKeyBox(g, font, x, row3Y, halfW, 18, "LMB " + CpsTracker.getLeftCps(), mc.options.keyAttack.isDown());
        drawKeyBox(g, font, x + halfW + gap, row3Y, halfW, 18, "RMB " + CpsTracker.getRightCps(), mc.options.keyUse.isDown());

        int row4Y = row3Y + 18 + gap;
        drawKeyBox(g, font, x, row4Y, fullW, 14, "SPACE", mc.options.keyJump.isDown());
    }

    private static void drawKeyBox(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h, String label, boolean pressed) {
        if (pressed) {
            LiquidRenderer.drawRoundedRect(g, x, y, w, h, 6, LiquidRenderer.accentColor());
        } else {
            LiquidRenderer.drawLiquidPanel(g, x, y, w, h, 6);
        }
        int textColor = pressed ? 0xFFFFFFFF : LiquidRenderer.primaryTextColor();
        int tx = x + (w - font.width(label)) / 2;
        int ty = y + (h - font.lineHeight) / 2 + 1;
        g.text(font, label, tx, ty, textColor, false);
    }

    private static void renderArmor(GuiGraphicsExtractor g, Font font, Minecraft mc, int x, int y, boolean editorMode) {
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };
        boolean hasAny = false;
        for (EquipmentSlot slot : slots) {
            if (!mc.player.getItemBySlot(slot).isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (!hasAny && !editorMode) return;

        LiquidRenderer.drawLiquidPanel(g, x, y, 96, 28, 7);
        int slotX = x + 6;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                g.item(stack, slotX, y + 4);
                if (stack.isDamageableItem()) {
                    int remaining = stack.getMaxDamage() - stack.getDamageValue();
                    int pct = Math.max(0, (int) Math.round(100.0 * remaining / stack.getMaxDamage()));
                    int barW = Math.max(1, Math.round(16 * (pct / 100.0f)));
                    int barColor = pct > 50 ? 0xFF30D158 : (pct > 25 ? 0xFFFFD60A : 0xFFFF453A);
                    g.fill(slotX, y + 22, slotX + 16, y + 24, 0x55000000);
                    g.fill(slotX, y + 22, slotX + barW, y + 24, barColor);
                }
            }
            slotX += 22;
        }
    }

    private static void renderPotions(GuiGraphicsExtractor g, Font font, Minecraft mc, int x, int y, boolean editorMode) {
        Collection<MobEffectInstance> effects = mc.player.getActiveEffects();
        if (effects.isEmpty() && !editorMode) return;

        if (effects.isEmpty()) {
            LiquidRenderer.drawLiquidPanel(g, x, y, 118, 24, 7);
            g.text(font, "Potion HUD (ures)", x + 8, y + 8, LiquidRenderer.secondaryTextColor(), false);
            return;
        }

        int rowH = 14;
        int totalH = effects.size() * rowH + 10;
        int maxW = 110;
        List<String> lines = new ArrayList<>();
        for (MobEffectInstance inst : effects) {
            String name = inst.getEffect().value().getDisplayName().getString();
            int totalSec = inst.getDuration() / 20;
            String time = inst.isInfiniteDuration() ? "inf" : String.format("%d:%02d", totalSec / 60, totalSec % 60);
            String line = name + " " + (inst.getAmplifier() + 1) + "  " + time;
            lines.add(line);
            maxW = Math.max(maxW, font.width(line) + 16);
        }

        LiquidRenderer.drawLiquidPanel(g, x, y, maxW, totalH, 7);
        int curY = y + 6;
        for (String line : lines) {
            g.text(font, line, x + 8, curY, LiquidRenderer.primaryTextColor(), false);
            curY += rowH;
        }
    }
}
