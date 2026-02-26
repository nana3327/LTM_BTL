# Requirement - Quản lý tài sản trong phòng (UDP Client/Server)

## 1. Tổng quan
- **Chủ đề:** Quản lý tài sản trong phòng  
- **Giao thức:** UDP (Java)  
- **Mục tiêu:** Client kết nối tới Server qua UDP để quản lý **Phòng** và **Tài sản**, đồng thời in/hiển thị danh sách sau các thao tác thêm/sửa/xóa/tìm kiếm.

## 2. Phạm vi chức năng
### 2.1 Quản lý Phòng (Room)
Server phải hỗ trợ các nghiệp vụ:
- Thêm phòng
- Sửa phòng
- Xóa phòng (có điều kiện)
- Tìm kiếm phòng
- Lấy danh sách phòng

### 2.2 Quản lý Tài sản (Asset)
Server phải hỗ trợ các nghiệp vụ:
- Thêm tài sản (tài sản thuộc 1 phòng)
- Sửa tài sản
- Xóa tài sản
- Tìm kiếm tài sản
- Lấy danh sách tài sản
- Lọc/tìm kiếm tài sản theo **phòng** và/hoặc theo **giá trị**

## 3. Đối tượng dữ liệu (Data Model)
### 3.1 Room
- `room_id` (mã phòng) — khóa chính
- `room_name` (tên phòng)
- `description` (mô tả)

### 3.2 Asset
- `asset_id` (mã tài sản) — khóa chính
- `asset_name` (tên tài sản)
- `asset_type` (loại)
- `location` (vị trí trong phòng)
- `value` (giá trị)
- `room_id` (mã phòng) — khóa ngoại tham chiếu `Room.room_id`

### 3.3 Quan hệ
- 1 **Room** có 0..N **Asset**
- 1 **Asset** thuộc đúng 1 **Room**

## 4. Quy tắc nghiệp vụ (Business Rules)
- **BR-01:** Khi thêm tài sản, `room_id` phải tồn tại trong danh sách phòng.
- **BR-02:** **Chỉ được xóa phòng khi không còn tài sản trong phòng.**  
  - Nếu phòng còn tài sản → server trả lỗi, không xóa.
- **BR-03:** Sau khi xóa (phòng hoặc tài sản), client phải hiển thị lại danh sách mới nhất (refresh).

## 5. Yêu cầu phía Client
- **CL-01:** Khi thêm tài sản, client phải:
  - Lấy danh sách phòng từ server
  - Cho người dùng chọn phòng từ danh sách
  - Gửi thông tin tài sản + `room_id` lên server
- **CL-02:** Client hỗ trợ tìm kiếm tài sản theo:
  - Phòng
  - Giá trị (ví dụ: >= X, <= Y, hoặc khoảng giá trị)
- **CL-03:** Client hiển thị:
  - Danh sách phòng
  - Danh sách tài sản
  - Danh sách tài sản sau khi xóa/cập nhật (refresh)

## 6. Yêu cầu phía Server
- **SV-01:** Server nhận request UDP, parse lệnh, thực hiện nghiệp vụ và trả response UDP.
- **SV-02:** Server quản lý dữ liệu Room/Asset (có thể lưu trong DB hoặc in-memory theo yêu cầu bài).
- **SV-03:** Server bắt buộc kiểm tra **BR-02** khi xóa phòng.
- **SV-04:** Server trả kết quả thống nhất:
  - Thành công: mã OK + dữ liệu (nếu có)
  - Thất bại: mã ERROR + lý do

## 7. Gợi ý format giao tiếp UDP (dạng text)
> Phần này là đề xuất để map sang code dễ (có thể chỉnh theo ý thầy)

### 7.1 Cú pháp chung
- Request: `ACTION|payload...`
- Response:
  - `OK|message|data...`
  - `ERROR|message`

### 7.2 Ví dụ ACTION
- Room:
  - `ROOM_LIST`
  - `ROOM_ADD|room_id|room_name|description`
  - `ROOM_UPDATE|room_id|room_name|description`
  - `ROOM_DELETE|room_id`
  - `ROOM_FIND|keyword`
- Asset:
  - `ASSET_LIST`
  - `ASSET_ADD|asset_id|asset_name|asset_type|location|value|room_id`
  - `ASSET_UPDATE|asset_id|asset_name|asset_type|location|value|room_id`
  - `ASSET_DELETE|asset_id`
  - `ASSET_FIND|keyword`
  - `ASSET_FILTER|room_id|min_value|max_value`

## 8. Tiêu chí hoàn thành (Acceptance Criteria)
- **AC-01:** Tạo được ít nhất 2 phòng, thêm được nhiều tài sản vào từng phòng.
- **AC-02:** Thêm tài sản bằng cách **chọn phòng** từ danh sách phòng.
- **AC-03:** Xóa tài sản thành công và danh sách tài sản được refresh.
- **AC-04:** Xóa phòng:
  - Nếu phòng còn tài sản → bị chặn và báo lỗi rõ ràng.
  - Nếu phòng không còn tài sản → xóa thành công và danh sách phòng được refresh.
- **AC-05:** Tìm kiếm/lọc tài sản theo phòng và giá trị hoạt động đúng.

## 9. Các giả định (Assumptions)
- Không yêu cầu đăng nhập/phân quyền (nếu thầy không nói).
- Giá trị `value` là số (int/double) và hợp lệ (>= 0).
- Dữ liệu có thể lưu in-memory trong runtime (nếu không bắt buộc DB).

---

## 10. Rà soát triển khai (Implementation alignment)
- **2.1 Room:** Thêm/Sửa/Xóa/Lấy danh sách + **ROOM_FIND\|keyword** (RoomDao.searchByKeywordAsText, RoomHandler.find).
- **2.2 Asset:** Đủ nghiệp vụ + **ASSET_FIND\|keyword** (AssetDao.searchByKeywordAsText, AssetHandler.find), ASSET_FILTER theo phòng/giá trị.
- **BR-01:** AssetHandler.add kiểm tra room tồn tại (RoomDao.exists); trả ROOM_NOT_FOUND nếu không tồn tại.
- **BR-02:** RoomHandler.delete kiểm tra không còn asset (countActiveByRoom), trả ROOM_NOT_EMPTY nếu còn.
- **BR-03 / CL-03:** Menu gọi refreshRoomList() sau xóa/cập nhật phòng, refreshAssetList() sau xóa/cập nhật tài sản.
- **CL-01:** Khi thêm tài sản, Menu gọi ROOM_LIST in danh sách phòng rồi mới nhập Room ID.
- **CL-02:** Menu có Filter assets (phòng + GE/RANGE giá trị) và Search assets (keyword).
- **SV-01–SV-04:** Router dispatch UDP; response OK\|code\|message\|data / ERROR\|code\|message.
