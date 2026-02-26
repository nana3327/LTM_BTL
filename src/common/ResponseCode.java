package common;

public enum ResponseCode {
    SUCCESS("0"),
    ROOM_NOT_EMPTY("ROOM_NOT_EMPTY"),
    UNKNOWN_CMD("UNKNOWN_CMD"),
    SERVER_EXCEPTION("SERVER_EXCEPTION");

    private final String code;

    ResponseCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

