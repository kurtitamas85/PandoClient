package com.pando.ui;

import com.mojang.blaze3d.platform.InputConstants;
import com.pando.config.PandoConfig;
import com.pando.hud.HudManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PandoHudEditorScreen extends Screen {
    private final Screen parent;
    private String draggingId = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    private boolean snappedX = false;
    private boolean snappedY = false;

    public PandoHudEditorScreen(Screen parent) {
        super(Component.literal("Pando HUD Szerkeszto"));
        this.parent = parent;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // Very light tint so the player sees the live game clearly
        g.fill(0, 0, this.width, this.height, 0x22000000);

        // Render live HUD elements
        HudManager.renderAll(g, true);

        // Draw magnetic snap center lines when dragging
        if (snappedX) {
            g.fill(this.width / 2, 0, this.width / 2 + 1, this.height, 0xBB38BDF8);
        }
        if (snappedY) {
            g.fill(0, this.height / 2, this.width, this.height / 2 + 1, 0xBB38BDF8);
        }

        // Draw interactive outline around each HUD box
        List<HudManager.HudBox> boxes = HudManager.getActiveBoxes();
        for (HudManager.HudBox box : boxes) {
            boolean hovered = mouseX >= box.x && mouseX <= box.x + box.width
                    && mouseY >= box.y && mouseY <= box.y + box.height;
            boolean active = box.id.equals(draggingId);
            int outline = active ? 0xFF38BDF8 : (hovered ? 0xCCFFFFFF : 0x66FFFFFF);

            g.fill(box.x - 1, box.y - 1, box.x + box.width + 1, box.y, outline);
            g.fill(box.x - 1, box.y + box.height, box.x + box.width + 1, box.y + box.height + 1, outline);
            g.fill(box.x - 1, box.y, box.x, box.y + box.height, outline);
            g.fill(box.x + box.width, box.y, box.x + box.width + 1, box.y + box.height, outline);

            if (hovered || active) {
                g.text(this.font, box.title, box.x, Math.max(2, box.y - 10), 0xFFFFFFFF, true);
            }
        }

        // Floating Liquid Glass instruction pill at bottom center
        String hint = "Huzd az elemeket | Jobb klikk: alaphelyzet | ESC: mentes & vissza";
        int pillW = this.font.width(hint) + 24;
        int pillX = (this.width - pillW) / 2;
        int pillY = this.height - 32;
        LiquidRenderer.drawLiquidPanel(g, pillX, pillY, pillW, 22, 10);
        g.text(this.font, hint, pillX + 12, pillY + 7, LiquidRenderer.primaryTextColor(), false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        if (button == 1) {
            PandoConfig.get().resetHudPositions();
            return true;
        }
        if (button == 0) {
            List<HudManager.HudBox> boxes = HudManager.getActiveBoxes();
            for (int i = boxes.size() - 1; i >= 0; i--) {
                HudManager.HudBox box = boxes.get(i);
                if (mouseX >= box.x && mouseX <= box.x + box.width
                        && mouseY >= box.y && mouseY <= box.y + box.height) {
                    draggingId = box.id;
                    dragOffsetX = (int) mouseX - box.x;
                    dragOffsetY = (int) mouseY - box.y;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        if (draggingId != null && button == 0) {
            HudManager.HudBox target = null;
            for (HudManager.HudBox b : HudManager.getActiveBoxes()) {
                if (b.id.equals(draggingId)) {
                    target = b;
                    break;
                }
            }
            if (target != null) {
                int nx = (int) mouseX - dragOffsetX;
                int ny = (int) mouseY - dragOffsetY;

                // Keep on screen
                nx = Math.max(2, Math.min(this.width - target.width - 2, nx));
                ny = Math.max(2, Math.min(this.height - target.height - 2, ny));

                // Magnetic center snap
                int centerX = (this.width - target.width) / 2;
                int centerY = (this.height - target.height) / 2;
                snappedX = Math.abs(nx - centerX) <= 6;
                snappedY = Math.abs(ny - centerY) <= 6;
                if (snappedX) nx = centerX;
                if (snappedY) ny = centerY;

                HudManager.setPosition(draggingId, nx, ny);
            }
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingId != null) {
            draggingId = null;
            snappedX = false;
            snappedY = false;
            PandoConfig.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE) {
            PandoConfig.save();
            Minecraft.getInstance().gui.setScreen(parent);
            return true;
        }
        return super.keyPressed(event);
    }
}
