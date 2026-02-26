package common;

public class UdpMessage {
    private String command;
    private String[] payload;

    public UdpMessage(String command, String[] payload) {
        this.command = command;
        this.payload = payload;
    }

    public String getCommand() {
        return command;
    }

    public String[] getPayload() {
        return payload;
    }

    public static UdpMessage parse(String message) {
        String[] parts = UdpCodec.parse(message);
        if (parts.length == 0) {
            return null;
        }
        String cmd = parts[0];
        String[] payload = new String[parts.length - 1];
        System.arraycopy(parts, 1, payload, 0, payload.length);
        return new UdpMessage(cmd, payload);
    }
}

