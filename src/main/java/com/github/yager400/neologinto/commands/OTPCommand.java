/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.commands;

import com.github.yager400.loginto.common.utils.OTPCodeUtils;
import com.github.yager400.loginto.libs.googleauth.GoogleAuthenticatorKey;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import com.mojang.brigadier.Command;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class OTPCommand {

    private static final Set<UUID> alertedPlayers = new HashSet<>();

    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("otp")
                        .executes(context -> handleCommand(context.getSource()))
        );
    }

    private static int handleCommand(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            Messages.sender.sendMessage("<red>Not a player", source, null);
            return Command.SINGLE_SUCCESS;
        }

        String storedSecret = NeoLoginTo.getDatabase().getSecret(player.getUUID());
        if (storedSecret != null && !storedSecret.isEmpty()) {
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.OTP_OTPALREADYCREATED), source, null);
            return Command.SINGLE_SUCCESS;
        }

        // The first execution only shows the warning, the second one creates the code
        if (alertedPlayers.add(player.getUUID())) {
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.OTP_URL_OTPALERTURL), source, null);
            return Command.SINGLE_SUCCESS;
        }
        alertedPlayers.remove(player.getUUID());

        GoogleAuthenticatorKey key = OTPCodeUtils.getRandomKey();
        NeoLoginTo.getDatabase().updateSecret(player.getUUID(), key.getKey());

        String otpData = OTPCodeUtils.getOtpUrl(player.getName().getString(), "LoginTo-AUTH", key);

        HashMap<String, String> placeholders = new HashMap<>();
        placeholders.put("%otp_url%", OTPCodeUtils.getQRCodeServerUrl(otpData));
        Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.OTP_URL_OTPSENDURL), source, placeholders);

        return Command.SINGLE_SUCCESS;
    }

}