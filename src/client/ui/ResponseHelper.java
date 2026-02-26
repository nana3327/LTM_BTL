package client.ui;

import common.UdpCodec;

/**
 * Parse server response OK|code|message|data into message and table rows.
 */
public final class ResponseHelper {

    public static boolean isOk(String response) {
        if (response == null || response.isEmpty()) return false;
        String[] p = UdpCodec.parse(response);
        return p.length > 0 && "OK".equals(p[0]);
    }

    public static String getMessage(String response) {
        String[] p = UdpCodec.parse(response);
        if (p.length > 2) return p[2];
        return "";
    }

    /** Get data part (after 4th token); split by newline then by | for table rows. */
    public static String[][] getDataRows(String response) {
        String[] p = UdpCodec.parse(response);
        if (p.length < 4 || p[3] == null || p[3].isEmpty()) return new String[0][];
        String data = p[3];
        String[] lines = data.split("\n");
        String[][] rows = new String[lines.length][];
        for (int i = 0; i < lines.length; i++) {
            rows[i] = lines[i].split("\\|", -1);
        }
        return rows;
    }

    public static String getError(String response) {
        String[] p = UdpCodec.parse(response);
        if (p.length > 0 && "ERROR".equals(p[0]) && p.length > 2) return p[2];
        return response;
    }
}
