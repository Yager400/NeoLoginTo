/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.fileskeys;

import com.github.yager400.loginto.common.data.files.ValueKey;

public enum ConfigKeys implements ValueKey {

    CONFIGVERSION                                   ("config-version", "1"),

    DATASTORE_DATABASETYPE                          ("datastore.database-type", "SQLITE"),
    DATASTORE_HOST                                  ("datastore.host", ""),
    DATASTORE_PORT                                  ("datastore.port", 0),
    DATASTORE_DATABASE                              ("datastore.database", ""),
    DATASTORE_USER                                  ("datastore.user", ""),
    DATASTORE_PASSWORD                              ("datastore.password", ""),

    SETTINGS_PASSWORD_REQUIREDCHARACTERS            ("settings.password.required-character", ""),
    SETTINGS_PASSWORD_DECLINEONCOMMONPASSWORD       ("settings.password.decline-on-common-password", true),
    SETTINGS_PASSWORD_PASSWORDLENGTH_MIN            ("settings.password.password-length.min", 8),
    SETTINGS_PASSWORD_PASSWIRDLENGTH_MAX            ("settings.password.password-length.max", 32),
    SETTINGS_PASSWORD_MAXLOGINATTEMPTS              ("settings.password.max-login-attempts", 3),
    SETTINGS_PASSWORD_AUTHENTICATIONTIMEOUT         ("settings.password.authentication-timeout", 0),
    SETTINGS_SESSIONS_ENABLED                       ("settings.sessions.enabled", true),
    SETTINGS_SESSIONS_SESSIONDURATION               ("settings.sessions.session-duration", 24),
    SETTINGS_OTP_ENABLED                            ("settings.otp.enabled", true),
    SETTINGS_CHECKFORUPDATES                        ("settings.check-for-updates", true),
    SETTINGS_SHOWWATERMARK                          ("settings.show-watermark", true);

    private final String s;
    private final Object def;

    ConfigKeys(String s, Object def) {
        this.s = s;
        this.def = def;
    }

    @Override
    public String value() {
        return s;
    }

    @Override
    public Object defaultValue() {
        return def;
    }

}
