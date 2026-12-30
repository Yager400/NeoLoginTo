/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto;

import com.github.yager400.loginto.common.api.ApiUtils;
import com.github.yager400.loginto.common.data.database.Database;
import com.github.yager400.loginto.common.data.files.WebhookKeys;
import com.github.yager400.loginto.common.data.files.YamlReader;
import com.github.yager400.loginto.common.utils.LoggingUtils;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod(NeoLoginTo.modID)
public class NeoLoginTo {

    public static final String modID = "neologinto";
    public static NeoLoginTo instance;
    public static final Logger logger = LogUtils.getLogger();
    public static Database database;
    public static final Path dataDirectory = FMLPaths.MODSDIR.get().resolve(modID);
    public static YamlReader configReader;
    public static YamlReader messageReader;
    public static YamlReader webhookReader;
    public static IEventBus modEventBus;
    public static ModContainer modContainer;
    public static MinecraftServer server;

    public NeoLoginTo(IEventBus modEventBus, ModContainer modContainer) {
        NeoLoginTo.instance = this;
        NeoLoginTo.modEventBus = modEventBus;
        NeoLoginTo.modContainer = modContainer;
        NeoLoginTo.getDataDirectory();
        LoggingUtils.init(java.util.logging.Logger.getLogger(NeoLoginTo.getLogger().getName()));
        ModSetup.saveFiles();

        ModSetup.UpdateUtils.checkForFileUpdates();

        configReader = ModSetup.getYamlRead(new File(dataDirectory.toFile(), "config.yml"));
        messageReader = ModSetup.getYamlRead(new File(dataDirectory.toFile(), "messages.yml"));
        webhookReader = ModSetup.getYamlRead(new File(dataDirectory.toFile(), "webhooks.yml"));

        NeoLoginTo.database = ModSetup.initDatabase(configReader);

        ModSetup.setWebhookUrl(webhookReader.getString(WebhookKeys.DISCORDWEBHOOKURL));

        ModSetup.initializeCommands();
        ModSetup.initializeListeners();

        NeoForge.EVENT_BUS.register(this);

        //ModSetup.UpdateUtils.startUpdateCheckerCycle();
        ApiUtils.initApi(database);
    }

    public static NeoLoginTo getInstance() {
        return instance;
    }

    public static Logger getLogger() {
        return logger;
    }

    public static Path getDataDirectory() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (Exception e) {
            LoggingUtils.throwable("Cannot create data directory!", e);
        }
        return dataDirectory;
    }

    public static YamlReader getConfigReader() {
        return configReader;
    }

    public static YamlReader getMessageReader() {
        return messageReader;
    }

    public static YamlReader getWebhookReader() {
        return webhookReader;
    }

    public static IEventBus getModEventBus() {
        return modEventBus;
    }

    public static ModContainer getModContainer() {
        return modContainer;
    }

    public static Database getDatabase() {
        return database;
    }

    public static MinecraftServer getServer() {
        return server;
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        NeoLoginTo.server = event.getServer();
        //System.out.println("========== SERVER STARTING ==========");
    }
}
