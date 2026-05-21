package com.detask.dao;

import com.detask.db.DatabaseManager;
import com.detask.model.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StatusDAO {

    public List<Status> findAll() {
        List<Status> list = new ArrayList<>();
        String sql = "SELECT id, name FROM status ORDER BY id";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Status(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Status findByName(String name) {
        String sql = "SELECT id, name FROM status WHERE name = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Status(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean create(String name) {
        String sql = "INSERT INTO status (name) VALUES (?)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
