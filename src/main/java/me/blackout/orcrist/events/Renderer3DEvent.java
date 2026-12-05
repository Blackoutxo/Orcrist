/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.events;

public class Renderer3DEvent {
    public static Renderer3DEvent INSTANCE = new Renderer3DEvent();


    private double x, y, z;

    public static Renderer3DEvent get() {
        return INSTANCE;
    }
}
