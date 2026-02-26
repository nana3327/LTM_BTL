package common;

import java.util.Arrays;

public class UdpCodec {
    public static String buildRequest(Command cmd, String... parts) {
        StringBuilder sb = new StringBuilder();
        sb.append(cmd.name());
        for (String p : parts) sb.append("|").append(p == null ? "" : p);
        return sb.toString();
    }

    public static String[] parse(String msg) {
        return msg.split("\\|", -1);
    }

    public static String buildOk(String code, String message, String data) {
        return "OK|" + code + "|" + message + "|" + (data == null ? "" : data);
    }

    public static String buildError(String code, String message) {
        return "ERROR|" + code + "|" + message;
    }
}
