/*
 * Copyright (c) 2017 - sikulix.com - MIT license
 */
package com.sikulix.vnc;

import com.tigervnc.rfb.UserPasswdGetter;

/**
 * Simple implementation of UserPasswdGetter that returns a fixed user name and password.
 */
class BasicUserPasswdGetter implements UserPasswdGetter
{
    private final String username;
    private final String password;

    /**
     * A getter with a password only, for servers that ask for no user name (VncAuth).
     *
     * @param password the password, or {@code null} for none
     */
    public BasicUserPasswdGetter(String password)
    {
        this(null, password);
    }

    /**
     * A getter with a user name and a password, for servers that ask for both: Apple's
     * Diffie-Hellman authentication (type 30) on a modern Mac, VeNCrypt Plain, MS-Logon.
     *
     * @param username the user name, or {@code null} for none
     * @param password the password, or {@code null} for none
     */
    public BasicUserPasswdGetter(String username, String password)
    {
        this.username = username;
        this.password = password;
    }

    /**
     * Hands TigerVNC the fixed user name and password, whatever the secure flag says; a value
     * that was not given leaves its buffer empty. Ident security asks for a user name only and
     * passes {@code null} for the password buffer; VncAuth asks for a password only and passes
     * {@code null} for the user name buffer.
     */
    @Override
    public void getUserPasswd(boolean secure, StringBuffer user, StringBuffer passwd)
    {
        if (user != null) {
            user.setLength(0);
            if (username != null) {
                user.append(username);
            }
        }

        if (passwd != null) {
            passwd.setLength(0);
            if (password != null) {
                passwd.append(password);
            }
        }
    }
}
