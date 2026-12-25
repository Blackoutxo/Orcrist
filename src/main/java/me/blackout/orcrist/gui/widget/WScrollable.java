/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

public abstract class WScrollable extends Widget {
    protected int scroll;
    private double target, current;
    private long last = System.nanoTime();

    protected void clampScroll(int cHeight) {
        int max = Math.max(0, cHeight- h);
        target = Math.max(0, Math.min(target, max));

        long now = System.nanoTime();
        double dt = Math.min((now - last) / 1e9, 0.05);
        last = now;

        current += (target - current) * (1 - Math.exp(-14 * dt));
        if (Math.abs(target - current) < 0.5) current = target;
        current = Math.max(0, Math.min(current, max));

        scroll = (int) Math.round(current);
    }

    protected void reset() {
        target = current = scroll = 0;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!contains(mouseX, mouseY)) return false;
        target += (int) (-Math.signum(amount) * 20);
        return true;
    }
}
