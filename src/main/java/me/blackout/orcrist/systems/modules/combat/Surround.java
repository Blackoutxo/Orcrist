/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.systems.modules.combat;

import me.blackout.orcrist.eventBus.EventHandler;
import me.blackout.orcrist.events.TickEvent;
import me.blackout.orcrist.renderer.ShapeMode;
import me.blackout.orcrist.settings.*;
import me.blackout.orcrist.systems.modules.Category;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.utils.player.PlayerUtils;
import net.minecraft.core.BlockPos;

import java.awt.*;
import java.util.HashMap;

public class Surround extends Module {

    private final Setting<Integer> blocksPerTick = add(new IntSetting.Builder()
            .name("Blocks Per Tick")
            .description("How many blocks to be placed per tick.")
            .defaultValue(1)
            .minValue(1)
            .maxValue(10)
            .build()
    );

    private final Setting<Boolean> center = add(new BoolSetting.Builder()
            .name("Center")
            .description("Centers you around the target surround block.")
            .defaultValue(true)
            .build()
    );

    private final Setting<Boolean> phaseFriendly = add(new BoolSetting.Builder()
            .name("Phase Friendly")
            .description("Doesn't center when phased or clipped inside a block.")
            .visible(center::get)
            .defaultValue(true)
            .build()
    );

    private final Setting<Boolean> airPlace = add(new BoolSetting.Builder()
            .name("Air Place")
            .description("Whether to place in air or not.")
            .defaultValue(false)
            .build()
    );

    private final Setting<Boolean> packetPlace = add(new BoolSetting.Builder()
            .name("Packet Place")
            .description("Places necessary block with packet.")
            .defaultValue(false)
            .build()
    );

    private final Setting<Boolean> toggleYChange = add(new BoolSetting.Builder()
            .name("Toggle Y Change")
            .description("Toggles off in y change.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> render = add(new BoolSetting.Builder()
            .name("Render")
            .description("Renders blocks to be broken.")
            .defaultValue(true)
            .build()
    );

    public final Setting<ShapeMode> shapeMode = add(new EnumSetting.Builder<ShapeMode>()
            .name("Shape Mode")
            .description("Which shape to render.")
            .defaultValue(ShapeMode.Both)
            .build()
    );

    public final Setting<Color> sideColor = add(new ColorSetting.Builder()
            .name("Side Color")
            .description("Color of the block sides.")
            .defaultValue(new Color(79, 92, 171, 60))
            .build()
    );

    public final Setting<Color> lineColor = add(new ColorSetting.Builder()
            .name("Line Color")
            .description("Color of the block line.")
            .defaultValue(new Color(79, 92, 171))
            .build()
    );

    private HashMap<BlockPos, Integer> surround;
    private int tick;

    public Surround() {
        super(Category.Combat, "Surround", "Description.");
    }

    @Override
    public void onActivate() {}

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        PlayerUtils.center(true);
    }
}
