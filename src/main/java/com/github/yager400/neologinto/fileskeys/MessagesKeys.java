/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto.fileskeys;

import com.github.yager400.loginto.common.data.files.ValueKey;

public enum MessagesKeys implements ValueKey {

    MESSAGESVERSION                                         ("messages-version", "1"),

    REGISTER_ALREADYREGISTERED                              ("register.already-registered", "<red>You are already registered!"),
    REGISTER_NOREQUIREDCHARACTERERROR                       ("register.no-required-character-error", "<red>Your password must contain these characters: %characters%."),
    REGISTER_PASSWORDLENGTHERROR                            ("register.password-length-error", "<red>Your password must be between %min_length% and %max_length% characters long."),
    REGISTER_PASSWORDCONFIRMATIONMISMATCH                   ("register.password-confirmation-mismatch", "<red>The passwords do not match!"),
    REGISTER_PASSWORDISTOOSIMPLE                            ("register.password-is-too-simple", "<red>This password is too simple, chose another one."),
    REGISTER_REGISTERPROMPT                                 ("register.register-prompt", "<dark_aqua>Welcome! Use /register <password> <confirm_password> to register."),
    REGISTER_REGISTERPROMPTREQUIRECHARACTERS                ("register.register-prompt-require-characters", "<dark_aqua>Welcome! Use /register <password> <confirm_password> to register. Make sure to include one of these characters: %characters%."),
    REGISTER_REGISTRATIONSUCCESS                            ("register.registration-success", "<green>Registration completed successfully! Have fun on the server."),

    LOGIN_NOTREGISTERED                                     ("login.not-registered", "<red>You are not registered yet!"),
    LOGIN_ALREADYLOGGEDIN                                   ("login.already-logged-in", "<red>You are already logged in."),
    LOGIN_WRONGPASSWORD                                     ("login.wrong-password", "<red>Incorrect password."),
    LOGIN_LOGINPROMPT                                       ("login.login-prompt", "<dark_aqua>Please use /login <password> to authenticate."),
    LOGIN_LOGINSUCCESS                                      ("login.login-success", "<green>Logged in successful! Welcome back."),

    UNREGISTER_INVALIDPLAYER                                ("unregister.invalid-player", "<red>That player does not exist."),
    UNREGISTER_CANNOTUNREGISTERYOURSELF                     ("unregister.cannot-unregister-yourself", "<red>You cannot unregister yourself!"),
    UNREGISTER_UNREGISTERSUCCESS                            ("unregister.unregister-success", "<red>Your account was deleted by an administrator. Please rejoin to create a new one."),
    UNREGISTER_ADMINUNREGISTERSUCCESS                       ("unregister.admin-unregister-success", "<green>Account unregistered successfully."),

    CHANGEPASSWORD_WRONGOTPCODE                             ("changepassword.wrong-otp-code", "<red>The OTP code is incorrect."),
    CHANGEPASSWORD_NOTREGISTERED                            ("changepassword.not-registered", "<red>You are not registered yet!"),
    CHANGEPASSWORD_NOREQUIREDCHARACTERSERROR                ("changepassword.no-required-character-error", "<red>Your password must contain these characters: %characters%."),
    CHANGEPASSWORD_PASSWORDLENGTHERROR                      ("changepassword.password-length-error", "<red>Your password must be between %min_length% and %max_length% characters long."),
    CHANGEPASSWORD_PASSWORDISTOOSIMPLE                      ("changepassword.password-is-too-simple", "<red>This password is too simple, chose another one."),
    CHANGEPASSWORD_NOOTPCODEFOUND                           ("changepassword.no-otp-code-found", "<red>Your account does not have an otp code saved, generate one by doing <green>/otp"),
    CHANGEPASSWORD_LEGACY_WRONGOLDPASSWORD                  ("changepassword.legacy.wrong-old-password", "<red>The old password is incorrect!"),
    CHANGEPASSWORD_PASSWORDCHANGED                          ("changepassword.password-changed", "<green>Your password has been changed. Please rejoin and log in again."),

    OTP_OTPALREADYCREATED                                   ("otp.otp-already-created", "<red>You can only create one OTP token per account, ask an admin for the account unregistration."),
    OTP_URL_OTPALERTURL                                     ("otp.url.otp-alert-url", "<bold><gold>WARNING:</gold></bold><red>This feature allows you to change your password during login. \nYou will receive a clickable URL containing a QR code to scan with your authenticator app (e.g. Google Authenticator). \nThe url contains your secret authentication key. Never share it with anyone! \nMake sure that you are not screen sharing. \nIf it is safe to proceed, type <green>/otp</green> again to generate your code."),
    OTP_URL_OTPSENDURL                                      ("otp.url.otp-send-url", "<green>Click the url for opening the qrcode in your browser:<gold> %otp_url% \n<green>---------"),

    SESSIONS_LOGGEDINWITHSESSION                            ("sessions.logged-in-with-session", "<green>Auto logged from the old session! Welcome back."),

    DURINGLOGIN_EXECUTECOMMANDPRELOGIN                      ("during-login.execute-command-pre-login", "<red>Please authenticate yourself before using commands."),
    DURINGLOGIN_KICKEDFORLONGWAITING                        ("during-login.kicked-for-long-waiting", "<red>Authentication timed out. Please rejoin and try again."),
    DURINGLOGIN_KICKEDFORFAILINGTHELOGIN                    ("during-login.kicked-for-failing-the-login", "<red>Too many failed login attempts. Please rejoin and try again."),
    DURINGLOGIN_ANOTHERPLAYERWITHSAMENAME                   ("during-login.another-player-with-same-name", "<red>Another player with your name is already online on this server."),
    DURINGLOGIN_CHATTINGBEFORELOGIN                         ("during-login.chatting-before-login", "<red>You must log in before you can use the chat.");

    private final String s;
    private final Object def;

    MessagesKeys(String s, Object def) {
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
