package server.handler;

import common.UdpCodec;
import server.dao.HistoryDao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HistoryHandler {
    private final HistoryDao historyDao = new HistoryDao();

    public String list(String[] p) {
        // p có thể rỗng hoặc có room_id để filter theo phòng
        String sql = """
            SELECT history_id, action, entity_type, entity_id, room_id, old_room_id, created_at
            FROM history
        """;
        
        List<Object> params = new ArrayList<>();
        if (p.length >= 2 && !p[1].isEmpty()) {
            sql += " WHERE room_id = ?";
            params.add(Integer.parseInt(p[1]));
        }
        
        sql += " ORDER BY created_at DESC";

        List<String> lines = new ArrayList<>();
        try (Connection c = server.dao.Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < params.size(); i++) {
                ps.setInt(i + 1, (Integer) params.get(i));
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("history_id");
                String action = rs.getString("action");
                String entityType = rs.getString("entity_type");
                int entityId = rs.getInt("entity_id");
                int roomId = rs.getInt("room_id");
                Integer oldRoomId = rs.getObject("old_room_id") != null ? rs.getInt("old_room_id") : null;
                Timestamp createdAt = rs.getTimestamp("created_at");
                
                String line = String.format("%d|%s|%s|%d|%d", id, action, entityType, entityId, roomId);
                if (oldRoomId != null) {
                    line += "|" + oldRoomId;
                }
                line += "|" + createdAt;
                lines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return UdpCodec.buildError("HISTORY_ERROR", e.getMessage());
        }
        
        return UdpCodec.buildOk("0", "HISTORY_LIST", String.join("\n", lines));
    }
}

