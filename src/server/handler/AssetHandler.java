package server.handler;

import common.UdpCodec;
import server.dao.AssetDao;
import server.dao.HistoryDao;
import server.dao.RoomDao;

public class AssetHandler {
    private final AssetDao assetDao = new AssetDao();
    private final HistoryDao historyDao = new HistoryDao();
    private final RoomDao roomDao = new RoomDao();

    public String list(String[] p) {
        // p có thể rỗng hoặc có room_id để list theo phòng
        String data = (p.length >= 2)
                ? assetDao.listByRoomAsText(Integer.parseInt(p[1]))
                : assetDao.listAllAsText();
        return UdpCodec.buildOk("0", "ASSET_LIST", data);
    }

    public String add(String[] p) {
        // p[1]=name, p[2]=type, p[3]=location, p[4]=value, p[5]=room_id
        int roomId = Integer.parseInt(p[5]);
        if (!roomDao.exists(roomId)) {
            return UdpCodec.buildError("ROOM_NOT_FOUND", "Room id " + roomId + " does not exist (BR-01)");
        }
        int assetId = assetDao.insertAuto(p[1], p[2], p[3], Double.parseDouble(p[4]), roomId);
        historyDao.assetAdd(assetId, roomId);
        return UdpCodec.buildOk("0", "ASSET_ADDED", "asset_id=" + assetId);
    }

    public String update(String[] p) {
        // p[1]=asset_id, p[2]=name, p[3]=type, p[4]=location, p[5]=value, p[6]=new_room_id
        int assetId = Integer.parseInt(p[1]);
        int newRoom = Integer.parseInt(p[6]);
        Integer oldRoom = assetDao.getRoomId(assetId);

        assetDao.update(assetId, p[2], p[3], p[4], Double.parseDouble(p[5]), newRoom);
        if (oldRoom != null && oldRoom != newRoom) {
            historyDao.assetMove(assetId, oldRoom, newRoom);
        } else {
            historyDao.assetUpdate(assetId, newRoom);
        }
        return UdpCodec.buildOk("0", "ASSET_UPDATED", "");
    }

    public String delete(String[] p) {
        int assetId = Integer.parseInt(p[1]);
        Integer roomId = assetDao.getRoomId(assetId);
        assetDao.softDelete(assetId);
        if (roomId != null) historyDao.assetDelete(assetId, roomId);
        return UdpCodec.buildOk("0", "ASSET_DELETED", "");
    }

    public String restore(String[] p) {
        int assetId = Integer.parseInt(p[1]);
        Integer roomId = assetDao.getRoomId(assetId);
        assetDao.restore(assetId);
        if (roomId != null) historyDao.assetRestore(assetId, roomId);
        return UdpCodec.buildOk("0", "ASSET_RESTORED", "");
    }

    public String filter(String[] p) {
        // p[1]=room_id (optional), p[2]=mode (GE/RANGE), p[3]=x or min, p[4]=max (if RANGE)
        String data = assetDao.filterAsText(p);
        return UdpCodec.buildOk("0", "ASSET_FILTER", data);
    }

    /** ASSET_FIND|keyword - Requirement 2.2 Tìm kiếm tài sản (name, type, location) */
    public String find(String[] p) {
        String keyword = p.length >= 2 ? p[1] : "";
        String data = assetDao.searchByKeywordAsText(keyword);
        return UdpCodec.buildOk("0", "ASSET_FIND", data);
    }
}
