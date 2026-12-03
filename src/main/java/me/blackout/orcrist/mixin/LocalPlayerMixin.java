/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.mixin;

import me.blackout.orcrist.utils.player.Rotations;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Unique private boolean orcrist$swapped;
    @Unique private float orcrist$yaw, orcrist$pitch;

    @Inject(method = "sendPosition", at = @At("HEAD"))
    public void orcrist$Pre(CallbackInfo ci) {
        Rotations.Rotation r = Rotations.getPacketRot();

        if (r == null) return;

        LocalPlayer player = (LocalPlayer) (Object) this;
        orcrist$yaw = player.getYRot();
        orcrist$pitch = player.getXRot();

        player.setYRot(r.yaw());
        player.setXRot(r.pitch());

        orcrist$swapped = true;
    }

    @Inject(method = "sendPosition", at = @At("RETURN"))
    public void orcrist$Post(CallbackInfo ci) {
        if (orcrist$swapped) {
            LocalPlayer player = (LocalPlayer) (Object) this;
            player.setYRot(orcrist$yaw);
            player.setXRot(orcrist$pitch);
            orcrist$swapped = false;
        }
        Rotations.tick();
    }
}
