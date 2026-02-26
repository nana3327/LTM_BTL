package server;

import common.Command;
import common.UdpCodec;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

/** Run this first; then run client.UdpClientMain. */
public class UdpServerMain {
    private static final int PORT_MIN = 9001;
    private static final int PORT_MAX = 9010;

    public static void main(String[] args) throws Exception {
        int port = PORT_MIN;
        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port, will try " + PORT_MIN + "-" + PORT_MAX + ".");
            }
        }

        DatagramSocket socket = null;
        int tryPort = port;
        while (tryPort <= PORT_MAX) {
            try {
                socket = new DatagramSocket(tryPort);
                port = tryPort;
                break;
            } catch (java.net.BindException e) {
                tryPort++;
                if (tryPort > PORT_MAX) {
                    System.err.println("Error: No free port in range " + PORT_MIN + "-" + PORT_MAX + ". Stop other servers or try another port.");
                    throw e;
                }
            }
        }

        Router router = new Router();

        byte[] buf = new byte[8192];
        System.out.println("UDP Server listening on port " + port);
        if (port != 9001) {
            System.out.println("(Run client with: UdpClientMain localhost " + port + ")");
        }

        while (true) {
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);

            String req = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
            String res = router.dispatch(req);

            byte[] out = res.getBytes(StandardCharsets.UTF_8);
            DatagramPacket resp = new DatagramPacket(out, out.length, packet.getAddress(), packet.getPort());
            socket.send(resp);
        }
    }
}
