package com.detask.util;

import com.detask.model.Member;
import com.detask.model.Team;

/**
 * Holds the currently logged-in user and team for the session.
 */
public class SessionContext {

    private static Team currentTeam;
    private static Member currentMember;

    private SessionContext() {}

    public static Team getCurrentTeam() { return currentTeam; }
    public static void setCurrentTeam(Team team) { currentTeam = team; }

    public static Member getCurrentMember() { return currentMember; }
    public static void setCurrentMember(Member member) { currentMember = member; }

    public static boolean isOwnerOrScrumMaster() {
        if (currentMember == null) return false;
        String role = currentMember.getRole().toLowerCase();
        return role.contains("владелец") || role.contains("product owner")
                || role.contains("scrum master") || role.contains("скрам-мастер")
                || role.contains("скрам мастер");
    }

    public static void clear() {
        currentTeam = null;
        currentMember = null;
    }
}
