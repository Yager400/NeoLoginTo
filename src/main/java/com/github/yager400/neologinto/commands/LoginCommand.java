/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.commands;

import com.github.yager400.loginto.common.api.EventDispatcher;
import com.github.yager400.loginto.common.players.Sessions;
import com.github.yager400.loginto.common.players.Tries;
import com.github.yager400.loginto.common.utils.SecurityUtils;
import com.github.yager400.loginto.common.utils.WebHooks;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.fileskeys.ConfigKeys;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import com.github.yager400.neologinto.playerutils.PlayerStatus;
import com.mojang.brigadier.Command;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class LoginCommand {

    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("login")
                        .then(Commands.argument("password", StringArgument.string())
                        .executes(context -> {
                            try {
                                context.getSource().getPlayerOrException();
                            } catch (Exception e) {
                                Messages.sender.sendMessage("<red>Not a player", context.getSource(), null);
                                return Command.SINGLE_SUCCESS;
                            }

                            ServerPlayer player = context.getSource().getPlayerOrException();

                            String password = StringArgument.getString(context, "password");

                            CompletableFuture.runAsync(() -> {
                                Messages.sender.sendMessage(LoginCommand.handleLogin(player, password), context.getSource(), null);
                            });

                            return Command.SINGLE_SUCCESS;
                        })
                )
        );
    }

    public static String handleLogin(ServerPlayer player, String password) {
        if (Sessions.isPlayerLogged(player.getUUID())) {
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.LOGIN_ALREADYLOGGEDIN);
        }

        if (!NeoLoginTo.getDatabase().databaseContainsPlayer(player.getUUID())) {
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.LOGIN_NOTREGISTERED);
        }

        if (!NeoLoginTo.getDatabase().isPasswordCorrect(player.getUUID(), password)) {
            int tries = NeoLoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_PASSWORD_MAXLOGINATTEMPTS);
            if (tries > 0) {
                Tries.incrementTries(player.getUUID());
                if (Tries.isPlayerOutOfTries(player.getUUID(), tries)) {
                    NeoLoginTo.getServer().execute(() -> {
                        player.connection.disconnect(
                                Component.literal(Messages.getLegacyString(NeoLoginTo.getMessageReader().getString(MessagesKeys.DURINGLOGIN_KICKEDFORFAILINGTHELOGIN)))
                        );
                    });
                    return null;
                }
            }
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.LOGIN_WRONGPASSWORD);
        }
        PlayerStatus.setPlayerAsLogged(player);

        WebHooks.sendLoginWebhook(player.getName().getString(), player.getUUID());

        String hashedPassword = SecurityUtils.Hashing.hashString(password);
        NeoLoginTo.getServer().execute(() -> {
            EventDispatcher.callPlayerLoginEvent(player.getUUID(), hashedPassword);
        });
        return NeoLoginTo.getMessageReader().getString(MessagesKeys.LOGIN_LOGINSUCCESS);
    }

}
