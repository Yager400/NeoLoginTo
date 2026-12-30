/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.mixin;

import com.github.yager400.loginto.common.players.Sessions;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class PreLoginPacketMixin {

    @Shadow public ServerPlayer player;

    private boolean neologinto$shouldBlock() {
        return player.level().getServer().isSameThread()
                && !Sessions.isPlayerLogged(player.getUUID());
    }

    @Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
    private void neologinto$move(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        if (!neologinto$shouldBlock()) return;

        double x = player.getX(), y = player.getY(), z = player.getZ();
        if (packet.getX(x) == x && packet.getY(y) == y && packet.getZ(z) == z) return;

        player.connection.teleport(x, y, z, packet.getYRot(player.getYRot()), packet.getXRot(player.getXRot()));
        ci.cancel();
    }

    @Inject(method = "handleContainerClick", at = @At("HEAD"), cancellable = true)
    private void neologinto$click(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (!neologinto$shouldBlock()) return;
        player.containerMenu.sendAllDataToRemote();
        ci.cancel();
    }

    @Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
    private void neologinto$creative(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        if (!neologinto$shouldBlock()) return;
        player.containerMenu.sendAllDataToRemote();
        ci.cancel();
    }

    @Inject(method = "handleSetCarriedItem", at = @At("HEAD"), cancellable = true)
    private void neologinto$heldSlot(ServerboundSetCarriedItemPacket packet, CallbackInfo ci) {
        if (!neologinto$shouldBlock()) return;
        player.connection.send(new ClientboundSetHeldSlotPacket(player.getInventory().getSelectedSlot()));
        ci.cancel();
    }

    @Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
    private void neologinto$drop(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        if (!neologinto$shouldBlock()) return;

        var action = packet.getAction();
        if (action == ServerboundPlayerActionPacket.Action.DROP_ITEM
                || action == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS
                || action == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
            player.containerMenu.sendAllDataToRemote();
            ci.cancel();
        }
    }
}
