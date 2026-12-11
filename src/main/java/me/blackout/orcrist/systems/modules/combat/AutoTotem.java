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

public class AutoTotem extends Module {

    public final Setting<Mode> mode = add(new EnumSetting.Builder<Mode>()
            .name("Mode")
            .description("Which mode to utlitze for protecting the player.")
            .defaultValue(Mode.Smart)
            .build()
    );

    public final Setting<Boolean> closeScreen = add(new BoolSetting.Builder()
            .name("Close Screen")
            .description("Closes screen on totem pop.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Integer> delay = add(new IntSetting.Builder()
            .name("Delay")
            .description("Delay between action.")
            .visible(closeScreen::get)
            .defaultValue(0)
            .minValue(0)
            .maxValue(10)
            .build()
    );

    private boolean override;
    private int selectedSlot = 0;
    private int delayTick = 0;

    public AutoTotem() {
        super(Category.Combat, "Auto Totem", "Totem go pop pop.");
    }

    public enum Mode {
        Smart,
        Strict
    }
}
