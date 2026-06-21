package com.teloved.util;

import com.teloved.model.User;

public class SessionManager {
    private static User currentUser;

    private SessionManager() {}

    public static User getCurrentUser()      { return currentUser; }
    public static void setCurrentUser(User u){ currentUser = u; }
    public static void logout()              { currentUser = null; }
    public static boolean isLoggedIn()       { return currentUser != null; }
}
