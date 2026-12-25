/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.systems.modules.Category;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.systems.modules.Modules;
import me.blackout.orcrist.utils.Utils;
import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WModuleList extends WScrollable {
    private static final int STEP = 30; // Card height dim with gaps

    private final GuiRenderer renderer;
    private Category lastCategory;

    private long fadeStart = System.nanoTime();

    private Map<Module, Double> hoverW = new HashMap<>();
    private Map<Module, Double> activeB = new HashMap<>();

    private final Identifier DOT = Identifier.fromNamespaceAndPath("orcrist", "icons/dots.png");

    public WModuleList(GuiRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<Module> modules = Modules.get(renderer.category, "");

        if (renderer.category != lastCategory) {
            if (lastCategory != null) renderer.selected = null;
            reset();

            lastCategory = renderer.category;
            fadeStart = System.nanoTime();
        }

        clampScroll(modules.size() * STEP);

        boolean inside = contains(mouseX, mouseY);
        Renderer2D.startScissor(graphics, x, y, w, h);
        int cardY = y - scroll;

        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            float t = fade(i);

            if (cardY + GuiValues.CARD_H >= y & cardY <= y + h) {
                boolean hover = inside && Utils.hovered(mouseX, mouseY, x, cardY, w, GuiValues.CARD_H);
                drawCard(graphics, m, cardY, hover, t);
            }
            cardY += STEP;
        }

        Renderer2D.stopScissor(graphics);
    }

    private void drawCard(GuiGraphicsExtractor graphics, Module m, int cardY, boolean hover, float t) {
        Color background = (m == renderer.selected) ? GuiValues.CARD_SEL : GuiValues.CARD;

        Renderer2D.quadWH(graphics, x, cardY, w, GuiValues.CARD_H, a(background, t));

        boolean active = hover && (m != renderer.selected);
        double curt = hoverW.getOrDefault(m, 0.0);
        double act = activeB.getOrDefault(m, 0.0);

        curt = Utils.animate(curt, active ? w : 0, 10.0);
        act = Utils.animate(act, m.isActive() ? GuiValues.CARD_H : 0, 10.0);

        activeB.put(m, act);
        hoverW.put(m, curt);

        if (curt > 0.5) Renderer2D.quadWH(graphics, x, cardY, (int) curt, GuiValues.CARD_H, a(GuiValues.CARD_HOV, t));
        if (act > 0.5) Renderer2D.quad(graphics, x, cardY + GuiValues.CARD_H, x + 1, cardY + GuiValues.CARD_H - (int) Math.round(act), a(GuiValues.ACCENT, t));

        Renderer2D.quadWH(graphics, x, cardY + GuiValues.CARD_H, w, 2, a(new Color(24, 24, 24, 50), t));
        renderer.text(graphics, m.name, x + 5, cardY + 4, 10, a(GuiValues.TEXT, t));

        Renderer2D.quadWH(graphics, x + w - 10, cardY, 10, GuiValues.CARD_H, a(GuiValues.CARD.darker(), t));
        if (!m.getSettings().isEmpty()) drawDots(graphics, x + w - 4, cardY + 13, t);
    }

    private void drawDots(GuiGraphicsExtractor graphics, int dotsX, int dotsY, float t) {
        Renderer2D.icon(graphics, DOT, 64, dotsX, dotsY, 10, 0, a(new Color(255, 255, 255), t));
    }

    private float fade(int index) {
        float elapsed = (System.nanoTime() - fadeStart) / 1_000_000f;
        float delay = Math.min(index, 14) * 45f;
        float t = Math.max(0f, Math.min(1f, (elapsed - delay) / 180f));
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }

    private Color a(Color color, float t) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.round(color.getAlpha() * t));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!contains(mouseX, mouseY)) return false;

        List<Module> modules = Modules.get(renderer.category, "");

        int rel = (int) (mouseY - (y - scroll));
        int index = rel / STEP;
        if (index < 0 || index >= modules.size() || rel % STEP >= GuiValues.CARD_H) return true;

        Module m = modules.get(index);
        boolean onDots = mouseX >= x + w - 20;

        if (button == InputConstants.MOUSE_BUTTON_LEFT && !onDots) {
            m.toggle();
        } else if ((button == InputConstants.MOUSE_BUTTON_RIGHT) && !m.getSettings().isEmpty()) {
            renderer.selected = (renderer.selected == m) ? null : m;
        }

        return true;
    }
}
