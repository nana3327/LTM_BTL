# USE CASE SPECIFICATION
## Hệ thống: Quản lý tài sản trong phòng (UDP Client/Server)

---

## 1. Actors

- **Client**
  - Người quản lý tài sản
  - Thao tác qua **Console Menu** (UdpClientMain + Menu) hoặc **GUI** (ClientFrame + RoomPanel, AssetPanel, HistoryPanel)
- **Server**
  - UDP Server (UdpServerMain + Router)
  - Xử lý nghiệp vụ, truy cập DB, trả kết quả

---

## 2. Danh sách Use Case

| UC-ID | Tên Use Case | Command / Ghi chú |
|------|--------------|-------------------|
| UC-01 | Quản lý phòng | ROOM_LIST, ROOM_ADD, ROOM_UPDATE, ROOM_DELETE, ROOM_RESTORE, ROOM_FIND |
| UC-02 | Quản lý tài sản | ASSET_LIST, ASSET_ADD, ASSET_UPDATE, ASSET_DELETE, ASSET_RESTORE (BR-01: room phải tồn tại) |
| UC-03 | Tìm kiếm & lọc tài sản | ROOM_FIND, ASSET_FIND, ASSET_FILTER (phòng + giá trị GE/RANGE) |
| UC-04 | Xóa & khôi phục dữ liệu | Soft delete + ROOM_RESTORE, ASSET_RESTORE; History (HISTORY_LIST) |
| UC-05 | Phản hồi & đồng bộ dữ liệu | OK/ERROR format; refresh danh sách sau xóa/cập nhật (CL-03, BR-03) |

---

## 3. Chi tiết Use Case

---

### UC-01: Quản lý phòng

#### UC-01.1 Thêm phòng
- Actor: Client
- Mô tả: Tạo phòng mới
- Luồng chính:
  1. Client chọn chức năng thêm phòng
  2. Nhập tên, mô tả
  3. Gửi UDP request
  4. Server sinh `room_id`
  5. Lưu DB
  6. Trả kết quả

---

#### UC-01.2 Cập nhật phòng
- Cập nhật tên, mô tả phòng
- Không thay đổi `room_id`

---

#### UC-01.3 Xóa phòng
- Điều kiện:
  - Chỉ xóa khi **không còn tài sản trong phòng**
- Hình thức:
  - Soft delete
- Sau xóa:
  - Trả lại danh sách phòng

---

#### UC-01.4 Xem danh sách phòng
- Trả về toàn bộ phòng (kể cả đã soft delete; có trường status ACTIVE/DELETED)
- Command: `ROOM_LIST`

#### UC-01.5 Tìm kiếm phòng
- Actor: Client
- Mô tả: Tìm phòng theo từ khóa (tên hoặc mô tả)
- Luồng chính:
  1. Client nhập keyword
  2. Gửi `ROOM_FIND|keyword`
  3. Server query LIKE %keyword% trên name, description
  4. Trả danh sách phòng khớp
- Command: `ROOM_FIND`

#### UC-01.6 Khôi phục phòng
- Khôi phục phòng đã bị soft delete (ROOM_RESTORE|room_id)
- Chỉ khôi phục bản ghi; không kiểm tra ràng buộc asset (asset đã xóa vẫn thuộc room khi restore)

---

### UC-02: Quản lý tài sản

#### UC-02.1 Thêm tài sản
- Actor: Client
- Mô tả: Thêm tài sản vào phòng
- **BR-01:** `room_id` phải tồn tại và chưa bị xóa; nếu không server trả `ERROR|ROOM_NOT_FOUND|...`
- Luồng chính:
  1. Client **lấy danh sách phòng** (ROOM_LIST) và hiển thị (CL-01)
  2. User chọn phòng từ danh sách (nhập room_id)
  3. Nhập thông tin tài sản (name, type, location, value)
  4. Gửi `ASSET_ADD|name|type|location|value|room_id`
  5. Server kiểm tra room tồn tại → sinh `asset_id` → lưu DB → ghi history
  6. Trả OK + asset_id

---

#### UC-02.2 Cập nhật tài sản
- Cập nhật thông tin
- Có thể **chuyển tài sản sang phòng khác**

---

#### UC-02.3 Xóa tài sản
- Soft delete
- Ghi nhận lịch sử xóa

---

#### UC-02.4 Xem danh sách tài sản
- Theo phòng: `ASSET_LIST|room_id`
- Hoặc toàn bộ: `ASSET_LIST`

---

### UC-03: Tìm kiếm & lọc tài sản

#### UC-03.1 Tìm kiếm phòng theo keyword
- Command: `ROOM_FIND|keyword`
- Server tìm trong name, description (LIKE %keyword%)

#### UC-03.2 Tìm kiếm tài sản theo keyword
- Command: `ASSET_FIND|keyword`
- Server tìm trong name, type, location (LIKE %keyword%)

#### UC-03.3 Lọc tài sản theo phòng và/hoặc giá trị
- Command: `ASSET_FILTER|room_id|mode|value_or_min|max?`
- Mode: GE (>= value), RANGE (min–max)
- room_id có thể rỗng (chỉ lọc theo giá trị)

---

### UC-04: Xóa & khôi phục

#### UC-04.1 Xóa phòng (BR-02)
- Chỉ xóa khi **không còn tài sản trong phòng** (countActiveByRoom = 0)
- Nếu còn tài sản → `ERROR|ROOM_NOT_EMPTY|Room has assets`
- Soft delete; ghi history ROOM DELETE

#### UC-04.2 Xóa tài sản
- Soft delete; ghi history ASSET DELETE

#### UC-04.3 Khôi phục tài sản
- Command: `ASSET_RESTORE|asset_id`
- Khôi phục bản ghi đã soft delete; ghi history RESTORE

#### UC-04.4 Khôi phục phòng
- Command: `ROOM_RESTORE|room_id`
- Khôi phục phòng đã soft delete; ghi history

#### UC-04.5 Xem lịch sử
- Command: `HISTORY_LIST` hoặc `HISTORY_LIST|room_id`
- Trả danh sách history (action, entity_type, entity_id, room_id, created_at)

---

### UC-05: Phản hồi & đồng bộ

- Server trả thống nhất (SV-04):
  - Thành công: `OK|code|message|data`
  - Thất bại: `ERROR|code|message`
- **Đồng bộ sau thao tác (CL-03, BR-03):**
  - Sau xóa/cập nhật **phòng** → Client gọi lại ROOM_LIST và hiển thị (refresh)
  - Sau xóa/cập nhật **tài sản** → Client gọi lại ASSET_LIST và hiển thị (refresh)


