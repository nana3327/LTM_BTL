package client;

import common.Command;
import common.UdpCodec;

import java.util.Scanner;

public class Menu {
    private final ClientApi api;
    private final Scanner scanner = new Scanner(System.in);

    public Menu(ClientApi api) {
        this.api = api;
    }

    public void run() {
        while (true) {
            printMainMenu();
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> roomMenu();
                case 2 -> assetMenu();
                case 3 -> historyMenu();
                case 0 -> {
                    System.out.println("Bye.");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n=== ASSET MANAGEMENT ===");
        System.out.println("1. Rooms");
        System.out.println("2. Assets");
        System.out.println("3. History");
        System.out.println("0. Exit");
    }

    private void roomMenu() {
        while (true) {
            System.out.println("\n=== ROOMS ===");
            System.out.println("1. List rooms");
            System.out.println("2. Add room");
            System.out.println("3. Update room");
            System.out.println("4. Delete room");
            System.out.println("5. Restore room");
            System.out.println("6. Search rooms");
            System.out.println("0. Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> {
                    String req = UdpCodec.buildRequest(Command.ROOM_LIST);
                    printResponse(callApi(req));
                }
                case 2 -> {
                    String name = readString("Room name: ");
                    String desc = readString("Description: ");
                    String req = UdpCodec.buildRequest(Command.ROOM_ADD, name, desc);
                    printResponse(callApi(req));
                }
                case 3 -> {
                    int id = readInt("Room ID: ");
                    String name = readString("Room name: ");
                    String desc = readString("Description: ");
                    String req = UdpCodec.buildRequest(Command.ROOM_UPDATE, String.valueOf(id), name, desc);
                    printResponse(callApi(req));
                    refreshRoomList(); // CL-03: refresh after update
                }
                case 4 -> {
                    int id = readInt("Room ID: ");
                    String req = UdpCodec.buildRequest(Command.ROOM_DELETE, String.valueOf(id));
                    printResponse(callApi(req));
                    refreshRoomList(); // CL-03 / BR-03: refresh after delete
                }
                case 5 -> {
                    int id = readInt("Room ID: ");
                    String req = UdpCodec.buildRequest(Command.ROOM_RESTORE, String.valueOf(id));
                    printResponse(callApi(req));
                }
                case 6 -> {
                    String keyword = readString("Search keyword: ");
                    String req = UdpCodec.buildRequest(Command.ROOM_FIND, keyword);
                    printResponse(callApi(req));
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private void refreshRoomList() {
        String req = UdpCodec.buildRequest(Command.ROOM_LIST);
        printResponse(callApi(req));
    }

    private void assetMenu() {
        while (true) {
            System.out.println("\n=== ASSETS ===");
            System.out.println("1. List all assets");
            System.out.println("2. List assets by room");
            System.out.println("3. Add asset");
            System.out.println("4. Update asset");
            System.out.println("5. Delete asset");
            System.out.println("6. Restore asset");
            System.out.println("7. Filter assets");
            System.out.println("8. Search assets");
            System.out.println("0. Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> {
                    String req = UdpCodec.buildRequest(Command.ASSET_LIST);
                    printResponse(callApi(req));
                }
                case 2 -> {
                    int roomId = readInt("Room ID: ");
                    String req = UdpCodec.buildRequest(Command.ASSET_LIST, String.valueOf(roomId));
                    printResponse(callApi(req));
                }
                case 3 -> {
                    // CL-01: get room list and let user choose room from list
                    System.out.println("--- Room list (choose Room ID below) ---");
                    String listReq = UdpCodec.buildRequest(Command.ROOM_LIST);
                    printResponse(callApi(listReq));
                    int roomId = readInt("Room ID (from list above): ");
                    String name = readString("Asset name: ");
                    String type = readString("Type: ");
                    String location = readString("Location: ");
                    double value = readDouble("Value: ");
                    String req = UdpCodec.buildRequest(Command.ASSET_ADD, name, type, location, 
                        String.valueOf(value), String.valueOf(roomId));
                    printResponse(callApi(req));
                }
                case 4 -> {
                    int id = readInt("Asset ID: ");
                    String name = readString("Asset name: ");
                    String type = readString("Type: ");
                    String location = readString("Location: ");
                    double value = readDouble("Value: ");
                    int roomId = readInt("New room ID: ");
                    String req = UdpCodec.buildRequest(Command.ASSET_UPDATE, String.valueOf(id), name, type, 
                        location, String.valueOf(value), String.valueOf(roomId));
                    printResponse(callApi(req));
                    refreshAssetList(); // CL-03: refresh after update
                }
                case 5 -> {
                    int id = readInt("Asset ID: ");
                    String req = UdpCodec.buildRequest(Command.ASSET_DELETE, String.valueOf(id));
                    printResponse(callApi(req));
                    refreshAssetList(); // CL-03 / BR-03: refresh after delete
                }
                case 6 -> {
                    int id = readInt("Asset ID: ");
                    String req = UdpCodec.buildRequest(Command.ASSET_RESTORE, String.valueOf(id));
                    printResponse(callApi(req));
                }
                case 7 -> {
                    System.out.println("Filter (leave empty if not needed):");
                    String roomId = readString("Room ID: ");
                    String mode = readString("Mode (GE/RANGE): ");
                    String x = readString("Value / Min value: ");
                    String max = readString("Max value (if RANGE): ");
                    String req = UdpCodec.buildRequest(Command.ASSET_FILTER, roomId, mode, x, max);
                    printResponse(callApi(req));
                }
                case 8 -> {
                    String keyword = readString("Search keyword: ");
                    String req = UdpCodec.buildRequest(Command.ASSET_FIND, keyword);
                    printResponse(callApi(req));
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private void refreshAssetList() {
        String req = UdpCodec.buildRequest(Command.ASSET_LIST);
        printResponse(callApi(req));
    }

    private void historyMenu() {
        while (true) {
            System.out.println("\n=== HISTORY ===");
            System.out.println("1. List all history");
            System.out.println("2. History by room");
            System.out.println("0. Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> {
                    String req = UdpCodec.buildRequest(Command.HISTORY_LIST);
                    printResponse(callApi(req));
                }
                case 2 -> {
                    int roomId = readInt("Room ID: ");
                    String req = UdpCodec.buildRequest(Command.HISTORY_LIST, String.valueOf(roomId));
                    printResponse(callApi(req));
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private String callApi(String req) {
        try {
            return api.call(req);
        } catch (Exception e) {
            return "ERROR|CLIENT_ERROR|" + e.getMessage();
        }
    }

    private void printResponse(String resp) {
        String[] parts = UdpCodec.parse(resp);
        if (parts.length == 0) {
            System.out.println("Invalid response");
            return;
        }

        if ("OK".equals(parts[0])) {
            System.out.println("OK " + (parts.length > 2 ? parts[2] : "Done"));
            if (parts.length > 3 && !parts[3].isEmpty()) {
                System.out.println("Data:");
                System.out.println(parts[3]);
            }
        } else if ("ERROR".equals(parts[0])) {
            System.out.println("Error: " + (parts.length > 2 ? parts[2] : "Unknown"));
        } else {
            System.out.println("Response: " + resp);
        }
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}

