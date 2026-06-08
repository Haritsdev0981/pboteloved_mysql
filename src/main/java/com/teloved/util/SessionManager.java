package com.teloved.util;

import com.teloved.model.User;

/**
 * SessionManager - Menyimpan user yang sedang login (menggantikan DataStore.currentUser)
 * Tidak ada lagi state in-memory untuk data — semua dari DB.
 */
public class SessionManager {
    private static User currentUser;

    private SessionManager() {}

    public static User getCurrentUser()      { return currentUser; }
    public static void setCurrentUser(User u){ currentUser = u; }
    public static void logout()              { currentUser = null; }
    public static boolean isLoggedIn()       { return currentUser != null; }
}
