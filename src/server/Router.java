package server;

import common.Command;
import common.UdpCodec;
import server.handler.AssetHandler;
import server.handler.HistoryHandler;
import server.handler.RoomHandler;

public class Router {
    private final RoomHandler roomHandler = new RoomHandler();
    private final AssetHandler assetHandler = new AssetHandler();
    private final HistoryHandler historyHandler = new HistoryHandler();

    public String dispatch(String req) {
        try {
            String[] parts = UdpCodec.parse(req);
            Command cmd = Command.valueOf(parts[0]);

            switch (cmd) {
                case ROOM_LIST: return roomHandler.list();
                case ROOM_ADD: return roomHandler.add(parts);
                case ROOM_UPDATE: return roomHandler.update(parts);
                case ROOM_DELETE: return roomHandler.delete(parts);
                case ROOM_RESTORE: return roomHandler.restore(parts);
                case ROOM_FIND: return roomHandler.find(parts);

                case ASSET_LIST: return assetHandler.list(parts);
                case ASSET_ADD: return assetHandler.add(parts);
                case ASSET_UPDATE: return assetHandler.update(parts);
                case ASSET_DELETE: return assetHandler.delete(parts);
                case ASSET_RESTORE: return assetHandler.restore(parts);
                case ASSET_FIND: return assetHandler.find(parts);
                case ASSET_FILTER: return assetHandler.filter(parts);

                case HISTORY_LIST: return historyHandler.list(parts);

                default:
                    return UdpCodec.buildError("UNKNOWN_CMD", "Unknown command");
            }
        } catch (Exception e) {
            return UdpCodec.buildError("SERVER_EXCEPTION", e.getMessage());
        }
    }
}
