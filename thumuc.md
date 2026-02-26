src/
  common/
    Command.java
    ResponseCode.java
    UdpMessage.java
    UdpCodec.java
  server/
    UdpServerMain.java
    Router.java
    handler/
      RoomHandler.java
      AssetHandler.java
      HistoryHandler.java
    dao/
      Db.java
      RoomDao.java
      AssetDao.java
      HistoryDao.java
  client/
    UdpClientMain.java
    Menu.java
    ClientApi.java
    ui/
      ClientFrame.java       # Main GUI frame (Swing)
      RoomPanel.java         # Room CRUD panel
      AssetPanel.java        # Asset CRUD panel
      HistoryPanel.java      # History list panel
    api/
      ClientUdpApi.java      # UDP API wrapper (request/response)
      ResponseListener.java  # Listen/trigger on response (optional)


common: format request/response (code + message + data)

server: UDP server + router dispatch theo command

client: menu loop (Menu.java) + GUI (client/ui) + gọi API UDP (ClientApi / ClientUdpApi)

2) Protocol text (A/B/C) – thống nhất format
Request

COMMAND|payload...

Response

OK: OK|<CODE>|<MESSAGE>|<DATA>

ERROR: ERROR|<CODE>|<MESSAGE>

Ví dụ:

ROOM_ADD|Yoga|Phong yoga

OK|0|ROOM_ADDED|room_id=5

ERROR|ROOM_NOT_EMPTY|Room has assets