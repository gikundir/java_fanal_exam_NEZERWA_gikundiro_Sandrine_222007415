package com.utils;


import com.researchplatform.Researcher;

/**
 * Manages the current logged-in user session.
 */
public class SessionManager {
    private static SessionManager instance;
    private Researcher currentUser;


    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public Researcher getCurrentUser() {
        Researcher currentUser = null;
        return currentUser;
    }

    public void setCurrentUser(Researcher user) {
        this.currentUser = user;
    }

    public void logout() {
        currentUser = null;
    }
}
