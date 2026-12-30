/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.events;

import com.github.yager400.loginto.common.players.Sessions;
import com.github.yager400.neologinto.NeoLoginTo;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;
import com.github.yager400.neologinto.playerutils.Messages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class CancelledEvents {

    private static boolean isNotLogged(Entity entity) {
        return entity instanceof ServerPlayer player && !Sessions.isPlayerLogged(player.getUUID());
    }

    private static void cancelIfNotLogged(ICancellableEvent event, Entity entity) {
        if (isNotLogged(entity)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        cancelIfNotLogged(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        cancelIfNotLogged(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onBlockBreak(BreakBlockEvent event) {
        cancelIfNotLogged(event, event.getPlayer());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        cancelIfNotLogged(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        cancelIfNotLogged(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        cancelIfNotLogged(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        cancelIfNotLogged(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onMount(EntityMountEvent event) {
        if (event.isMounting()) {
            cancelIfNotLogged(event, event.getEntityMounting());
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer player && isNotLogged(player)) {
            player.closeContainer();
        }
    }

    @SubscribeEvent
    public static void onPickup(ItemEntityPickupEvent.Pre event) {
        if (isNotLogged(event.getPlayer())) {
            event.setCanPickup(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (isNotLogged(player)) {
            event.setCanceled(true);
            Messages.player.sendMessage(NeoLoginTo.getMessageReader().getString(MessagesKeys.DURINGLOGIN_CHATTINGBEFORELOGIN), player, null);
        }
    }
}
