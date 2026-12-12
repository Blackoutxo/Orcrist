/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.systems.modules.combat;

import me.blackout.orcrist.settings.EnumSetting;
import me.blackout.orcrist.settings.IntSetting;
import me.blackout.orcrist.settings.Setting;
import me.blackout.orcrist.systems.modules.Category;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.utils.player.FindItemResult;
import me.blackout.orcrist.utils.player.InvUtils;
import net.minecraft.world.item.Items;

public class Offhand extends Module {

    public final Setting<Mode> mode = add(new EnumSetting.Builder<Mode>()
            .name("Mode")
            .description("Smart estimates damages, simple checks health.")
            .defaultValue(Mode.Smart)
            .build()
    );

    public final Setting<Integer> health = add(new IntSetting.Builder()
            .name("Health")
            .description("Minimum till to stop holding offhand item.")
            .visible(() -> mode.get() == Mode.Simple)
            .defaultValue(17)
            .minValue(2)
            .maxValue(36)
            .build()
    );

    public static Offhand Instance;

    public Offhand() {
        super(Category.Combat, "OffHand", "Holds necessity in offhand.");
        Instance = this;
    }

    public boolean swap() {
        if (!isEnabled() || mc.player == null) return false;
        FindItemResult crystal = InvUtils.find(Items.END_CRYSTAL);

        if (InvUtils.testInOffhand(Items.END_CRYSTAL) || InvUtils.testInMainHand(Items.END_CRYSTAL)) return false;

        return crystal.found() && InvUtils.swapWithOffhand(crystal.slot());
    }

    public enum Mode {
        Simple,
        Smart
    }
}
