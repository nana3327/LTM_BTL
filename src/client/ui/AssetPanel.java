package client.ui;

import client.api.ClientUdpApi;
import common.Command;
import common.UdpCodec;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/**
 * Asset CRUD panel: list, add, update, delete, restore, filter, search.
 */
public class AssetPanel extends JPanel {

    private final ClientUdpApi api;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;

    public AssetPanel(ClientUdpApi api) {
        this.api = api;
        setLayout(new BorderLayout(5, 5));

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Type", "Location", "Value", "Room ID", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        top.add(new JButton("Refresh") { { addActionListener(e -> loadAssets()); } });
        top.add(new JButton("Add") { { addActionListener(e -> doAdd()); } });
        top.add(new JButton("Update") { { addActionListener(e -> doUpdate()); } });
        top.add(new JButton("Delete") { { addActionListener(e -> doDelete()); } });
        top.add(new JButton("Restore") { { addActionListener(e -> doRestore()); } });
        JTextField searchField = new JTextField(12);
        top.add(new JLabel(" Search:"));
        top.add(searchField);
        top.add(new JButton("Search") { { addActionListener(e -> doSearch(searchField.getText().trim())); } });
        top.add(new JLabel(" Filter room:"));
        JTextField roomFilter = new JTextField(5);
        top.add(roomFilter);
        top.add(new JLabel(" Value:"));
        JComboBox<String> modeCombo = new JComboBox<>(new String[]{"", "GE", "RANGE"});
        JTextField valMin = new JTextField(6);
        JTextField valMax = new JTextField(6);
        top.add(modeCombo);
        top.add(valMin);
        top.add(valMax);
        top.add(new JButton("Filter") { {
            addActionListener(e -> doFilter(roomFilter.getText().trim(), (String) modeCombo.getSelectedItem(), valMin.getText().trim(), valMax.getText().trim()));
        } });

        statusLabel = new JLabel(" ");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(statusLabel);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        loadAssets();
    }

    private void loadAssets() {
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_LIST)), this::applyAssetList);
    }

    private void doSearch(String keyword) {
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_FIND, keyword)), this::applyAssetList);
    }

    private void doFilter(String roomId, String mode, String minStr, String maxStr) {
        if ("GE".equals(mode) && !minStr.isEmpty()) {
            runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_FILTER, roomId, "GE", minStr, "")), this::applyAssetList);
        } else if ("RANGE".equals(mode) && !minStr.isEmpty() && !maxStr.isEmpty()) {
            runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_FILTER, roomId, "RANGE", minStr, maxStr)), this::applyAssetList);
        } else if (!roomId.isEmpty()) {
            runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_FILTER, roomId, "", "", "")), this::applyAssetList);
        } else {
            loadAssets();
        }
    }

    private void applyAssetList(String response) {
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

    private void doAdd() {
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ROOM_LIST)), roomResp -> {
            if (!ResponseHelper.isOk(roomResp)) { statusLabel.setText("Cannot load rooms: " + ResponseHelper.getError(roomResp)); return; }
            String[][] roomRows = ResponseHelper.getDataRows(roomResp);
            String[] roomIds = new String[roomRows.length];
            for (int i = 0; i < roomRows.length; i++) roomIds[i] = roomRows[i].length > 0 ? roomRows[i][0] : "";
            JComboBox<String> roomCombo = new JComboBox<>(roomIds);
            JTextField nameField = new JTextField(20);
            JTextField typeField = new JTextField(20);
            JTextField locField = new JTextField(20);
            JTextField valueField = new JTextField(10);
            JPanel p = new JPanel(new GridLayout(5, 2, 5, 5));
            p.add(new JLabel("Room ID:"));
            p.add(roomCombo);
            p.add(new JLabel("Name:"));
            p.add(nameField);
            p.add(new JLabel("Type:"));
            p.add(typeField);
            p.add(new JLabel("Location:"));
            p.add(locField);
            p.add(new JLabel("Value:"));
            p.add(valueField);
            if (JOptionPane.showConfirmDialog(this, p, "Add Asset", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            String roomId = (String) roomCombo.getSelectedItem();
            if (roomId == null || roomId.isEmpty()) { statusLabel.setText("Select room"); return; }
            String name = nameField.getText().trim();
            if (name.isEmpty()) { statusLabel.setText("Name required"); return; }
            String valStr = valueField.getText().trim();
            if (valStr.isEmpty()) valStr = "0";
            final String val = valStr;
            runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_ADD, name, typeField.getText().trim(), locField.getText().trim(), val, roomId)), resp -> {
                if (ResponseHelper.isOk(resp)) { statusLabel.setText("Added"); loadAssets(); }
                else statusLabel.setText("Error: " + ResponseHelper.getError(resp));
            });
        });
    }

    private void doUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) { statusLabel.setText("Select an asset"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        JTextField nameField = new JTextField((String) tableModel.getValueAt(row, 1), 20);
        JTextField typeField = new JTextField((String) tableModel.getValueAt(row, 2), 20);
        JTextField locField = new JTextField((String) tableModel.getValueAt(row, 3), 20);
        JTextField valueField = new JTextField(String.valueOf(tableModel.getValueAt(row, 4)), 10);
        JTextField roomField = new JTextField(String.valueOf(tableModel.getValueAt(row, 5)), 10);
        JPanel p = new JPanel(new GridLayout(6, 2, 5, 5));
        p.add(new JLabel("Name:"));
        p.add(nameField);
        p.add(new JLabel("Type:"));
        p.add(typeField);
        p.add(new JLabel("Location:"));
        p.add(locField);
        p.add(new JLabel("Value:"));
        p.add(valueField);
        p.add(new JLabel("Room ID:"));
        p.add(roomField);
            if (JOptionPane.showConfirmDialog(this, p, "Update Asset", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String valStr = valueField.getText().trim();
        if (valStr.isEmpty()) valStr = "0";
        final String val = valStr;
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_UPDATE, id, nameField.getText().trim(), typeField.getText().trim(), locField.getText().trim(), val, roomField.getText().trim())), resp -> {
            if (ResponseHelper.isOk(resp)) { statusLabel.setText("Updated"); loadAssets(); }
            else statusLabel.setText("Error: " + ResponseHelper.getError(resp));
        });
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { statusLabel.setText("Select an asset"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete asset " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_DELETE, id)), resp -> {
            if (ResponseHelper.isOk(resp)) { statusLabel.setText("Deleted"); loadAssets(); }
            else statusLabel.setText("Error: " + ResponseHelper.getError(resp));
        });
    }

    private void doRestore() {
        int row = table.getSelectedRow();
        if (row < 0) { statusLabel.setText("Select an asset"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ASSET_RESTORE, id)), resp -> {
            if (ResponseHelper.isOk(resp)) { statusLabel.setText("Restored"); loadAssets(); }
            else statusLabel.setText("Error: " + ResponseHelper.getError(resp));
        });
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
