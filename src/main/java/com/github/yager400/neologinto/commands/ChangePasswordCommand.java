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
import com.github.yager400.loginto.libs.googleauth.GoogleAuthenticator;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.fileskeys.ConfigKeys;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import com.mojang.brigadier.Command;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class ChangePasswordCommand {

    // A single greedy argument, so that passwords with symbols don't need quotes
    private static final String ARGS = "newPassword> <otp_code/old_password";

    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("changepassword")
                        .then(Commands.argument(ARGS, StringArgument.greedyString())
                                .executes(context -> handleCommand(
                                        context.getSource(),
                                        StringArgument.getString(context, ARGS)
                                ))
                        )
        );
    }

    private static int handleCommand(CommandSourceStack source, String input) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            Messages.sender.sendMessage("<red>Not a player", source, null);
            return Command.SINGLE_SUCCESS;
        }

        String[] args = input.split(" ");
        if (args.length != 2) {
            Messages.sender.sendMessage("<red>Usage: /changepassword \\<newPassword> \\<otp_code/old_password>", source, null);
            return Command.SINGLE_SUCCESS;
        }

        // If the player is logged, they already have an account
        if (Sessions.isPlayerLogged(player.getUUID())) {
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.LOGIN_ALREADYLOGGEDIN), source, null);
            return Command.SINGLE_SUCCESS;
        }

        CompletableFuture.runAsync(() -> handleChangePassword(source, player, args[0], args[1]));
        return Command.SINGLE_SUCCESS;
    }

    private static void handleChangePassword(CommandSourceStack source, ServerPlayer player, String newPassword, String verification) {
        char[] characters = NeoLoginTo.getConfigReader().getString(ConfigKeys.SETTINGS_PASSWORD_REQUIREDCHARACTERS).toCharArray();
        if (characters.length > 0 && !SecurityUtils.PasswordSecurity.doesIncludeReqChars(newPassword, characters)) {
            HashMap<String, String> placeholders = new HashMap<>();
            placeholders.put("%charactes%", new String(characters));
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_NOREQUIREDCHARACTERSERROR), source, placeholders);
            return;
        }

        int min = NeoLoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_PASSWORD_PASSWORDLENGTH_MIN);
        int max = NeoLoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_PASSWORD_PASSWIRDLENGTH_MAX);
        if (!SecurityUtils.PasswordSecurity.matchesLengthRequirement(newPassword, min, max)) {
            HashMap<String, String> placeholders = new HashMap<>();
            placeholders.put("%min_length%", String.valueOf(min));
            placeholders.put("%max_length%", String.valueOf(max));
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_PASSWORDLENGTHERROR), source, placeholders);
            return;
        }

        if (NeoLoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_PASSWORD_DECLINEONCOMMONPASSWORD)) {
            if (SecurityUtils.PasswordSecurity.isCommon(newPassword, FMLPaths.CONFIGDIR.get().resolve("loginto"), player.getName().getString())) {
                Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_PASSWORDISTOOSIMPLE), source, null);
                return;
            }
        }

        if (!NeoLoginTo.getDatabase().databaseContainsPlayer(player.getUUID())) {
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_NOTREGISTERED), source, null);
            return;
        }

        if (!NeoLoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_OTP_ENABLED)) {
            handleLegacyChangePass(source, player, newPassword, verification);
        } else {
            handleOTPChangePass(source, player, newPassword, verification);
        }
    }

    private static void handleLegacyChangePass(CommandSourceStack source, ServerPlayer player, String newPassword, String oldPassword) {
        if (NeoLoginTo.getDatabase().isPasswordCorrect(player.getUUID(), oldPassword)) {
            updatePassword(source, player, newPassword);
        } else {
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_LEGACY_WRONGOLDPASSWORD), source, null);
        }
    }

    private static void handleOTPChangePass(CommandSourceStack source, ServerPlayer player, String newPassword, String otpCodeStr) {
        int otpCode;
        try {
            otpCode = Integer.parseInt(otpCodeStr);
        } catch (NumberFormatException e) {
            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_WRONGOTPCODE), source, null);
            return;
        }

        try {
            GoogleAuthenticator googleAuthenticator = new GoogleAuthenticator();
            String secret = NeoLoginTo.getDatabase().getSecret(player.getUUID());
            if (secret == null || secret.isEmpty()) {
                Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_NOOTPCODEFOUND), source, null);
                return;
            }

            if (googleAuthenticator.authorize(secret, otpCode)) {
                updatePassword(source, player, newPassword);
            } else {
                Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_WRONGOTPCODE), source, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void updatePassword(CommandSourceStack source, ServerPlayer player, String newPassword) {
        NeoLoginTo.getDatabase().updatePassword(player.getUUID(), newPassword);
        Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.CHANGEPASSWORD_PASSWORDCHANGED), source, null);
        String hashedPassword = SecurityUtils.Hashing.hashString(newPassword);
        NeoLoginTo.getServer().execute(() ->
                EventDispatcher.callPlayerChangePasswordEvent(player.getUUID(), hashedPassword)
        );
    }

}