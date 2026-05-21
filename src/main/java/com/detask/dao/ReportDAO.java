package com.detask.dao;

import com.detask.db.DatabaseManager;
import com.detask.model.ReportEntry;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    /**
     * Builds a live report by counting tasks per assigner for a given team.
     */
    public List<ReportEntry> getReportForTeam(int teamId) {
        List<ReportEntry> list = new ArrayList<>();

        // Get all members of the team
        String memberSql = "SELECT email, role FROM member WHERE team_id = ?";
        String resolvedSql = "SELECT COUNT(*) FROM task t "
                + "JOIN status s ON t.status_id = s.id "
                + "WHERE t.team_id = ? AND t.assigner = ? AND LOWER(s.name) = 'выполнено'";
        String inProgressSql = "SELECT COUNT(*) FROM task t "
                + "JOIN status s ON t.status_id = s.id "
                + "WHERE t.team_id = ? AND t.assigner = ? AND LOWER(s.name) = 'в работе'";

        try (PreparedStatement memberPs = DatabaseManager.getConnection().prepareStatement(memberSql)) {
            memberPs.setInt(1, teamId);
            try (ResultSet memberRs = memberPs.executeQuery()) {
                while (memberRs.next()) {
                    String email = memberRs.getString("email");
                    String role  = memberRs.getString("role");

                    int resolved   = countQuery(resolvedSql, teamId, email);
                    int inProgress = countQuery(inProgressSql, teamId, email);

                    list.add(new ReportEntry(email, role, resolved, inProgress));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private int countQuery(String sql, int teamId, String email) {
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, teamId);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
