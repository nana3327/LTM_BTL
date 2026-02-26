package common;

public enum Command {
    ROOM_LIST,
    ROOM_ADD,
    ROOM_UPDATE,
    ROOM_DELETE,
    ROOM_RESTORE,
    ROOM_FIND,        // tìm kiếm phòng theo keyword (requirement 2.1)

    ASSET_LIST,
    ASSET_ADD,
    ASSET_UPDATE,
    ASSET_DELETE,
    ASSET_RESTORE,
    ASSET_FIND,       // tìm kiếm tài sản theo keyword (requirement 2.2)
    ASSET_FILTER,     // lọc theo phòng và/or giá trị
    HISTORY_LIST
}
