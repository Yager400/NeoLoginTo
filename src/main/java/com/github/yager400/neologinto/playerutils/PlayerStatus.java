/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.playerutils;

import com.github.yager400.loginto.common.players.Sessions;
import com.github.yager400.loginto.common.players.Tries;
import com.github.yager400.neologinto.NeoLoginTo;
import net.minecraft.server.level.ServerPlayer;

public class PlayerStatus {

    public static void setPlayerAsLogged(ServerPlayer player) {
        Sessions.addPlayer(player.getUUID());

        Tries.removePlayer(player.getUUID());

        // Update the player's name since it might be null
        NeoLoginTo.getDatabase().updateUsername(player.getUUID(), player.getName().getString());
    }

    public static void setPlayerAsNotLogged(ServerPlayer player) {
        Sessions.removePlayer(player.getUUID());

        Tries.removePlayer(player.getUUID());
    }

}
