package com.detask.dao;

import com.detask.db.DatabaseManager;
import com.detask.model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    public List<Task> findByTeam(int teamId) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT t.*, s.name AS status_name FROM task t "
                + "LEFT JOIN status s ON t.status_id = s.id "
                + "WHERE t.team_id = ? ORDER BY t.id DESC";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, teamId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Task findById(int id) {
        String sql = "SELECT t.*, s.name AS status_name FROM task t "
                + "LEFT JOIN status s ON t.status_id = s.id WHERE t.id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean create(Task task) {
        String sql = "INSERT INTO task (name, description, creation_date, end_date, assigner, status_id, team_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, task.getName());
            ps.setString(2, task.getDescription());
            ps.setDate(3, Date.valueOf(task.getCreationDate()));
            ps.setDate(4, task.getEndDate() != null ? Date.valueOf(task.getEndDate()) : null);
            ps.setString(5, task.getAssigner());
            ps.setInt(6, task.getStatusId());
            ps.setInt(7, task.getTeamId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(int taskId, int statusId) {
        String sql = "UPDATE task SET status_id = ? WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, statusId);
            ps.setInt(2, taskId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setName(rs.getString("name"));
        t.setDescription(rs.getString("description"));
        Date cd = rs.getDate("creation_date");
        if (cd != null) t.setCreationDate(cd.toLocalDate());
        Date ed = rs.getDate("end_date");
        if (ed != null) t.setEndDate(ed.toLocalDate());
        t.setAssigner(rs.getString("assigner"));
        t.setStatusId(rs.getInt("status_id"));
        t.setStatusName(rs.getString("status_name"));
        t.setTeamId(rs.getInt("team_id"));
        return t;
    }
}
