package server.handler;

import common.UdpCodec;
import server.dao.AssetDao;
import server.dao.HistoryDao;
import server.dao.RoomDao;

public class RoomHandler {
    private final RoomDao roomDao = new RoomDao();
    private final AssetDao assetDao = new AssetDao();
    private final HistoryDao historyDao = new HistoryDao();

    public String list() {
        return UdpCodec.buildOk("0", "ROOM_LIST", roomDao.listAsText());
    }

    public String add(String[] p) {
        // p[1]=name, p[2]=description
        int roomId = roomDao.insertAuto(p[1], p[2]);
        historyDao.roomAdd(roomId);
        return UdpCodec.buildOk("0", "ROOM_ADDED", "room_id=" + roomId);
    }

    public String update(String[] p) {
        // p[1]=room_id, p[2]=name, p[3]=description
        roomDao.update(Integer.parseInt(p[1]), p[2], p[3]);
        historyDao.roomUpdate(Integer.parseInt(p[1]));
        return UdpCodec.buildOk("0", "ROOM_UPDATED", "");
    }

    public String delete(String[] p) {
        int roomId = Integer.parseInt(p[1]);

        int cnt = assetDao.countActiveByRoom(roomId);
        if (cnt > 0) {
            return UdpCodec.buildError("ROOM_NOT_EMPTY", "Room has assets");
        }

        roomDao.softDelete(roomId);
        historyDao.roomDelete(roomId);
        return UdpCodec.buildOk("0", "ROOM_DELETED", "");
    }

    public String restore(String[] p) {
        int roomId = Integer.parseInt(p[1]);
        roomDao.restore(roomId);
        historyDao.roomRestore(roomId);
        return UdpCodec.buildOk("0", "ROOM_RESTORED", "");
    }

    /** ROOM_FIND|keyword - Requirement 2.1 Tìm kiếm phòng */
    public String find(String[] p) {
        String keyword = p.length >= 2 ? p[1] : "";
        String data = roomDao.searchByKeywordAsText(keyword);
        return UdpCodec.buildOk("0", "ROOM_FIND", data);
    }
}
