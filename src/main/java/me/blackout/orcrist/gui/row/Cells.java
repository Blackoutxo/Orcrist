/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.row;

import me.blackout.orcrist.gui.row.settings.*;
import me.blackout.orcrist.gui.widget.WTable;
import me.blackout.orcrist.gui.widget.Widget;
import me.blackout.orcrist.settings.*;
import me.blackout.orcrist.systems.modules.Module;

public class Cells {
    private Cells() {}

    public static void fill(WTable table, Module module) {
        KeybindSetting keyBind = null;

        for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof KeybindSetting k && k.name.startsWith("Key Bind")) {
                keyBind = k;
                continue;
            }

            Widget cell = create(setting);
            if (cell != null) table.add(setting.name, cell);
        }

        //if (keyBind != null) table.add(keyBind.name, );
    }

    private static Widget create(Setting<?> s) {
        return null;
    }
}