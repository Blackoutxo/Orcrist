/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.systems.modules.combat;

import me.blackout.orcrist.eventBus.EventHandler;
import me.blackout.orcrist.events.PacketEvent;
import me.blackout.orcrist.events.TickEvent;
import me.blackout.orcrist.settings.*;
import me.blackout.orcrist.systems.modules.Category;
import me.blackout.orcrist.systems.modules.Module;
import me.blackout.orcrist.utils.player.FindItemResult;
import me.blackout.orcrist.utils.player.InvUtils;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;

public class AutoTotem extends Module {

    public final Setting<Mode> mode = add(new EnumSetting.Builder<Mode>()
            .name("Mode")
            .description("How to hold the totem.")
            .defaultValue(Mode.Strict)
            .build()
    );

    public final Setting<Integer> health = add(new IntSetting.Builder()
            .name("Health")
            .description("Minimum amount of health to equip totem.")
            .visible(() -> mode.get() == Mode.Smart)
            .defaultValue(10)
            .minValue(5)
            .maxValue(36)
            .build()
    );

    public final Setting<Boolean> closeScreen = add(new BoolSetting.Builder()
            .name("Close Screen")
            .description("Closes screen on totem pop.")
            .defaultValue(true)
            .build()
    );

    public final Setting<Boolean> reSwap = add(new BoolSetting.Builder()
            .name("Re Swap")
            .description("Re swaps totem in an interval of time.")
            .defaultValue(false)
            .build()
    );

    public final Setting<Integer> delay = add(new IntSetting.Builder()
            .name("Delay")
            .description("Delay between action.")
            .visible(reSwap::get)
            .defaultValue(0)
            .minValue(0)
            .maxValue(10)
            .build()
    );

    private boolean override;
    private int coolDown, ticks;

    public AutoTotem() {
        super(Category.Combat, "Auto Totem", "Totem go pop pop.");
    }

    @Override
    public void onActivate() {
        coolDown = 0;
        ticks = 0;
        override = true;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.level == null) return;

        FindItemResult totem = InvUtils.find(Items.TOTEM_OF_UNDYING);

        if (coolDown > 0) { coolDown--; return; }
        if (mc.gui.screen() instanceof CreativeModeInventoryScreen) return;
        if (!mc.player.containerMenu.getCarried().isEmpty()) return;

        Module offhand = new Offhand();

        if (offhand.isActive() && smartCheck()) {
            if (Offhand.Instance.swap()) coolDown = delay.get();
            return;
        }

        if (reSwap.get()) {
            if (ticks > 0) ticks--;
            else { ticks = delay.get(); override = true; }
        }

        boolean inOffhand = InvUtils.getOffhand().is(Items.TOTEM_OF_UNDYING);

        if (inOffhand && !override) return;
        if (!totem.found()) return;

        if (InvUtils.swapWithOffhand(totem.slot())) coolDown = delay.get();
        override = false;
    }

    private boolean smartCheck() {
        if (mc.player.isFallFlying()) return false;
        if (latency() >= 125) return false;

        float health1 = mc.player.getHealth() + mc.player.getAbsorptionAmount();

        if (Offhand.Instance.mode.get() == Offhand.Hold.Simple)
            return health1 <= health.get();

        if (health1 >= 10f) return false;
        if (mc.player.fallDistance > 3 && health1 - mc.player.fallDistance * 0.2 >= 2) return false;

        return health1 - damage() > 2f;
     }

     private double damage() {
        double damage = 85;

         Difficulty difficulty = mc.level.getDifficulty();
         if (difficulty == Difficulty.EASY) damage = damage * 0.5 + 1;
         else if (difficulty == Difficulty.HARD) damage *= 1.5;

         var resistance = mc.player.getEffect(MobEffects.RESISTANCE);
         if (resistance != null) {
             double factor = 1 - (resistance.getAmplifier() + 1) * 0.92;
             if (factor <= 0) return 0;
             damage *= factor;
         }

         double armor = mc.player.getArmorValue();
         double toughness = mc.player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
         double f = 2 + toughness / 4;
         double g = Math.max(armor * 0.2, Math.min(20, armor - damage / f));

         return damage * (1 - g /25);
     }

     private long latency() {
        var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? 0 : info.getLatency();
     }

    @EventHandler
    private void onPacketSent(PacketEvent.Receive event) {
        if (mc.player == null || mc.level == null) return;
        if (!(event.packet instanceof ClientboundEntityEventPacket packet)) return;
        if (packet.getEventId() != 35 || packet.getEntity(mc.level) != mc.player) return;

        override = true;

        if (mc.player.containerMenu == mc.player.inventoryMenu) return;
        if (closeScreen.get()) mc.player.closeContainer();

        if (InvUtils.getMainHand().is(Items.TOTEM_OF_UNDYING)) InvUtils.getMainHand().shrink(1);
        else if (InvUtils.getOffhand().is(Items.TOTEM_OF_UNDYING)) InvUtils.getOffhand().shrink(1);
    }

    public enum Mode {
        Strict,
        Smart
    }
}
