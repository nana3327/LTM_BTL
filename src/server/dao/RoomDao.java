package server.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDao {

    public String listAsText() {
        String sql = """
            SELECT room_id, name, description, deleted_at
            FROM room
            ORDER BY room_id
        """;
        List<String> lines = new ArrayList<>();
        try (Connection c = Db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("room_id");
                String name = rs.getString("name");
                String desc = rs.getString("description");
                Timestamp deleted = rs.getTimestamp("deleted_at");
                String status = deleted == null ? "ACTIVE" : "DELETED";
                lines.add(String.format("%d|%s|%s|%s", id, name, desc, status));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return String.join("\n", lines);
    }

    public int insertAuto(String name, String description) {
        String sql = """
            INSERT INTO room(name, description)
            VALUES (?, ?)
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void update(int roomId, String name, String description) {
        String sql = "UPDATE room SET name = ?, description = ? WHERE room_id = ?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void softDelete(int roomId) {
        String sql = "UPDATE room SET deleted_at = NOW() WHERE room_id = ?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void restore(int roomId) {
        String sql = "UPDATE room SET deleted_at = NULL WHERE room_id = ?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** BR-01: Check room exists (for adding asset). */
    public boolean exists(int roomId) {
        String sql = "SELECT 1 FROM room WHERE room_id = ? AND deleted_at IS NULL";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Search rooms by keyword (name or description). Requirement 2.1 - Tìm kiếm phòng */
    public String searchByKeywordAsText(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return listAsText();
        }
        String sql = """
            SELECT room_id, name, description, deleted_at
            FROM room
            WHERE (name LIKE ? OR description LIKE ?)
            ORDER BY room_id
        """;
        List<String> lines = new ArrayList<>();
        String like = "%" + keyword.trim() + "%";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("room_id");
                String name = rs.getString("name");
                String desc = rs.getString("description");
                Timestamp deleted = rs.getTimestamp("deleted_at");
                String status = deleted == null ? "ACTIVE" : "DELETED";
                lines.add(String.format("%d|%s|%s|%s", id, name, desc, status));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return String.join("\n", lines);
    }
}

