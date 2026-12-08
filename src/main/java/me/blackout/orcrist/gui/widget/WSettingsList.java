/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.utils.Cells;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class WSettingsList extends WScrollable {
    private final GuiRenderer renderer;
    private final Map<Module, WTable> tables = new HashMap<>();

    private WTable last;

    public WSettingsList(GuiRenderer renderer) {
        this.renderer = renderer;
    }

    private WTable table() {
        Module selected = renderer.selected;
        if (selected == null) return null;

        return tables.computeIfAbsent(selected, m -> {
            WTable t = new WTable(renderer, 0.38);
            Cells.fill(t, m);
            return t;
        });
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        WTable table = table();

        if (table != last) {
            if (last != null) last.onFocusChange(false);
            last = table;
        }

        if (table == null) return;

        table.setBound(x, y, w, h);
        table.render(graphics , mouseX, mouseY);

//        Renderer2D.startScissor(graphics, x, y, w, h);

        // Description
//        renderer.text(graphics, lastSelected.description, x, y, 7, GuiValues.TEXT);
//        Renderer2D.horizontalGradient(graphics, x, y + 10, x + ((double) w / 2), y + 9, new Color(255, 255, 255, 10), new Color(255, 255, 255));
//        Renderer2D.horizontalGradient(graphics, x + w, y + 10, (x + w) - ((double) w / 2), y + 9, new Color(255, 255, 255), new Color(255, 255, 255, 10));

//        SettingRow hovered = null;
//        int rowY = y - scroll;
//
//        for (Cell row : rows) {
//            if (rowY + Cell.HEIGHT >= y && rowY <= y + h) {
//                row.render(graphics, x, rowY, w, mouseX, mouseY);

//                int nameWidth = renderer.width(row.name(), 9);
//                if (contains(mouseX, mouseY) && Utils.hovered(mouseX, mouseY, x, rowY, nameWidth, SettingRow.HEIGHT)) hovered = row;
//            }
//
//            rowY += STEP;
//        }
//
//        Renderer2D.stopScissor(graphics);

//        if (hovered != null) drawToolTip(graphics, hovered.description(), mouseX, mouseY);
    }

    private void drawToolTip(GuiGraphicsExtractor graphics, String text, int mouseX, int mouseY) {
        int textWidth = renderer.width(text, 6);
        double wd = (double) (textWidth) / 2;

        // Container box
        Renderer2D.quadWH(graphics, mouseX + 11, mouseY + 11, textWidth + 1, 12, GuiValues.SIDEBAR_BG);

        // Top box gradient
        Renderer2D.horizontalGradient(graphics, mouseX + 11, mouseY + 10, (mouseX + wd + 6), mouseY + 11, new Color(255, 255, 255, 20), new Color(255, 255, 255));
        Renderer2D.horizontalGradient(graphics, mouseX + wd + 6, mouseY + 10, (mouseX + textWidth + 6) - wd, mouseY + 11, new Color(255, 255, 255), new Color(255, 255, 255, 20));

        Renderer2D.horizontalGradient(graphics, mouseX + 11, mouseY + 23, (mouseX + wd + 6), mouseY + 24, new Color(255, 255, 255, 20), new Color(255, 255, 255));
        Renderer2D.horizontalGradient(graphics, mouseX + wd + 6, mouseY + 23, (mouseX + textWidth + 6) - wd, mouseY + 24, new Color(255, 255, 255), new Color(255, 255, 255, 20));

        renderer.text(graphics, text, mouseX + 12, mouseY + 12, 6, GuiValues.TEXT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        WTable table = table();
        return table != null ? table.mouseClicked(mouseX, mouseY, button) : contains(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        WTable table = table();
        return table != null && table.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public void mouseReleased() {
        for (WTable table : tables.values()) table.mouseReleased();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        WTable table = table();
        return table != null && table.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        WTable table = table();
        return table != null && table.charTyped(event);
    }
}
