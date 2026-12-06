/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.renderer;

import net.minecraft.core.Direction;

public class Dir {
    public static final int NONE = 0, DOWN = 1, UP = 2, NORTH = 4, SOUTH = 8, WEST = 16, EAST = 32;

    private Dir() {}

    public static boolean is(int mask, int dir) { return (mask & dir) != 0; }
    public static boolean isNot(int mask, int dir) { return (mask & dir) == 0; }

    public static int dirOf(Direction d) {
        return switch (d) {
            case DOWN -> DOWN;
            case UP -> UP;
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
        };
    }
}
