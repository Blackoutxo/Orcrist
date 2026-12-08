/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.utils.GuiValues;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public class Wtable extends WScrollable {
    public static final int ROW_H = 20, STEP = ROW_H + GuiValues.GAP;

    private record Row(String name, Widget cell) {}

    private final List<Row> rows = new ArrayList<>();
    private final GuiRenderer renderer;
    private final double label;

    private Widget pressed, focusedCell;

    public Wtable(GuiRenderer renderer, double label) {
        this.renderer = renderer;
        this.label = label;
    }

    public <T extends Widget> T add(String label, T cell) {
        rows.add(new Row(label, cell));
        return cell;
    }

    private void place() {
        int labelW = (int) (w * label);
        int rowY = y - scroll;

        for (Row row : rows) {
            row.cell.setBound(x, rowY, w - labelW, ROW_H);
            rowY += STEP;
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int x, int y) {

    }
}
