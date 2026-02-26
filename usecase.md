# USE CASE SPECIFICATION
## Hệ thống: Quản lý tài sản trong phòng (UDP Client/Server)

---

## Actors
- Client (Console Menu)
- Server (UDP, xử lý nghiệp vụ + DB)

---

## Use Case List
- UC-01: Quản lý phòng
- UC-02: Quản lý tài sản
- UC-03: Tìm kiếm & lọc tài sản
- UC-04: Xóa & khôi phục dữ liệu

---

## UC-01: Quản lý phòng
### UC-01.1 Thêm phòng
- Client nhập thông tin phòng
- Server sinh room_id và lưu DB

### UC-01.2 Cập nhật phòng
- Cập nhật tên, mô tả

### UC-01.3 Xóa phòng (soft delete)
- Chỉ xóa khi không còn tài sản

### UC-01.4 Xem danh sách phòng

---

## UC-02: Quản lý tài sản
### UC-02.1 Thêm tài sản
- Gắn tài sản vào phòng
- Server sinh asset_id

### UC-02.2 Cập nhật tài sản
- Có thể chuyển phòng

### UC-02.3 Xóa tài sản (soft delete)

### UC-02.4 Xem danh sách tài sản

---

## UC-03: Tìm kiếm & lọc
- Theo phòng
- Theo giá trị (>=X, min-max)

---

## UC-04: Khôi phục dữ liệu
- Khôi phục tài sản
- Khôi phục phòng
- Có lưu lịch sử

---

# (erd.md)
## ERD – Quản lý tài sản trong phòng

### Entities

#### ROOM
- room_id (PK)
- name
- description
- created_at
- deleted_at

#### ASSET
- asset_id (PK)
- room_id (FK)
- name
- type
- value
- created_at
- deleted_at

#### ASSET_HISTORY
- history_id (PK)
- asset_id (FK)
- action (DELETE / RESTORE / MOVE)
- action_time
- from_room_id
- to_room_id

#### ROOM_HISTORY
- history_id (PK)
- room_id (FK)
- action
- action_time

### Relationships
- ROOM 1 --- N ASSET
- ASSET 1 --- N ASSET_HISTORY
- ROOM 1 --- N ROOM_HISTORY

