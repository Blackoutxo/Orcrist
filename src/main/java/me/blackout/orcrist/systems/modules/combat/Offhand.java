/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.systems.modules.combat;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.eventBus.EventHandler;
import me.blackout.orcrist.events.MouseClickEvent;
import me.blackout.orcrist.events.TickEvent;
import me.blackout.orcrist.settings.BoolSetting;
import me.blackout.orcrist.settings.EnumSetting;
import me.blackout.orcrist.settings.IntSetting;
import me.blackout.orcrist.settings.Setting;
import me.blackout.orcrist.systems.modules.Category;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.systems.modules.Modules;
import me.blackout.orcrist.utils.player.FindItemResult;
import me.blackout.orcrist.utils.player.InvUtils;
import me.blackout.orcrist.utils.player.PlayerUtils;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class Offhand extends Module {

    public final Setting<Integer> switchDelay = add(new IntSetting.Builder()
            .name("Switch Delay")
            .description("Delay to switch items.")
            .defaultValue(0)
            .minValue(0)
            .build()
    );

    public final Setting<Hold> preferredItem = add(new EnumSetting.Builder<Hold>()
            .name("Item")
            .description("Which item to hold.")
            .defaultValue(Hold.Gapple)
            .build()
    );

    public final Setting<Boolean> elytra = add(new BoolSetting.Builder()
            .name("Elytra")
            .description("Will hold the preferred item when elytra is equipped.")
            .defaultValue(false)
            .build()
    );

    public final Setting<Boolean> rightGapple = add(new BoolSetting.Builder()
            .name("Right Click Gapple")
            .description("Will hold a enchanted golden apple when right clicked.")
            .defaultValue(false)
            .build()
    );

    public final Setting<Boolean> swordGapple = add(new BoolSetting.Builder()
            .name("Sword Only")
            .description("Will Only hold a gapple if a sword is held.")
            .defaultValue(false)
            .visible(rightGapple::get)
            .build()
    );

    public static Offhand Instance;
    private Hold currentItem;

    private boolean rightClick, locked;
    private int ticks;

    public Offhand() {
        super(Category.Combat, "OffHand", "Holds necessity in offhand.");
        Instance = this;
    }

    @Override
    public void onActivate() {
        locked = false;
        currentItem = preferredItem.get();
    }

    @EventHandler(priority = 999)
    public void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.level == null) return;

        FindItemResult result = InvUtils.find(Items.TOTEM_OF_UNDYING);
        AutoTotem at = (AutoTotem) Modules.get(new AutoTotem());

        boolean low = mc.player.getHealth() + mc.player.getAbsorptionAmount() - PlayerUtils.healthDeduction() <= at.health.get();
        boolean ely = elytra.get() && mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA && mc.player.isFallFlying();
        FindItemResult item = InvUtils.find(stack -> stack.getItem() == currentItem.item, 9, 35);

        locked = (low || ely);

        if (ticks > switchDelay.get()) {
            if (locked && mc.player.getMainHandItem().getItem() != Items.TOTEM_OF_UNDYING) {
                InvUtils.swapWithOffhand(result.slot());
            }

            ticks = 0;
            return;
        }

        ticks++;

        // Current item
        currentItem = preferredItem.get();

        if (rightGapple.get()) {
            if (swordGapple.get() && mc.player.getMainHandItem().is(ItemTags.SWORDS)) {
                if (rightClick) currentItem = Hold.Gapple;
            }

            if (!swordGapple.get() && rightClick) {
                currentItem = Hold.Gapple;
            }
        }

        if (mc.player.getMainHandItem().getItem() != currentItem.item) {
            if (!locked) {
                if (ticks >= switchDelay.get()) {
                    if (!item.found()) {
                        warn("Chosen item not found!");
                        return;
                    }

                    InvUtils.move(item.slot(), InvUtils.OFFHAND);
                }
            }
        }
    }

    @EventHandler
    private void onMouse(MouseClickEvent event) {
        rightClick = (event.getButton() == InputConstants.KEY_RIGHT);
    }

    public enum Hold {
        Gapple(Items.ENCHANTED_GOLDEN_APPLE),
        Shield(Items.SHIELD),
        Crystal(Items.END_CRYSTAL);

        final Item item;

        Hold(Item item) {
            this.item = item;
        }
    }
}
