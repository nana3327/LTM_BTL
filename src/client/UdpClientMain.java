package client;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;

/**
 * Client: connect to UDP server. Run UdpServerMain first, then run this.
 */
public class UdpClientMain {
    public static void main(String[] args) {
        fixConsoleEncoding();

        String host = "localhost";
        int port = 9001;

        if (args.length >= 1) host = args[0];
        if (args.length >= 2) port = Integer.parseInt(args[1]);

        ClientApi api = new ClientApi(host, port);
        Menu menu = new Menu(api);
        menu.run();
    }

    /** Use console encoding so Vietnamese displays correctly in NetBeans/Windows. */
    private static void fixConsoleEncoding() {
        String enc = System.getProperty("sun.stdout.encoding");
        if (enc != null && !enc.isEmpty()) return; // already set by JVM
        boolean win = System.getProperty("os.name", "").toLowerCase().contains("win");
        try {
            Charset cs = win && Charset.isSupported("Cp1258")
                ? Charset.forName("Cp1258")
                : java.nio.charset.StandardCharsets.UTF_8;
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, cs));
            System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, cs));
        } catch (Exception ignored) { }
    }
}

