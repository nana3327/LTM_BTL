package client.ui;

import client.api.ClientUdpApi;
import common.Command;
import common.UdpCodec;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/**
 * Room CRUD panel: list, add, update, delete, restore, search.
 */
public class RoomPanel extends JPanel {

    private final ClientUdpApi api;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;

    public RoomPanel(ClientUdpApi api) {
        this.api = api;
        setLayout(new BorderLayout(5, 5));

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Description", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton btnRefresh = new JButton("Refresh");
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnRestore = new JButton("Restore");
        JTextField searchField = new JTextField(15);
        JButton btnSearch = new JButton("Search");

        top.add(btnRefresh);
        top.add(btnAdd);
        top.add(btnUpdate);
        top.add(btnDelete);
        top.add(btnRestore);
        top.add(new JLabel(" Keyword:"));
        top.add(searchField);
        top.add(btnSearch);

        statusLabel = new JLabel(" ");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(statusLabel);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadRooms());
        btnAdd.addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnRestore.addActionListener(e -> doRestore());
        btnSearch.addActionListener(e -> doSearch(searchField.getText().trim()));

        loadRooms();
    }

    private void loadRooms() {
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ROOM_LIST)), this::applyRoomList);
    }

    private void doSearch(String keyword) {
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ROOM_FIND, keyword)), this::applyRoomList);
    }

    private void applyRoomList(String response) {
        tableModel.setRowCount(0);
        if (!ResponseHelper.isOk(response)) {
            statusLabel.setText("Error: " + ResponseHelper.getError(response));
            return;
        }
        statusLabel.setText(ResponseHelper.getMessage(response));
        String[][] rows = ResponseHelper.getDataRows(response);
        for (String[] row : rows) {
            tableModel.addRow(row.length >= 4 ? row : new String[]{row.length > 0 ? row[0] : "", row.length > 1 ? row[1] : "", row.length > 2 ? row[2] : "", row.length > 3 ? row[3] : ""});
        }
    }

    private void doAdd() {
        JTextField nameField = new JTextField(20);
        JTextField descField = new JTextField(20);
        JPanel p = new JPanel(new GridLayout(2, 2, 5, 5));
        p.add(new JLabel("Name:"));
        p.add(nameField);
        p.add(new JLabel("Description:"));
        p.add(descField);
        if (JOptionPane.showConfirmDialog(this, p, "Add Room", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String name = nameField.getText().trim();
        String desc = descField.getText().trim();
        if (name.isEmpty()) { statusLabel.setText("Name required"); return; }
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ROOM_ADD, name, desc)), resp -> {
            if (ResponseHelper.isOk(resp)) { statusLabel.setText("Added: " + ResponseHelper.getMessage(resp)); loadRooms(); }
            else statusLabel.setText("Error: " + ResponseHelper.getError(resp));
        });
    }

    private void doUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) { statusLabel.setText("Select a room"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        JTextField nameField = new JTextField((String) tableModel.getValueAt(row, 1), 20);
        JTextField descField = new JTextField((String) tableModel.getValueAt(row, 2), 20);
        JPanel p = new JPanel(new GridLayout(2, 2, 5, 5));
        p.add(new JLabel("Name:"));
        p.add(nameField);
        p.add(new JLabel("Description:"));
        p.add(descField);
        if (JOptionPane.showConfirmDialog(this, p, "Update Room", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ROOM_UPDATE, id, nameField.getText().trim(), descField.getText().trim())), resp -> {
            if (ResponseHelper.isOk(resp)) { statusLabel.setText("Updated"); loadRooms(); }
            else statusLabel.setText("Error: " + ResponseHelper.getError(resp));
        });
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { statusLabel.setText("Select a room"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete room " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ROOM_DELETE, id)), resp -> {
            if (ResponseHelper.isOk(resp)) { statusLabel.setText("Deleted"); loadRooms(); }
            else statusLabel.setText("Error: " + ResponseHelper.getError(resp));
        });
    }

    private void doRestore() {
        int row = table.getSelectedRow();
        if (row < 0) { statusLabel.setText("Select a room"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        runAsync(() -> api.call(UdpCodec.buildRequest(Command.ROOM_RESTORE, id)), resp -> {
            if (ResponseHelper.isOk(resp)) { statusLabel.setText("Restored"); loadRooms(); }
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
