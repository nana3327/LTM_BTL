# FLOWCHART – QUẢN LÝ TÀI SẢN TRONG PHÒNG (UDP)

Hướng thiết kế đã chốt:
- A: Client menu loop (hoặc GUI), mỗi thao tác = 1 UDP request/response
- B: Server trả code + message (+ data)
- C: Khôi phục qua ROOM_RESTORE / ASSET_RESTORE; xem lịch sử qua HISTORY_LIST
- D: Sau xóa/cập nhật → Client refresh danh sách (CL-03, BR-03)

---

## 1. Flow tổng thể hệ thống
```mermaid
flowchart TD
    A[Start Client] --> B[Hiển thị Menu / GUI]
    B --> C{User chọn chức năng}

    C -->|Rooms| D[Menu Phòng: List / Add / Update / Delete / Restore / Search]
    C -->|Assets| E[Menu Tài sản: List / Add / Update / Delete / Restore / Filter / Search]
    C -->|History| G[Menu History]
    C -->|Thoát| Z[End]

    D --> B
    E --> B
    G --> B
```

---

## 2. Client – Menu loop
```mermaid
flowchart TD
    C1[Client start] --> C2[while(true)]
    C2 --> C3[In menu]
    C3 --> C4[User chọn]
    C4 --> C5[Tạo UDP request]
    C5 --> C6[Gửi request]
    C6 --> C7[Nhận response]
    C7 --> C8[Xử lý code + message]
    C8 --> C2
```

---

## 3. UC-01 – Quản lý phòng

### 3.1 Thêm phòng
```mermaid
flowchart TD
    A[Client Add Room] --> B[Nhập tên + mô tả]
    B --> C[Gửi ROOM_ADD|name|description]
    C --> D[Server sinh room_id]
    D --> E[Lưu DB + history]
    E --> F[Trả OK room_id]
    F --> G[Client hiển thị]
```

### 3.2 Xóa phòng (có điều kiện, BR-02)
```mermaid
flowchart TD
    A[Client Delete Room] --> B[Gửi ROOM_DELETE]
    B --> C[Server countActiveByRoom]
    C -->|Có asset| D[ERROR ROOM_NOT_EMPTY]
    C -->|Không| E[Soft delete room]
    E --> F[Lưu history ROOM DELETE]
    F --> G[Trả OK]
    G --> H[Client refresh: ROOM_LIST]
```

---

## 4. UC-02 – Quản lý tài sản

### 4.1 Thêm tài sản (CL-01, BR-01)
```mermaid
flowchart TD
    A[Client Add Asset] --> B[Gửi ROOM_LIST]
    B --> C[Hiển thị danh sách phòng]
    C --> D[User chọn room_id]
    D --> E[Nhập thông tin asset]
    E --> F[Gửi ASSET_ADD]
    F --> G{Server: room tồn tại?}
    G -->|Không| H[ERROR ROOM_NOT_FOUND]
    G -->|Có| I[Sinh asset_id, lưu DB, history]
    I --> J[Trả OK]
```

### 4.2 Chuyển phòng / Cập nhật tài sản
```mermaid
flowchart TD
    A[Client Update Asset] --> B[Nhập asset_id + room mới]
    B --> C[Gửi UPDATE_ASSET]
    C --> D[Server update asset]
    D --> E[Lưu history MOVE]
    E --> F[Trả OK]
```

### 4.3 Xóa tài sản
```mermaid
flowchart TD
    A[Client Delete Asset] --> B[Gửi ASSET_DELETE]
    B --> C[Soft delete asset]
    C --> D[Lưu history DELETE]
    D --> E[Trả OK]
    E --> F[Client refresh: ASSET_LIST]
```

---

## 5. UC-03 – Tìm kiếm & lọc

### 5.1 Tìm kiếm phòng (ROOM_FIND)
```mermaid
flowchart TD
    A[Client] --> B[Nhập keyword]
    B --> C[Gửi ROOM_FIND|keyword]
    C --> D[Server LIKE name/description]
    D --> E[Trả danh sách phòng]
```

### 5.2 Tìm kiếm tài sản (ASSET_FIND)
```mermaid
flowchart TD
    A[Client] --> B[Nhập keyword]
    B --> C[Gửi ASSET_FIND|keyword]
    C --> D[Server LIKE name/type/location]
    D --> E[Trả danh sách tài sản]
```

### 5.3 Lọc tài sản (ASSET_FILTER)
```mermaid
flowchart TD
    A[Client Search/Filter] --> B[Nhập room_id, mode GE/RANGE, value]
    B --> C[Gửi ASSET_FILTER]
    C --> D[Server query DB]
    D --> E[Trả danh sách asset]
```

---

## 6. UC-04 – Khôi phục & History

### 6.1 Xem lịch sử
```mermaid
flowchart TD
    A[Client] --> B[Gửi HISTORY_LIST hoặc HISTORY_LIST|room_id]
    B --> C[Server trả danh sách history]
    C --> D[Client hiển thị]
```

### 6.2 Khôi phục phòng / tài sản
```mermaid
flowchart TD
    A[Client Restore] --> B[Gửi ROOM_RESTORE hoặc ASSET_RESTORE]
    B --> C[Server restore bản ghi]
    C --> D[Lưu history RESTORE]
    D --> E[Trả OK]
```

---

## 7. Format phản hồi Server
```mermaid
flowchart TD
    A[Server xử lý] --> B{Kết quả}
    B -->|OK| C[OK | CODE | message | data]
    B -->|ERROR| D[ERROR | CODE | message]
```

