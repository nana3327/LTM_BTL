package server.dao;

import java.sql.*;

public class HistoryDao {

    public void roomAdd(int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "ADD");
            ps.setString(2, "ROOM");
            ps.setInt(3, roomId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void roomUpdate(int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "UPDATE");
            ps.setString(2, "ROOM");
            ps.setInt(3, roomId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void roomDelete(int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "DELETE");
            ps.setString(2, "ROOM");
            ps.setInt(3, roomId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void roomRestore(int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "RESTORE");
            ps.setString(2, "ROOM");
            ps.setInt(3, roomId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void assetAdd(int assetId, int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "ADD");
            ps.setString(2, "ASSET");
            ps.setInt(3, assetId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void assetUpdate(int assetId, int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "UPDATE");
            ps.setString(2, "ASSET");
            ps.setInt(3, assetId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void assetDelete(int assetId, int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "DELETE");
            ps.setString(2, "ASSET");
            ps.setInt(3, assetId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void assetRestore(int assetId, int roomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "RESTORE");
            ps.setString(2, "ASSET");
            ps.setInt(3, assetId);
            ps.setInt(4, roomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void assetMove(int assetId, int oldRoomId, int newRoomId) {
        String sql = "INSERT INTO history(action, entity_type, entity_id, room_id, old_room_id, created_at) VALUES (?, ?, ?, ?, ?, NOW())";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "MOVE");
            ps.setString(2, "ASSET");
            ps.setInt(3, assetId);
            ps.setInt(4, newRoomId);
            ps.setInt(5, oldRoomId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

