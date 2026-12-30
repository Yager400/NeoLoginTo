/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto;

import com.github.yager400.loginto.common.data.database.Database;
import com.github.yager400.loginto.common.data.database.connectors.MySQLConnector;
import com.github.yager400.loginto.common.data.database.connectors.SQLiteConnector;
import com.github.yager400.loginto.common.data.files.FilesManager;
import com.github.yager400.loginto.common.data.files.YamlReader;
import com.github.yager400.loginto.common.utils.LoggingUtils;
import com.github.yager400.loginto.common.utils.Updates;
import com.github.yager400.loginto.common.utils.WebHooks;
import com.github.yager400.neologinto.fileskeys.ConfigKeys;
import com.github.yager400.neologinto.fileskeys.MessagesKeys;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class ModSetup {

    private static class DatabaseInit {
        public static Database initMySQLDatabase(String host, int port, String username, String password, String database) {

            return new Database(
                    MySQLConnector.getConfig(host, port, username, password, database ),
                    Paths.get(NeoLoginTo.getDataDirectory().toFile().getAbsolutePath()),
                    "mysql"
            );

        }
        public static Database initSQLiteDatabase() {

            return new Database(
                    SQLiteConnector.getConfig(NeoLoginTo.getDataDirectory().toFile()),
                    Paths.get(NeoLoginTo.getDataDirectory().toFile().getAbsolutePath()),
                    "sqlite"
            );

        }
    }

    public static Database initDatabase(YamlReader reader) {
        return (reader.getString(ConfigKeys.DATASTORE_DATABASETYPE).equalsIgnoreCase("sqlite"))
                ? ModSetup.DatabaseInit.initSQLiteDatabase()
                : ModSetup.DatabaseInit.initMySQLDatabase(
                reader.getString(ConfigKeys.DATASTORE_HOST),
                reader.getInt(ConfigKeys.DATASTORE_PORT),
                reader.getString(ConfigKeys.DATASTORE_USER),
                reader.getString(ConfigKeys.DATASTORE_PASSWORD),
                reader.getString(ConfigKeys.DATASTORE_DATABASE)
        );
    }

    public static void saveFiles() {

        FilesManager.makePluginDataFolder(NeoLoginTo.getDataDirectory());
        FilesManager.downloadRockYou(NeoLoginTo.getDataDirectory());

        Map<String, Path> files = new HashMap<>();
        files.put("neoforge-config.yml", Paths.get(NeoLoginTo.getDataDirectory().toFile().getAbsolutePath(), "config.yml"));
        files.put("neoforge-messages.yml", Paths.get(NeoLoginTo.getDataDirectory().toFile().getAbsolutePath(), "messages.yml"));
        files.put("webhooks.yml", Paths.get(NeoLoginTo.getDataDirectory().toFile().getAbsolutePath(), "webhooks.yml"));

        FilesManager.saveFiles(files, false);
    }

    public static void initializeCommands() {

        //NeoForge.EVENT_BUS.addListener(LoginCommand::onCommandRegister);
    }

    public static void initializeListeners() {
        //NeoForge.EVENT_BUS.addListener(JoinEvent::onJoin);
        //NeoForge.EVENT_BUS.addListener(QuitEvent::onQuit);
    }

    public static YamlReader getYamlRead(File file) {
        return new YamlReader(file);
    }

    public static void setWebhookUrl(String url) {
        WebHooks.setWebHookUrl(url);
    }

    public static class UpdateUtils {
        public static void startUpdateCheckerCycle() {
            if (NeoLoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_CHECKFORUPDATES)) {
                Updates.checkForUpdates("1.0.0", updateData -> {
                            LoggingUtils.info("A new update for LoginTo is out! Check it on https://modrinth.com/plugin/login-to \n(This is a periodic message)");
                        },
                        () -> {
                            LoggingUtils.err("Unable to check for updates");
                        });
            }
        }

        public static void checkForFileUpdates() {
            try {
                FilesManager.updateYamlFile(
                        new File(NeoLoginTo.getDataDirectory().toFile(), "config.yml"),
                        "neoforge-config.yml",
                        ConfigKeys.CONFIGVERSION
                );
                FilesManager.updateYamlFile(
                        new File(NeoLoginTo.getDataDirectory().toFile(), "messages.yml"),
                        "neoforge-messages.yml",
                        MessagesKeys.MESSAGESVERSION
                );
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
