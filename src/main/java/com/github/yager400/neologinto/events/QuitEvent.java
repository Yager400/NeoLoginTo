/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.events;

import com.github.yager400.loginto.common.players.Sessions;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.fileskeys.ConfigKeys;
import com.github.yager400.neologinto.playerutils.PlayerStatus;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class QuitEvent {

    @SubscribeEvent
    public static void onQuit(PlayerEvent.PlayerLoggedOutEvent event) {

        ServerPlayer player = event.getEntity();

        if (NeoLoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_SESSIONS_ENABLED)) {
            if (Sessions.isPlayerLogged(player.getUUID())) {
                NeoLoginTo.getDatabase().updateSession(
                        player.getUUID(),
                        player.getIpAddress(),
                        NeoLoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_SESSIONS_SESSIONDURATION) * 60 * 60
                );
            }
        }

        PlayerStatus.setPlayerAsNotLogged(player);
    }

}
