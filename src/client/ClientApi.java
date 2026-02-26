package client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class ClientApi {
    private final String host;
    private final int port;

    public ClientApi(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String call(String req) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        byte[] out = req.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(out, out.length, InetAddress.getByName(host), port);
        socket.send(packet);

        byte[] buf = new byte[8192];
        DatagramPacket resp = new DatagramPacket(buf, buf.length);
        socket.receive(resp);

        socket.close();
        return new String(resp.getData(), 0, resp.getLength(), StandardCharsets.UTF_8);
    }
}
