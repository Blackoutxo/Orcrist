/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import static me.blackout.orcrist.Orcrist.mc;

public class WTable extends WScrollable {
    public static final int ROW_H = 20, STEP = ROW_H + GuiValues.GAP;

    private record Row(String name, Widget cell, BooleanSupplier visible) {}

    private final List<Row> rows = new ArrayList<>();
    private final GuiRenderer renderer;
    private final double label;

    private Widget pressed, focusedCell;

    public WTable(GuiRenderer renderer, double label) {
        this.renderer = renderer;
        this.label = label;
    }

    public <T extends Widget> T add(String label, T cell) {
        rows.add(new Row(label, cell, () -> true));
        return cell;
    }

    public <T extends Widget> T add(String label, T cell, BooleanSupplier visible) {
        rows.add(new Row(label, cell, visible));
        return cell;
    }

    private void place() {
        int labelW = (int) (w * label);
        int rowY = y - scroll;

        for (Row row : rows) {
            if (!row.visible.getAsBoolean()) continue;
            row.cell.setBound(x + labelW, rowY, w - labelW, ROW_H);
            rowY += STEP;
        }
    }

    private int visibleCount() {
        int n = 0;
        for (Row row : rows) if (row.visible.getAsBoolean()) n++;
        return n;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        clampScroll(visibleCount() * STEP);

        // Place Widgets
        place();

        // Set focus null if not visible
        if (focusedCell != null && rows.stream().noneMatch(r -> r.cell == focusedCell && r.visible.getAsBoolean())) setCellFocus(null);

        Renderer2D.startScissor(graphics, x, y, w, h);

        for (Row row : rows) {
            if (!row.visible.getAsBoolean()) continue;
            int rowY = row.cell.y;
            if (rowY + ROW_H < y || rowY > y + h) continue;

            renderer.text(graphics, row.name, x + 1, rowY + (ROW_H - 9) / 2, 9, GuiValues.TEXT);
            row.cell.render(graphics, mouseX, mouseY);
        }

        Renderer2D.stopScissor(graphics);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!contains(mouseX, mouseY)) { setCellFocus(null); return false; }

        place();

        for (Row row : rows) {
            if (!row.visible.getAsBoolean()) continue;
            if (row.cell.contains(mouseX, mouseY) && row.cell.mouseClicked(mouseX, mouseY, button)) {
                pressed = row.cell;
                setCellFocus(row.cell);
                return true;
            }
        }

        setCellFocus(null);
        return true;
    }

    @Override
    public void mouseDragged(double mouseX, double mouseY) {
        if (pressed != null) pressed.mouseDragged(mouseX, mouseY);
    }

    @Override
    public void mouseReleased() {
        if (pressed != null) pressed.mouseReleased();
        pressed = null;
    }

    @Override public boolean keyPressed(KeyEvent event) { return (focusedCell != null && focusedCell.keyPressed(event)); }
    @Override public boolean charTyped(CharacterEvent event) { return (focusedCell != null && focusedCell.charTyped(event)); }

    @Override public boolean wantsTextInput() { return focusedCell != null && focusedCell.wantsTextInput(); }
    @Override public void onFocusChange(boolean focused) { if (!focused) setCellFocus(null); super.onFocusChange(false); }

    private void setCellFocus(Widget cell) {
        if (focusedCell == cell) return;
        if (focusedCell != null) focusedCell.onFocusChange(false);
        focusedCell = cell;
        if (cell != null) cell.onFocusChange(true);
        mc.onTextInputFocusChange(mc.gui.screen(), focusedCell != null && focusedCell.wantsTextInput());
    }
}
