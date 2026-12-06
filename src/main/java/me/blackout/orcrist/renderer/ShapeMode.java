/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.renderer;

public enum ShapeMode {
    Lines, Sides, Both;

    public boolean line() { return this == Lines || this == Both; }
    public boolean sides() { return this == Sides || this == Both; }
}
