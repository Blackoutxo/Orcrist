/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.events;

import me.blackout.orcrist.eventBus.Cancellable;
import net.minecraft.network.chat.Component;

public class ReceiveMessageEvent extends Cancellable {
    public static ReceiveMessageEvent INSTANCE = new ReceiveMessageEvent();
    public Component message;

    public static ReceiveMessageEvent get(Component message) {
        INSTANCE.reset();
        INSTANCE.message = message;
        return INSTANCE;
    }

    public String getMessage() {
        return message.toString();
    }
}
