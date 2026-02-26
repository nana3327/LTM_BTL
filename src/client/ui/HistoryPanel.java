package client.ui;

import client.api.ClientUdpApi;
import common.Command;
import common.UdpCodec;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/**
 * History list panel: list, filter by room.
 */
public class HistoryPanel extends JPanel {

    private final ClientUdpApi api;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;

    public HistoryPanel(ClientUdpApi api) {
        this.api = api;
        setLayout(new BorderLayout(5, 5));

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Action", "Entity Type", "Entity ID", "Room ID", "Old Room", "Created"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton btnRefresh = new JButton("Refresh");
        JTextField roomFilter = new JTextField(8);
        JButton btnFilter = new JButton("By Room");
        top.add(btnRefresh);
        top.add(new JLabel(" Room ID:"));
        top.add(roomFilter);
        top.add(btnFilter);

        statusLabel = new JLabel(" ");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(statusLabel);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadHistory(""));
        btnFilter.addActionListener(e -> loadHistory(roomFilter.getText().trim()));

        loadHistory("");
    }

    private void loadHistory(String roomId) {
        if (roomId.isEmpty()) {
            runAsync(() -> api.call(UdpCodec.buildRequest(Command.HISTORY_LIST)), this::applyHistory);
        } else {
            runAsync(() -> api.call(UdpCodec.buildRequest(Command.HISTORY_LIST, roomId)), this::applyHistory);
        }
    }

    private void applyHistory(String response) {
        tableModel.setRowCount(0);
        if (!ResponseHelper.isOk(response)) {
            statusLabel.setText("Error: " + ResponseHelper.getError(response));
            return;
        }
        statusLabel.setText(ResponseHelper.getMessage(response));
        String[][] rows = ResponseHelper.getDataRows(response);
        for (String[] row : rows) {
            String[] r = new String[7];
            for (int i = 0; i < 7 && i < row.length; i++) r[i] = row[i];
            tableModel.addRow(r);
        }
    }

    private void runAsync(java.util.concurrent.Callable<String> task, java.util.function.Consumer<String> onDone) {
        statusLabel.setText("...");
        SwingWorker<String, Void> w = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception { return task.call(); }
            @Override
            protected void done() {
                try { onDone.accept(get()); } catch (InterruptedException | ExecutionException e) { statusLabel.setText("Error: " + e.getMessage()); }
            }
        };
        w.execute();
    }
}
