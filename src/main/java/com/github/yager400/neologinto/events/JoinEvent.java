/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.events;

import com.github.yager400.loginto.common.players.Sessions;
import com.github.yager400.loginto.common.players.Tries;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.Scheduler;
import com.github.yager400.neologinto.fileskeys.ConfigKeys;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import com.github.yager400.neologinto.playerutils.PlayerStatus;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class JoinEvent {

    @SubscribeEvent
    public static void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
        ServerPlayer player = event.getEntity();

        PlayerStatus.setPlayerAsNotLogged(player);

        if (NeoLoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_SESSIONS_ENABLED)) {
            if (NeoLoginTo.getDatabase().databaseContainsPlayer(player.getUUID()) && !NeoLoginTo.getDatabase().isSessionEndedOrInvalid(player.getUUID(), player.getIpAddress())) {
                PlayerStatus.setPlayerAsLogged(player);
                Messages.player.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.SESSIONS_LOGGEDINWITHSESSION), player, null);
                return;
            }
        }

        Tries.addPlayer(player.getUUID());
        int timeout = NeoLoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_PASSWORD_AUTHENTICATIONTIMEOUT);
        if (timeout > 0) {
            Scheduler.runLater(task -> {
                if (!Sessions.isPlayerLogged(player.getUUID())) {
                    player.connection.disconnect(
                            Component.literal(Messages.getLegacyString(NeoLoginTo.getMessageReader().getString(MessagesKeys.DURINGLOGIN_KICKEDFORLONGWAITING)))
                    );
                }
            }, timeout * 20L);
        }

        if (!NeoLoginTo.getDatabase().databaseContainsPlayer(player.getUUID())) {
            JoinUtils.sendRegisterPrompt(player);
        } else {
            Scheduler.runTimer(task -> {
                boolean isPlayerOnline = NeoLoginTo.getServer().getPlayerList().getPlayer(player.getUUID()) != null;
                if (Sessions.isPlayerLogged(player.getUUID()) || !isPlayerOnline) {
                    task.cancel();
                    return;
                }
                Messages.player.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.LOGIN_LOGINPROMPT), player, null);
            }, 20, 80);
        }
    }

    protected static class JoinUtils {
        public static void sendRegisterPrompt(ServerPlayer player) {
            String message = (NeoLoginTo.getConfigReader().getString(ConfigKeys.SETTINGS_PASSWORD_REQUIREDCHARACTERS).isEmpty())
                    ? NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_REGISTERPROMPT)
                    : NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_REGISTERPROMPTREQUIRECHARACTERS);

            message += (NeoLoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_SHOWWATERMARK))
                    ? "<grey> - Service offered by LoginTo on Modrinth"
                    : "";

            final String finalMessage = message;
            Scheduler.runTimer(task -> {
                boolean isPlayerOnline = NeoLoginTo.getServer().getPlayerList().getPlayer(player.getUUID()) != null;
                if (Sessions.isPlayerLogged(player.getUUID()) || !isPlayerOnline) {
                    task.cancel();
                    return;
                }
                if (!NeoLoginTo.getConfigReader().getString(ConfigKeys.SETTINGS_PASSWORD_REQUIREDCHARACTERS).isEmpty()) {
                    HashMap<String, String> placeholders = new HashMap<>();
                    placeholders.put("%characters%", NeoLoginTo.getConfigReader().getString(ConfigKeys.SETTINGS_PASSWORD_REQUIREDCHARACTERS));
                    Messages.player.sendMessage(finalMessage, player, placeholders);
                } else {
                    Messages.player.sendMessage(finalMessage, player, null);
                }
            }, 20, 80);
        }
    }

}
