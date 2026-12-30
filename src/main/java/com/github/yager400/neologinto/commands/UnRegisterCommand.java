/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.commands;

import com.github.yager400.loginto.common.api.EventDispatcher;
import com.github.yager400.loginto.common.utils.WebHooks;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.Scheduler;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import com.mojang.brigadier.Command;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.players.NameAndId;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class UnRegisterCommand {

    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("unregister")
                        .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_ADMIN)))
                        .then(Commands.argument("username", StringArgument.string())
                                .executes(context -> {
                                    String username = StringArgument.getString(context, "username");

                                    if (context.getSource().getPlayer() != null) {
                                        if (context.getSource().getPlayer().getName().getString().equals(username)) {
                                            Messages.sender.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.UNREGISTER_CANNOTUNREGISTERYOURSELF), context.getSource(), null);
                                            return Command.SINGLE_SUCCESS;
                                        }
                                    }

                                    CompletableFuture.runAsync(() -> {
                                        Messages.sender.sendMessage(UnRegisterCommand.handleUnregister(context.getSource(), username), context.getSource(), null);
                                    });

                                    return Command.SINGLE_SUCCESS;
                                })
                        )
        );
    }

    public static String handleUnregister(CommandSourceStack source, String username) {
        Optional<NameAndId> target =  NeoLoginTo.getServer().services().nameToIdCache().get(username);
        if (target.isEmpty() || NeoLoginTo.getDatabase().playerHaveRecord(target.get().id(), "uuid")) {
            return NeoLoginTo.getMessageReader().getString(MessagesKeys.UNREGISTER_INVALIDPLAYER);
        }

        NeoLoginTo.getDatabase().removePlayerRecord(target.get().id());

        ServerPlayer targetPlayer = NeoLoginTo.getServer().getPlayerList().getPlayer(target.get().id());
        if (targetPlayer != null) {
            NeoLoginTo.getServer().execute(() -> {
                targetPlayer.connection.disconnect(
                        Component.literal(Messages.getLegacyString(NeoLoginTo.getMessageReader().getString(MessagesKeys.UNREGISTER_UNREGISTERSUCCESS)))
                );
            });
        }

        if (source.getPlayer() != null) {
            ServerPlayer player = source.getPlayer();
            WebHooks.sendUnRegisterWebhook(player.getName().getString(), player.getUUID(), target.get().name(), target.get().id());
            EventDispatcher.callPlayerAccountDeletionEvent(target.get().id(), player.getUUID());
        } else {
            WebHooks.sendUnRegisterWebhook("Console", new UUID(0L, 0L), target.get().name(), target.get().id());
            EventDispatcher.callPlayerAccountDeletionEvent(target.get().id(), new UUID(0L, 0L));
        }

        return NeoLoginTo.getMessageReader().getString(MessagesKeys.UNREGISTER_ADMINUNREGISTERSUCCESS);
    }

}
