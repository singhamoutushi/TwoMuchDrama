package com.twomuchdrama.service;

import com.twomuchdrama.model.User;

public final class Session {
    private static User currentUser;

    private Session() {
    }

    public static void start(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void end() {
        currentUser = null;
    }
}
