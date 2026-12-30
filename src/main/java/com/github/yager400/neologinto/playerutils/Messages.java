/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.playerutils;

import com.github.yager400.loginto.libs.kyori.adventure.text.Component;
import com.github.yager400.loginto.libs.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import com.github.yager400.neologinto.NeoLoginTo;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;

public class Messages {

    private static MiniMessage mm = MiniMessage.builder().build();
    private static MinecraftServerAudiences adventure = MinecraftServerAudiences.of(NeoLoginTo.getServer());

    public static String getLegacyString(String string) {
        return LegacyComponentSerializer.legacySection().serialize((Component) mm.deserialize(string));
    }

    public static String formatMessage(String message, Map<String, String> placeholders) {
        String formattedMessage = message;
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                formattedMessage = formattedMessage.replace(entry.getKey(), entry.getValue());
            }
        }
        return formattedMessage;
    }

    public static class player {
        public static void sendMessage(String message, ServerPlayer player, Map<String, String> placeholders) {
            String formattedMessage = formatMessage(message, placeholders);
            adventure.audience(List.of(player)).sendMessage(mm.deserialize(formattedMessage));
        }
    }

    public static class sender {
        public static void sendMessage(String message, CommandSourceStack source, Map<String, String> placeholders) {
            String formattedMessage = formatMessage(message, placeholders);
            adventure.audience(source).sendMessage(mm.deserialize(formattedMessage));
        }
    }

}
