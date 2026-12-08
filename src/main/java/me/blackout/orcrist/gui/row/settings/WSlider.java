/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.row.settings;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.gui.utils.NumberEditor;
import me.blackout.orcrist.gui.widget.Widget;
import me.blackout.orcrist.utils.Utils;
import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class WSlider extends Widget {

    private final NumberEditor editor = new NumberEditor();
    private final GuiRenderer renderer = new GuiRenderer();

    private final double min, max;
    private final int decimals;
    private final DoubleSupplier supplier;
    private final DoubleConsumer consumer;
    private final Runnable resetter;

    private int NAME_W = 45, BOX_W = 30, PAD = 4;

    private double fill;
    private boolean dragging;

    private double lastShown = Double.NaN;
    private String shownText = "";

    public WSlider(double min, double max, int decimals, DoubleSupplier supplier, DoubleConsumer consumer, Runnable resetter) {
        this.min = min;
        this.max = max;
        this.decimals = decimals;
        this.supplier = supplier;
        this.consumer = consumer;
        this.resetter = resetter;
        this.fill = progress();
    }

    private double progress() {
        if (max == min) return 0;
        return Math.max(0, Math.min(1, (supplier.getAsDouble() - min) / (max - min)));
    }

    private int trackX() { return x + PAD; }
    private int trackW() { return w - PAD - BOX_W - 8; }
    private int boxX() { return x + w - BOX_W; }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (dragging) setFromMouse(mouseX);

        // Fix ts
        double target = progress();
        fill = dragging ? target : Utils.animate(fill, target, 20);

        int tx = trackX(), ty = y + h / 2, tw = trackW();
        Renderer2D.quadWH(graphics, tx, ty, tw, 1, GuiValues.TRACK);
        Renderer2D.horizontalGradient(graphics, tx, ty, tx + tw * fill, ty + 1, GuiValues.TF_START, GuiValues.TF_END);
        Renderer2D.circle(graphics, tx + tw * fill, ty + 0.5, 7, GuiValues.TEXT);

        Renderer2D.quadWH(graphics, boxX(), y + 4, BOX_W, 12, GuiValues.VALBOX);
        String text = editor.isActive() ? editor.text() + "|" : shownValue();
        int textX = boxX() + Math.max(2, (BOX_W - renderer.width(text, 9)) / 2);
        renderer.text(graphics, text, textX, y + 3, 9, GuiValues.TEXT);
    }

    private String shownValue() {
        double n = supplier.getAsDouble();
        if (n != lastShown) {
            lastShown = n;
            shownText = Utils.format(n, decimals);
        }

        return shownText;
    }

    private void setFromMouse(double mouseX) {
        double p = Math.max(0, Math.min(1, (mouseX - trackX()) / trackW()));
        consumer.accept(Utils.round(min + p * (max - min), decimals));
    }

    private void commit() {
        double n;
        try { n = editor.commit(); } catch (NumberFormatException e) { return; }
        consumer.accept(Utils.round(Math.max(min, Math.min(max, n)), decimals));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
            resetter.run();
            return true;
        }

        if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;

        if (mouseX >= boxX()) {
            editor.begin(shownValue());
            return true;
        }

        dragging = true;
        setFromMouse(mouseX);
        return true;
    }

    @Override
    public void mouseReleased() {
        dragging = false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!editor.isActive()) return false;

        int key = event.key();
        if (key == InputConstants.KEY_NUMPADENTER || key == InputConstants.KEY_RETURN) commit();
        else if (key == InputConstants.KEY_ESCAPE) editor.cancel();
        else if (key == InputConstants.KEY_BACKSPACE) editor.backSpace();
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!editor.isActive()) return false;
        editor.type((char) event.codepoint());
        return true;
    }

    @Override
    public boolean wantsTextInput() {
        return editor.isActive();
    }

    @Override
    public void onFocusChange(boolean focused) {
        super.onFocusChange(focused);
        if (!focused && editor.isActive()) editor.cancel();
    }
}
