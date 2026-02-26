# UDP Asset Manager (Room/Asset) - Java

**Hướng dẫn build và chạy chi tiết:** xem [BUILD_RUN.md](BUILD_RUN.md).

## 1. Mục tiêu
- Client-Server giao tiếp qua UDP
- Quản lý Room và Asset
- Có soft delete + restore (qua history)
- Dữ liệu lưu trong DB (MySQL/MariaDB chạy bằng XAMPP)

## 2. Môi trường
- Windows
- XAMPP (MySQL/MariaDB)
- JDK (khuyến nghị 17)
- NetBeans

## 3. Khởi động DB bằng XAMPP
### 3.1 Bật MySQL
1. Mở **XAMPP Control Panel**
2. Bấm **Start** ở dòng **MySQL**
3. Nếu MySQL không start vì trùng port:
   - Đổi port trong XAMPP (ví dụ 3307)
   - Đồng bộ lại port trong code JDBC URL

### 3.2 Mở phpMyAdmin
- Bấm nút **Admin** ở dòng MySQL  
  hoặc mở trình duyệt:
  - http://localhost/phpmyadmin

### 3.3 Tạo DB và chạy script tạo bảng
1. Trong phpMyAdmin, chọn tab **Databases**
2. Tạo database: `asset_db` (hoặc tên bạn muốn)
3. Chọn DB vừa tạo ở panel bên trái
4. Vào tab **SQL**
5. Paste script tạo bảng (xem mục 6)
6. Bấm **実行 (Execute/Go)**

## 4. Cấu hình DB trong code
Mở file:
- `src/server/dao/Db.java`

Sửa URL cho đúng port + db:
- Nếu port mặc định XAMPP là 3306:
  jdbc:mysql://127.0.0.1:3306/asset_db?useSSL=false&serverTimezone=UTC
- Nếu bạn đổi port 3307:
  jdbc:mysql://127.0.0.1:3307/asset_db?useSSL=false&serverTimezone=UTC

User/Pass:
- USER: root
- PASS: (trống) nếu bạn chưa đặt password

## 5. Cách chạy chương trình
### 5.1 Chạy Server (process 1)
1. Mở NetBeans
2. Run class: `server.UdpServerMain`
3. Console phải hiện:
   UDP Server listening on port 9000

### 5.2 Chạy Client (process 2)
1. Mở thêm 1 cửa sổ NetBeans hoặc run class khác
2. Run class: `client.UdpClientMain`
3. Menu hiện ra, chọn chức năng để thao tác

## 6. Test nhanh
- Add Room
- Add Asset (gắn room_id)
- Delete Room (phòng còn asset -> phải báo lỗi ROOM_NOT_EMPTY)
- Delete Asset (soft delete)
- History list -> Restore

## 7. Ghi chú
- Nếu dữ liệu trả về quá dài, cần giới hạn số dòng hoặc phân trang vì UDP có giới hạn kích thước gói tin.


MySQL chạy bằng XAMPP
Port: 3308
Database: asset_db
User: root
Password: (trống)
