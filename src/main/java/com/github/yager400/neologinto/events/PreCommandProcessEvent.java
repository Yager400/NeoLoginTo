/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.events;

import com.github.yager400.loginto.common.players.Sessions;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.CommandEvent;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class PreCommandProcessEvent {

    @SubscribeEvent
    public static void onCommand(CommandEvent event) {
        ServerPlayer player = event.getExecutionContext().getPlayer();

        if (player == null || Sessions.isPlayerLogged(player.getUUID())) {
            return;
        }

        String message = event.getParseResults().commandString().trim();
        if (message.startsWith("/")) {
            message = message.substring(1);
        }

        String command = message.split(" ")[0];

        if (!command.equals("login") && !command.equals("register") && !command.equals("changepassword")) {
            event.setCanceled(true);
            Messages.player.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.DURINGLOGIN_EXECUTECOMMANDPRELOGIN), player, null);
        }
    }
}
