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
import me.blackout.orcrist.utils.entity.EntityUtils;
import me.blackout.orcrist.utils.entity.TargetPriority;
import me.blackout.orcrist.utils.entity.TargetUtils;
import me.blackout.orcrist.utils.player.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CevBreaker extends Module {

    public final Setting<Mode> mode = add(new EnumSetting.Builder<Mode>()
            .name("Mode")
            .description("Mode of breaking block.")
            .defaultValue(Mode.Packet)
            .build()
    );

    public final Setting<Integer> delay = add(new IntSetting.Builder()
            .name("Delay")
            .description("Delay to place blocks and to break crystals.")
            .defaultValue(1)
            .minValue(0)
            .maxValue(10)
            .build()
    );

    public final Setting<Double> range = add(new DoubleSetting.Builder()
            .name("Range")
            .description("Checks if target and breaking block is within reach.")
            .defaultValue(5)
            .minValue(0)
            .maxValue(6)
            .build()
    );

    public final Setting<TargetPriority> priority = add(new EnumSetting.Builder<TargetPriority>()
            .name("Priority")
            .description("Gives the top most priority to the fitting target.")
            .defaultValue(TargetPriority.LowestDistance)
            .build()
    );

    public final Setting<Boolean> breakBlockade = add(new BoolSetting.Builder()
            .name("Break Blockades")
            .description("Breaks interfering objects in your way.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> throughWalls = add(new BoolSetting.Builder()
            .name("Through Wall")
            .description("Interact with blocks through walls.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> airPlace = add(new BoolSetting.Builder()
            .name("Air Place")
            .description("Whether to place in air or not, useful for strict servers.")
            .defaultValue(false)
            .build()
    );

    public final Setting<Boolean> rotate = add(new BoolSetting.Builder()
            .name("Rotate")
            .description("Rotates to block of interaction.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> trap = add(new BoolSetting.Builder()
            .name("Trap")
            .description("Traps target in place to prevent escape.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> eatPause = add(new BoolSetting.Builder()
            .name("Pause On Eat")
            .description("Pauses on consuming consumable items.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> render = add(new BoolSetting.Builder()
            .name("Render")
            .description("Renders the block of interaction.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> swing = add(new BoolSetting.Builder()
            .name("Swing")
            .description("Renders swing animation.")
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

    private final List<BlockPos> placePositions = new ArrayList<>();

    private BlockPos obsidianPos;

    private Player target;

    private int timer, crystalTimer;

    public CevBreaker() {
        super(Category.Combat, "Cev Breaker", "Puts obsidian and break crystal above target's head to deal maximum damage.");
    }

    @Override
    public void onActivate() {
        obsidianPos = null;

        timer = delay.get() + 1;
        crystalTimer = delay.get() + 1;

        placePositions.clear();

        checkItems(); // Check items in activation rather on tick
    }

    @Override
    public void onDeactivate() {
        obsidianPos = null;

        timer = 0;
        crystalTimer = 0;

        placePositions.clear();

        target = null;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;

        // Fetch Items
        FindItemResult pickaxe = InvUtils.find(stack -> stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE);
        FindItemResult obsidian = InvUtils.findInHotbar(Items.OBSIDIAN);
        FindItemResult endCrystal = InvUtils.findInHotbar(Items.END_CRYSTAL);

        // Check items on tick as well
        checkItems();

        // Fetch target
        target = (Player) TargetUtils.getTarget(range.get(), true, priority.get());

        if (target == null) {
            error("Target not found, disabling.");
            toggle();
            return;
        }

        // Pause on eat
        if (PlayerUtils.shouldPause(false, eatPause.get(), false)) return;

        // Check target is in hole
        if (!EntityUtils.isSurrounded(target, true)) return;

        BlockPos pos = target.blockPosition().above(2);

        if (breakBlockade.get()) {
            if (BlockUtils.isSolid(target.blockPosition())) {
                mine(target.blockPosition(), pickaxe);
                obsidianPos = target.blockPosition();
                return;
            }

            if (BlockUtils.isSolid(target.blockPosition().above())) {
                mine(target.blockPosition().above(), pickaxe);
                obsidianPos = target.blockPosition().above();
                return;
            }

            if (BlockUtils.isSolid(pos.above())) {
                mine(pos.above(), pickaxe);
                obsidianPos = pos.above();
                return;
            }
        }

        // Obsidian is broken, attack end crystal
        if (BlockUtils.isAir(pos) && getCrystal(pos) == null) {
            if (delay.get() == 0 || timer > delay.get()) {
                for (Entity entity : mc.level.entitiesForRendering()) {
                    if (entity instanceof EndCrystal &&  PlayerUtils.distanceTo(entity.asLivingEntity()) < 1.5) {
                        attack((EndCrystal) entity);
                        return;
                    }
                }

                BlockUtils.place(pos, obsidian, range.get(), throughWalls.get(), rotate.get(), false, swing.get(), airPlace.get(), 4);
                obsidianPos = pos;
                timer = 0;
            } else timer++;
        }

        // Obsidian is present, End crystal to be placed
        if (BlockUtils.getState(pos).getBlock() == Blocks.OBSIDIAN && getCrystal(pos) == null) {
            if (delay.get() == 0 || crystalTimer > delay.get()) {
                for (Entity entity : mc.level.entitiesForRendering()) {
                    if (entity instanceof EndCrystal &&  PlayerUtils.distanceTo(entity.asLivingEntity()) < 2.5) {
                        attack((EndCrystal) entity);
                        crystalTimer = 0;
                        return;
                    }
                }

                interact(pos, endCrystal);
                crystalTimer = 0;
            } else crystalTimer++;
        }

        // Obsidian and End Crystal placed commencing to mine
        if (BlockUtils.getState(pos).getBlock() == Blocks.OBSIDIAN && getCrystal(pos) != null) {
            mine(pos, pickaxe);

            crystalTimer = 0;
            obsidianPos = pos;
        }

        // Obsidian broken, Attack crystal
        if (BlockUtils.isAir(pos) && getCrystal(pos) != null) {
            if (delay.get() == 0 || crystalTimer > delay.get()) {
                attack(getCrystal(pos));
                crystalTimer = 0;
            } else crystalTimer++;
        }
    }

    // End Crystal entity
    private EndCrystal getCrystal(BlockPos pos) {
        for (Entity entity : mc.level.entitiesForRendering()) if (entity instanceof EndCrystal && pos.above().equals(entity.blockPosition())) return (EndCrystal) entity;
        return null;
    }

    private void attack(EndCrystal entity) {
        if (rotate.get()) Rotations.rotate(entity);
        mc.gameMode.attack(mc.player, entity);
        if (swing.get()) PlayerUtils.swing(InteractionHand.MAIN_HAND);
    }

    // Placing
    private void interact(BlockPos pos, FindItemResult item) {
        if (!item.found() || !(item.isHotbar() || item.isOffhand())) return;

        Optional<Direction> face = BlockUtils.getBreakHit(pos, range.get(), throughWalls.get());

        InteractionHand hand = item.isOffhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        if (hand == InteractionHand.MAIN_HAND) InvUtils.swap(item.slot(), false);

        Vec3 hit = BlockUtils.faceCenter(pos, face.get());
        if (rotate.get()) Rotations.rotate(hit);

        mc.gameMode.useItemOn(mc.player, hand, new BlockHitResult(hit, face.get(), pos, false));
        if (swing.get()) PlayerUtils.swing(hand);
    }

    // Mining
    private void mine(BlockPos pos, FindItemResult pickaxe) {
        if (mc.player.getInventory().getSelectedSlot() != pickaxe.slot()) InvUtils.swap(pickaxe.slot(), false);

        switch (mode.get()) {
            case Vanilla -> BlockUtils.breakBlock(pos, throughWalls.get(), swing.get(), rotate.get());

            case Packet -> {
                if (rotate.get()) Rotations.rotate(pos);
                sendAction(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos);

                if (swing.get()) PlayerUtils.swing(InteractionHand.MAIN_HAND);
                sendAction(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, pos);
            }
        }
    }

    private void sendAction(ServerboundPlayerActionPacket.Action action, BlockPos pos) {
        mc.player.connection.send(new ServerboundPlayerActionPacket(action, pos, Direction.UP));
    }

    private void checkItems() {
        FindItemResult pickaxe = InvUtils.find(stack -> stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE);
        FindItemResult obsidian = InvUtils.findInHotbar(Items.OBSIDIAN);
        FindItemResult endCrystal = InvUtils.findInHotbar(Items.END_CRYSTAL);

        if (!pickaxe.found() || !pickaxe.isHotbar()) {
            error("Couldn't find pickaxe in hotbar, disabling.");
            toggle();
            return;
        }

        if (!obsidian.found() || !(obsidian.isHotbar() || obsidian.isOffhand())) {
            error("Couldn't find obsidian, disabling.");
            toggle();
            return;
        }

        if (!endCrystal.found() || !(endCrystal.isHotbar() || endCrystal.isOffhand())) {
            error("Couldn't find end crystal in hotbar, disabling.");
            toggle();
            return;
        }
    }

    @EventHandler
    private void onRender3D(Renderer3DEvent event) {
        if (obsidianPos == null || !render.get()) return;
        Renderer3D.box(obsidianPos, sideColor.get(), lineColor.get(), shapeMode.get());
    }

    public enum Mode {
        Vanilla,
        Packet
    }
}
