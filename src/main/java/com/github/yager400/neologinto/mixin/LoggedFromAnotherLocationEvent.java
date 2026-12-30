/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.mixin;

import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.SocketAddress;

@Mixin(PlayerList.class)
public class LoggedFromAnotherLocationEvent {

    @Inject(method = "canPlayerLogin", at = @At("HEAD"), cancellable = true)
    private void neologinto$rejectSameName(SocketAddress address, NameAndId nameAndId,
                                           CallbackInfoReturnable<Component> cir) {
        PlayerList list = (PlayerList) (Object) this;

        if (list.getPlayerByName(nameAndId.name()) != null) {
            cir.setReturnValue(Component.literal(Messages.getLegacyString(
                    NeoLoginTo.getMessageReader().getString(MessagesKeys.DURINGLOGIN_ANOTHERPLAYERWITHSAMENAME))));
        }
    }

}
