/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.commands;

import com.github.yager400.neologinto.ModSetup;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.playerutils.Messages;
import com.mojang.brigadier.Command;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.io.File;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class NeoLoginToCommand {

    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("neologinto")
                        .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_ADMIN)))
                        .executes(context -> sendHelp(context.getSource()))
                        .then(Commands.literal("help")
                                .executes(context -> sendHelp(context.getSource()))
                        )
                        .then(Commands.literal("reload")
                                .executes(context -> handleReload(context.getSource()))
                        )
        );
    }

    private static int sendHelp(CommandSourceStack source) {
        Messages.sender.sendMessage("<gold>NeoLoginTo admin command arguments\n" +
                        "-----\n" +
                        "<green>help <gold>Shows this message\n" +
                        "<green>reload <gold>Reload the mod's file configurations\n" +
                        "-----",
                source,
                null
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int handleReload(CommandSourceStack source) {
        try {
            NeoLoginTo.getConfigReader().close();
            NeoLoginTo.getMessageReader().close();
            NeoLoginTo.getWebhookReader().close();

            File dataFolder = NeoLoginTo.getDataDirectory().toFile();
            NeoLoginTo.configReader = ModSetup.getYamlRead(new File(dataFolder, "config.yml"));
            NeoLoginTo.messageReader = ModSetup.getYamlRead(new File(dataFolder, "messages.yml"));
            NeoLoginTo.webhookReader = ModSetup.getYamlRead(new File(dataFolder, "webhooks.yml"));

            NeoLoginTo.getDatabase().close();
            NeoLoginTo.database = ModSetup.initDatabase(NeoLoginTo.getConfigReader());

            Messages.sender.sendMessage("<green>Files and database reloaded!", source, null);
        } catch (Exception e) {
            e.printStackTrace();
            Messages.sender.sendMessage("<red>An error has occurred", source, null);
        }
        return Command.SINGLE_SUCCESS;
    }

}