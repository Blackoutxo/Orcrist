/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.renderer;

import java.util.Arrays;

final class VertexList {
    double[] pos = new double[3 * 256];
    int[] argb = new int[256];
    int count;

    void add(double x, double y, double z, int color) {
        if (count == argb.length) {
            pos = Arrays.copyOf(pos, pos.length * 2);
            argb = Arrays.copyOf(argb, argb.length * 2);
        }

        int i = count * 3;
        pos[i] = x; pos[i + 1] = y; pos[i + 2] = z;
        argb[count++] = color;
    }

    void clear() {
        count = 0;
    }
}
