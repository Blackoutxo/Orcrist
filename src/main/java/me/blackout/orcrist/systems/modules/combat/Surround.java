/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.systems.modules.combat;

import me.blackout.orcrist.eventBus.EventHandler;
import me.blackout.orcrist.events.Renderer3DEvent;
import me.blackout.orcrist.events.TickEvent;
import me.blackout.orcrist.renderer.Renderer3D;
import me.blackout.orcrist.renderer.ShapeMode;
import me.blackout.orcrist.settings.*;
import me.blackout.orcrist.systems.modules.Category;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.utils.player.BlockUtils;
import me.blackout.orcrist.utils.player.FindItemResult;
import me.blackout.orcrist.utils.player.InvUtils;
import me.blackout.orcrist.utils.player.PlayerUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Surround extends Module {

    private final Setting<Integer> delay = add(new IntSetting.Builder()
            .name("Delay")
            .description("Delay in placement of blocks.")
            .defaultValue(1)
            .minValue(1)
            .maxValue(10)
            .build()
    );

    private final Setting<Integer> placeTick = add(new IntSetting.Builder()
            .name("Place Tick")
            .description("Blocks to be placed per tick.")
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
            .visible(airPlace::get)
            .defaultValue(false)
            .build()
    );

    private final Setting<Boolean> toggleYChange = add(new BoolSetting.Builder()
            .name("Toggle Y Change")
            .description("Toggles off in y change.")
            .defaultValue(true)
            .build()
    );

    private final Setting<Boolean> rotate = add(new BoolSetting.Builder()
            .name("Rotate")
            .description("Rotates to the block of interaction.")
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

    private final Item[] items = {Items.OBSIDIAN, Items.CRYING_OBSIDIAN, Items.NETHERITE_BLOCK, Items.ENDER_CHEST};
    private List<BlockPos> positions = new ArrayList<>();
    private int timer;

    public Surround() {
        super(Category.Combat, "Surround", "Surrounds player with protective blocks like obsidian to tank crystal explosion.");
    }

    @Override
    public void onActivate() {
        positions.clear();

        timer = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;

        // Center Player
        if (center.get()) PlayerUtils.center(true);

        // Toggle off if toggle Y change is active with Y change detected
        if (toggleYChange.get() && mc.player.yo != mc.player.getY()) {
            toggle();
            return;
        }

        // Item find
        FindItemResult result = InvUtils.find(items);
        if (!result.found() || !result.isHotbar()) return;

        Block block = getBlock(result);
        if (block == null) return;

        surround(result, block);
    }

    @Override
    public void onDeactivate() {
        positions.clear();
    }

    private void surround(FindItemResult result, Block block) {
        positions.clear();

        BlockPos feet = mc.player.blockPosition();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos pos = feet.relative(direction);

            if (BlockUtils.getState(pos).getBlock().getExplosionResistance() < 600.0f
                    && BlockUtils.canPlaceBlock(pos, block, true))
                positions.add(pos);
        }

        // Return on empty positions & items availability
        if (positions.isEmpty()) return;

        if (timer >= delay.get()) {
            int placeCount = 0;

            for (BlockPos pos : positions) {
                if (placeCount >= placeTick.get()) break;

                if (packetPlace.get() && airPlace.get()) {
                    Optional<BlockHitResult> bhr = BlockUtils.getHitPlace(pos, mc.player.blockInteractionRange(), true, airPlace.get());
                    if (bhr.isEmpty()) return;

                    // Swap to item and then packet place otherwise it's a gnarly kick
                    InvUtils.swap(result.slot(), false);
                    if (mc.player.getInventory().getSelectedSlot() != result.slot()) return;
                    mc.player.connection.send(new ServerboundUseItemOnPacket(result.getHand(), bhr.get(), 0));
                    placeCount++;
                } else {
                    BlockUtils.place(pos, result, mc.player.blockInteractionRange(), true, rotate.get(), false, render.get(), airPlace.get(), 4);
                    placeCount++;
                }
            }

            timer = 0;
        } else {
            timer++;
        }
    }

    private Block getBlock(FindItemResult result) {
        ItemStack stack = mc.player.getInventory().getItem(result.slot());
        return stack.getItem() instanceof BlockItem bi ? bi.getBlock() : null;
    }

    @EventHandler
    public void onRender3D(Renderer3DEvent event) {
        if (!render.get()) return;

        BlockPos playerPos = mc.player.blockPosition();

        for (Direction direction : Direction.values()) {
            if (direction == Direction.UP || direction == Direction.DOWN) continue;
            BlockPos rPos = playerPos.relative(direction);

            Renderer3D.box(rPos, sideColor.get(), lineColor.get(), shapeMode.get());
        }
    }
}
