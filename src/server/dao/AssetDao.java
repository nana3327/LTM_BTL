package server.dao;

import java.sql.*;

public class AssetDao {

    public int insertAuto(String name, String type, String location,
                          double value, int roomId) {

        String sql = """
            INSERT INTO asset(name,type,location,value,room_id)
            VALUES (?,?,?,?,?)
        """;

        try (Connection c = Db.getConnection();
             PreparedStatement ps =
                 c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, type);
            ps.setString(3, location);
            ps.setDouble(4, value);
            ps.setInt(5, roomId);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void softDelete(int assetId) {
        String sql = "UPDATE asset SET deleted_at = NOW() WHERE asset_id = ?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assetId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void restore(int assetId) {
        String sql = "UPDATE asset SET deleted_at = NULL WHERE asset_id = ?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assetId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int countActiveByRoom(int roomId) {
        String sql = """
            SELECT COUNT(*) FROM asset
            WHERE room_id = ? AND deleted_at IS NULL
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public String listAllAsText() {
        String sql = """
            SELECT asset_id, name, type, location, value, room_id, deleted_at
            FROM asset
            ORDER BY asset_id
        """;
        return buildAssetList(sql, null);
    }

    public String listByRoomAsText(int roomId) {
        String sql = """
            SELECT asset_id, name, type, location, value, room_id, deleted_at
            FROM asset
            WHERE room_id = ?
            ORDER BY asset_id
        """;
        return buildAssetList(sql, roomId);
    }

    private String buildAssetList(String sql, Integer roomId) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            if (roomId != null) {
                ps.setInt(1, roomId);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("asset_id");
                String name = rs.getString("name");
                String type = rs.getString("type");
                String location = rs.getString("location");
                double value = rs.getDouble("value");
                int rId = rs.getInt("room_id");
                Timestamp deleted = rs.getTimestamp("deleted_at");
                String status = deleted == null ? "ACTIVE" : "DELETED";
                lines.add(String.format("%d|%s|%s|%s|%.2f|%d|%s", id, name, type, location, value, rId, status));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return String.join("\n", lines);
    }

    public Integer getRoomId(int assetId) {
        String sql = "SELECT room_id FROM asset WHERE asset_id = ?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, assetId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("room_id");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void update(int assetId, String name, String type, String location, double value, int roomId) {
        String sql = """
            UPDATE asset
            SET name = ?, type = ?, location = ?, value = ?, room_id = ?
            WHERE asset_id = ?
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, type);
            ps.setString(3, location);
            ps.setDouble(4, value);
            ps.setInt(5, roomId);
            ps.setInt(6, assetId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String filterAsText(String[] p) {
        // p[1]=room_id (optional), p[2]=mode (GE/RANGE), p[3]=x or min, p[4]=max (if RANGE)
        StringBuilder sql = new StringBuilder("""
            SELECT asset_id, name, type, location, value, room_id, deleted_at
            FROM asset
            WHERE deleted_at IS NULL
        """);

        java.util.List<Object> params = new java.util.ArrayList<>();

        if (p.length >= 2 && !p[1].isEmpty()) {
            sql.append(" AND room_id = ?");
            params.add(Integer.parseInt(p[1]));
        }

        if (p.length >= 3 && !p[2].isEmpty()) {
            String mode = p[2];
            if ("GE".equals(mode) && p.length >= 4) {
                sql.append(" AND value >= ?");
                params.add(Double.parseDouble(p[3]));
            } else if ("RANGE".equals(mode) && p.length >= 5) {
                sql.append(" AND value >= ? AND value <= ?");
                params.add(Double.parseDouble(p[3]));
                params.add(Double.parseDouble(p[4]));
            }
        }

        sql.append(" ORDER BY asset_id");

        java.util.List<String> lines = new java.util.ArrayList<>();
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    ps.setInt(i + 1, (Integer) param);
                } else if (param instanceof Double) {
                    ps.setDouble(i + 1, (Double) param);
                }
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("asset_id");
                String name = rs.getString("name");
                String type = rs.getString("type");
                String location = rs.getString("location");
                double value = rs.getDouble("value");
                int rId = rs.getInt("room_id");
                lines.add(String.format("%d|%s|%s|%s|%.2f|%d", id, name, type, location, value, rId));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return String.join("\n", lines);
    }

    /** Search assets by keyword in name, type, location. Requirement 2.2 - Tìm kiếm tài sản */
    public String searchByKeywordAsText(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return listAllAsText();
        }
        String sql = """
            SELECT asset_id, name, type, location, value, room_id, deleted_at
            FROM asset
            WHERE (name LIKE ? OR type LIKE ? OR location LIKE ?)
            ORDER BY asset_id
        """;
        java.util.List<String> lines = new java.util.ArrayList<>();
        String like = "%" + keyword.trim() + "%";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("asset_id");
                String name = rs.getString("name");
                String type = rs.getString("type");
                String location = rs.getString("location");
                double value = rs.getDouble("value");
                int rId = rs.getInt("room_id");
                Timestamp deleted = rs.getTimestamp("deleted_at");
                String status = deleted == null ? "ACTIVE" : "DELETED";
                lines.add(String.format("%d|%s|%s|%s|%.2f|%d|%s", id, name, type, location, value, rId, status));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return String.join("\n", lines);
    }
}
