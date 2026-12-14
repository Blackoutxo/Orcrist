/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.systems.modules.combat;

import me.blackout.orcrist.settings.BoolSetting;
import me.blackout.orcrist.settings.EnumSetting;
import me.blackout.orcrist.settings.IntSetting;
import me.blackout.orcrist.settings.Setting;
import me.blackout.orcrist.systems.modules.Category;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.utils.player.FindItemResult;
import me.blackout.orcrist.utils.player.InvUtils;
import net.minecraft.world.item.Items;

public class Offhand extends Module {

    public final Setting<Hold> mode = add(new EnumSetting.Builder<Hold>()
            .name("Item")
            .description("Which item to hold.")
            .defaultValue(Hold.Smart)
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

    public Offhand() {
        super(Category.Combat, "OffHand", "Holds necessity in offhand.");
        Instance = this;
    }

    public boolean swap() {
        if (!isActive() || mc.player == null) return false;
        FindItemResult crystal = InvUtils.find(Items.END_CRYSTAL);

        if (InvUtils.testInOffhand(Items.END_CRYSTAL) || InvUtils.testInMainHand(Items.END_CRYSTAL)) return false;

        return crystal.found() && InvUtils.swapWithOffhand(crystal.slot());
    }

    public enum Hold {
        Simple,
        Smart,
        Gapple,
        Shield,
        Crystal,
    }
}
