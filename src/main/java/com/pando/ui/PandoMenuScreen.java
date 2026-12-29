package com.pando.ui;

import com.mojang.blaze3d.platform.InputConstants;
import com.pando.config.PandoConfig;
import com.pando.module.ModuleCategory;
import com.pando.module.ModuleEntry;
import com.pando.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PandoMenuScreen extends Screen {
    private static final int WIN_W = 340;
    private static final int WIN_H = 290;

    private ModuleCategory selectedCategory = ModuleCategory.ALL;
    private int scrollOffset = 0;
    private ModuleEntry draggingSliderModule = null;
    private boolean draggingOpacitySlider = false;

    public PandoMenuScreen() {
        super(Component.literal("Pando Client"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int winX() { return (this.width - WIN_W) / 2; }
    private int winY() { return (this.height - WIN_H) / 2; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int wx = winX();
        int wy = winY();
        PandoConfig cfg = PandoConfig.get();

        // Soft translucent backdrop
        g.fill(0, 0, this.width, this.height, 0x35000000);

        // Main Floating Liquid Glass Window
        LiquidRenderer.drawLiquidPanel(g, wx, wy, WIN_W, WIN_H, 14);

        // Header
        g.text(this.font, "Pando Client", wx + 16, wy + 13, LiquidRenderer.primaryTextColor(), false);
        g.text(this.font, "Liquid Glass • 26.3", wx + 16, wy + 25, LiquidRenderer.secondaryTextColor(), false);

        // Theme Pill Button (Light / Dark Glass)
        String themeLabel = cfg.lightGlassMode ? "Vilagos Uveg" : "Sotet Uveg";
        int themeW = this.font.width(themeLabel) + 16;
        int themeX = wx + WIN_W - themeW - 36;
        int themeY = wy + 12;
        boolean themeHover = isInside(mouseX, mouseY, themeX, themeY, themeW, 18);
        LiquidRenderer.drawPillButton(g, themeX, themeY, themeW, 18, false, themeHover);
        g.text(this.font, themeLabel, themeX + 8, themeY + 5, LiquidRenderer.primaryTextColor(), false);

        // Close Button
        int closeX = wx + WIN_W - 28;
        int closeY = wy + 12;
        boolean closeHover = isInside(mouseX, mouseY, closeX, closeY, 18, 18);
        LiquidRenderer.drawPillButton(g, closeX, closeY, 18, 18, false, closeHover);
        g.text(this.font, "x", closeX + 6, closeY + 4, LiquidRenderer.primaryTextColor(), false);

        // Glass Opacity quick slider in header bar
        int opLabelX = wx + 16;
        int opY = wy + 40;
        String opText = "Uveg atlatszosag: " + Math.round(cfg.glassOpacity * 100) + "%";
        g.text(this.font, opText, opLabelX, opY + 2, LiquidRenderer.secondaryTextColor(), false);
        int opSliderX = wx + 148;
        int opSliderW = WIN_W - 164;
        float opNorm = (cfg.glassOpacity - 0.35f) / (0.95f - 0.35f);
        LiquidRenderer.drawLiquidSlider(g, opSliderX, opY, opSliderW, 10, opNorm);

        // Category Filter Pills
        int tabX = wx + 16;
        int tabY = wy + 58;
        for (ModuleCategory cat : ModuleCategory.values()) {
            int tw = this.font.width(cat.getLabel()) + 18;
            boolean active = (cat == selectedCategory);
            boolean hover = isInside(mouseX, mouseY, tabX, tabY, tw, 18);
            LiquidRenderer.drawPillButton(g, tabX, tabY, tw, 18, active, hover);
            int tc = active ? 0xFFFFFFFF : LiquidRenderer.primaryTextColor();
            g.text(this.font, cat.getLabel(), tabX + 9, tabY + 5, tc, false);
            tabX += tw + 6;
        }

        // Scrollable Module List Area
        int listX = wx + 14;
        int listY = wy + 84;
        int listW = WIN_W - 28;
        int listH = WIN_H - 126;

        g.enableScissor(listX, listY, listX + listW, listY + listH);
        List<ModuleEntry> modules = ModuleManager.getModules(selectedCategory);
        int curY = listY - scrollOffset;

        for (ModuleEntry mod : modules) {
            int rowH = mod.hasSlider() ? 46 : 30;
            if (curY + rowH >= listY - 10 && curY <= listY + listH + 10) {
                boolean hover = isInside(mouseX, mouseY, listX, curY, listW, rowH)
                        && isInside(mouseX, mouseY, listX, listY, listW, listH);
                LiquidRenderer.drawLiquidCard(g, listX, curY, listW, rowH - 4, 8, hover);

                // Smooth toggle animation
                float target = mod.isEnabled() ? 1.0f : 0.0f;
                mod.toggleAnim += (target - mod.toggleAnim) * 0.25f;

                g.text(this.font, mod.name, listX + 10, curY + 6, LiquidRenderer.primaryTextColor(), false);
                g.text(this.font, mod.description, listX + 10, curY + 17, LiquidRenderer.secondaryTextColor(), false);

                // iOS Pill Toggle
                int togX = listX + listW - 38;
                int togY = curY + 7;
                LiquidRenderer.drawIosToggle(g, togX, togY, 28, 15, mod.toggleAnim);

                // Inline Slider (if module has one)
                if (mod.hasSlider()) {
                    String valStr = mod.sliderMax > 20
                            ? String.valueOf((int) Math.round(mod.getSliderValue()))
                            : String.format("%.2f", mod.getSliderValue());
                    g.text(this.font, mod.sliderLabel + ": " + valStr,
                            listX + 10, curY + 30, LiquidRenderer.secondaryTextColor(), false);
                    int sx = listX + 125;
                    int sw = listW - 137;
                    LiquidRenderer.drawLiquidSlider(g, sx, curY + 29, sw, 10, mod.getNormalizedSlider());
                }
            }
            curY += rowH;
        }
        g.disableScissor();

        // Bottom Bar Buttons: HUD Editor + Reset
        int btnY = wy + WIN_H - 32;
        int hudBtnW = 195;
        boolean hudHover = isInside(mouseX, mouseY, wx + 14, btnY, hudBtnW, 22);
        LiquidRenderer.drawPillButton(g, wx + 14, btnY, hudBtnW, 22, true, hudHover);
        String hudText = "HUD Szerkeszto (Huzd & Dobd)";
        g.text(this.font, hudText, wx + 14 + (hudBtnW - this.font.width(hudText)) / 2, btnY + 7, 0xFFFFFFFF, false);

        int resetX = wx + 14 + hudBtnW + 8;
        int resetW = WIN_W - 28 - hudBtnW - 8;
        boolean resetHover = isInside(mouseX, mouseY, resetX, btnY, resetW, 22);
        LiquidRenderer.drawPillButton(g, resetX, btnY, resetW, 22, false, resetHover);
        String resetText = "Alaphelyzet";
        g.text(this.font, resetText, resetX + (resetW - this.font.width(resetText)) / 2, btnY + 7,
                LiquidRenderer.primaryTextColor(), false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        if (button != 0) return super.mouseClicked(event, isDoubleClick);
        int wx = winX();
        int wy = winY();
        PandoConfig cfg = PandoConfig.get();

        // Theme switch
        String themeLabel = cfg.lightGlassMode ? "Vilagos Uveg" : "Sotet Uveg";
        int themeW = this.font.width(themeLabel) + 16;
        if (isInside(mouseX, mouseY, wx + WIN_W - themeW - 36, wy + 12, themeW, 18)) {
            cfg.lightGlassMode = !cfg.lightGlassMode;
            PandoConfig.save();
            return true;
        }

        // Close
        if (isInside(mouseX, mouseY, wx + WIN_W - 28, wy + 12, 18, 18)) {
            this.onClose();
            return true;
        }

        // Opacity Slider
        int opSliderX = wx + 148;
        int opSliderW = WIN_W - 164;
        if (isInside(mouseX, mouseY, opSliderX - 4, wy + 38, opSliderW + 8, 14)) {
            draggingOpacitySlider = true;
            updateOpacityFromMouse(mouseX, opSliderX, opSliderW);
            return true;
        }

        // Category Tabs
        int tabX = wx + 16;
        int tabY = wy + 58;
        for (ModuleCategory cat : ModuleCategory.values()) {
            int tw = this.font.width(cat.getLabel()) + 18;
            if (isInside(mouseX, mouseY, tabX, tabY, tw, 18)) {
                selectedCategory = cat;
                scrollOffset = 0;
                return true;
            }
            tabX += tw + 6;
        }

        // Bottom buttons
        int btnY = wy + WIN_H - 32;
        int hudBtnW = 195;
        if (isInside(mouseX, mouseY, wx + 14, btnY, hudBtnW, 22)) {
            Minecraft.getInstance().gui.setScreen(new PandoHudEditorScreen(this));
            return true;
        }
        int resetX = wx + 14 + hudBtnW + 8;
        int resetW = WIN_W - 28 - hudBtnW - 8;
        if (isInside(mouseX, mouseY, resetX, btnY, resetW, 22)) {
            cfg.resetHudPositions();
            return true;
        }

        // Module list clicks
        int listX = wx + 14;
        int listY = wy + 84;
        int listW = WIN_W - 28;
        int listH = WIN_H - 126;
        if (isInside(mouseX, mouseY, listX, listY, listW, listH)) {
            int curY = listY - scrollOffset;
            for (ModuleEntry mod : ModuleManager.getModules(selectedCategory)) {
                int rowH = mod.hasSlider() ? 46 : 30;
                if (mod.hasSlider()) {
                    int sx = listX + 125;
                    int sw = listW - 137;
                    if (isInside(mouseX, mouseY, sx - 4, curY + 26, sw + 8, 16)) {
                        draggingSliderModule = mod;
                        mod.setNormalizedSlider((float) ((mouseX - sx) / sw));
                        return true;
                    }
                }
                if (isInside(mouseX, mouseY, listX, curY, listW, 28)) {
                    mod.toggle();
                    return true;
                }
                curY += rowH;
            }
        }

        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        int wx = winX();
        if (draggingOpacitySlider) {
            updateOpacityFromMouse(mouseX, wx + 148, WIN_W - 164);
            return true;
        }
        if (draggingSliderModule != null) {
            int listX = wx + 14;
            int listW = WIN_W - 28;
            int sx = listX + 125;
            int sw = listW - 137;
            draggingSliderModule.setNormalizedSlider((float) ((mouseX - sx) / sw));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingSliderModule = null;
        draggingOpacitySlider = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int totalHeight = 0;
        for (ModuleEntry mod : ModuleManager.getModules(selectedCategory)) {
            totalHeight += mod.hasSlider() ? 46 : 30;
        }
        int maxScroll = Math.max(0, totalHeight - (WIN_H - 126));
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) (verticalAmount * 18)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_RSHIFT || event.key() == InputConstants.KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private void updateOpacityFromMouse(double mouseX, int sliderX, int sliderW) {
        float norm = (float) Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / sliderW));
        PandoConfig.get().glassOpacity = 0.35f + norm * (0.95f - 0.35f);
        PandoConfig.save();
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
