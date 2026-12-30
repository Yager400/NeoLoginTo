/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.commands;

import com.github.yager400.loginto.common.api.EventDispatcher;
import com.github.yager400.loginto.common.players.Sessions;
import com.github.yager400.loginto.common.utils.SecurityUtils;
import com.github.yager400.loginto.common.utils.WebHooks;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.Scheduler;
import com.github.yager400.neologinto.fileskeys.ConfigKeys;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import com.github.yager400.neologinto.playerutils.PlayerStatus;
import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class RegisterCommand {

    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("register")
                        .then(Commands.argument("password", StringArgument.string())
                            .then(Commands.argument("confirm_password", StringArgument.string())
                                .executes(context -> {
                                    try {
                                        context.getSource().getPlayerOrException();
                                    } catch (Exception e) {
                                        Messages.sender.sendMessage("<red>Not a player", context.getSource(), null);
                                        return Command.SINGLE_SUCCESS;
                                    }

                                    ServerPlayer player = context.getSource().getPlayerOrException();

                                    String password = StringArgument.getString(context, "password");
                                    String confirmPassword = StringArgument.getString(context, "confirm_password");

                                    CompletableFuture.runAsync(() -> {
                                        Messages.sender.sendMessage(RegisterCommand.handleRegistration(player, password, confirmPassword), context.getSource(), null);
                                    });

                                    return Command.SINGLE_SUCCESS;
                                })
                        )
        ));
    }

    public static String handleRegistration(ServerPlayer player, String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_PASSWORDCONFIRMATIONMISMATCH);
        }

        // If the player is logged, they already have an account
        if (Sessions.isPlayerLogged(player.getUUID())) {
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_ALREADYREGISTERED);
        }

        char[] characters = NeoLoginTo.getConfigReader().getString(ConfigKeys.SETTINGS_PASSWORD_REQUIREDCHARACTERS).toCharArray();
        if (characters.length > 0 && !SecurityUtils.PasswordSecurity.doesIncludeReqChars(password, characters)) {
            HashMap<String, String> placeholders = new HashMap<>();
            placeholders.put("%characters%", new String(characters));;
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_NOREQUIREDCHARACTERERROR);
        }

        int min = NeoLoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_PASSWORD_PASSWORDLENGTH_MIN);
        int max = NeoLoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_PASSWORD_PASSWIRDLENGTH_MAX);
        if (!SecurityUtils.PasswordSecurity.matchesLengthRequirement(password, min, max)) {
            HashMap<String, String> placeholders = new HashMap<>();
            placeholders.put("%min_length%", String.valueOf(min));
            placeholders.put("%max_length%", String.valueOf(max));
            return Messages.formatMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_PASSWORDLENGTHERROR), placeholders);
        }

        if (NeoLoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_PASSWORD_DECLINEONCOMMONPASSWORD)) {
            if (SecurityUtils.PasswordSecurity.isCommon(password, NeoLoginTo.getDataDirectory(), player.getName().getString())) {
                return NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_PASSWORDISTOOSIMPLE);
            }
        }

        if (NeoLoginTo.getDatabase().databaseContainsPlayer(player.getUUID())) {
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_ALREADYREGISTERED);
        }

        NeoLoginTo.getDatabase().insertPlayer(player.getUUID(), player.getName().getString(), password, "", false, false, false, player.getIpAddress());
        PlayerStatus.setPlayerAsLogged(player);

        WebHooks.sendRegisterWebhook(player.getName().getString(), player.getUUID());

        String hashedPassword = SecurityUtils.Hashing.hashString(password);
        NeoLoginTo.getServer().execute(() -> {
            EventDispatcher.callPlayerRegistrationEvent(player.getUUID(), hashedPassword);
        });
        return NeoLoginTo.getMessageReader().getString(MessagesKeys.REGISTER_REGISTRATIONSUCCESS);
    }


}
