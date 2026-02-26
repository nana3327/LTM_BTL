package client.ui;

import client.api.ClientUdpApi;

import javax.swing.*;
import java.awt.*;

/**
 * Main GUI frame – Asset Management client.
 * Prompts for host/port then shows Rooms, Assets, History tabs.
 */
public class ClientFrame extends JFrame {

    public ClientFrame() {
        setTitle("Asset Management - Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);

        String host = "localhost";
        int port = 9001;

        JTextField hostField = new JTextField(host, 12);
        JTextField portField = new JTextField(String.valueOf(port), 6);
        JPanel p = new JPanel(new FlowLayout());
        p.add(new JLabel("Host:"));
        p.add(hostField);
        p.add(new JLabel("Port:"));
        p.add(portField);
        int r = JOptionPane.showConfirmDialog(this, p, "Server connection", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            dispose();
            return;
        }
        try {
            host = hostField.getText().trim();
            if (host.isEmpty()) host = "localhost";
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid port, using 9001");
            port = 9001;
        }

        ClientUdpApi api = new ClientUdpApi(host, port);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rooms", new RoomPanel(api));
        tabs.addTab("Assets", new AssetPanel(api));
        tabs.addTab("History", new HistoryPanel(api));

        add(tabs, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ClientFrame f = new ClientFrame();
            f.setVisible(true);
        });
    }
}
