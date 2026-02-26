# Hướng dẫn build và chạy dự án LTM

## Thứ tự chạy (quan trọng)

1. **Chạy Server trước:** Run File `UdpServerMain.java` (hoặc Run Project) → đợi thấy dòng "UDP Server listening on port 9001".
2. **Chạy Client sau:** Run File `UdpClientMain.java` (menu console) hoặc Run File `client.ui.ClientFrame` (giao diện GUI).
3. **Không chạy hai Server cùng lúc.** Nếu báo "Port 9001 is already in use" → tắt process đang chiếm port (taskkill) hoặc Stop server cũ trong NetBeans rồi mới Run lại Server.

Trong NetBeans đã bật **UTF-8** (`-Dfile.encoding=UTF-8`) để menu tiếng Việt hiển thị đúng.

---

## 1. Yêu cầu hệ thống

- **JDK 17** trở lên (để dùng cú pháp text blocks trong code)
- **MySQL** (hoặc MariaDB qua XAMPP) – mặc định port `3306`
- **MySQL Connector/J** (driver JDBC) – dùng khi build/chạy bằng dòng lệnh

---

## 2. Cấu hình database

### 2.1 Bật MySQL (XAMPP)

1. Mở **XAMPP Control Panel**
2. Bấm **Start** tại **MySQL**
3. Nếu đổi port (ví dụ 3307, 3308), nhớ sửa trong code (mục 2.3)

### 2.2 Tạo database và bảng

1. Mở **phpMyAdmin**: http://localhost/phpmyadmin (hoặc port tương ứng).
2. Tạo database tên **`ltm_db`** (hoặc đổi tên và sửa trong `Db.java`).
3. Chọn database `ltm_db` → tab **SQL** → dán và **Thực thi** đoạn sau:

```sql
-- Bảng phòng
CREATE TABLE room (
    room_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    deleted_at  DATETIME NULL
);

-- Bảng tài sản
CREATE TABLE asset (
    asset_id    INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    type        VARCHAR(100),
    location    VARCHAR(255),
    value       DOUBLE DEFAULT 0,
    room_id     INT NOT NULL,
    deleted_at  DATETIME NULL,
    FOREIGN KEY (room_id) REFERENCES room(room_id)
);

-- Bảng lịch sử
CREATE TABLE history (
    history_id   INT AUTO_INCREMENT PRIMARY KEY,
    action       VARCHAR(50) NOT NULL,
    entity_type  VARCHAR(50) NOT NULL,
    entity_id    INT NOT NULL,
    room_id      INT NOT NULL,
    old_room_id  INT NULL,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### 2.3 Cấu hình trong code

Mở **`src/server/dao/Db.java`** và chỉnh cho đúng:

- **URL**: `jdbc:mysql://localhost:3306/ltm_db` (đổi port nếu dùng 3307, 3308…)
- **USER**: `root`
- **PASSWORD**: `""` hoặc mật khẩu MySQL của bạn

Ví dụ port 3308:

```java
private static final String URL = "jdbc:mysql://localhost:3308/ltm_db?useSSL=false&serverTimezone=UTC";
```

---

## 3. Build và chạy

### Cách 1: Dùng IDE (NetBeans / IntelliJ / Eclipse)

**Build:** IDE tự compile khi mở project (source root: `LTM/src`).

**Thêm thư viện MySQL:**

- Tải [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (file `.jar`).
- Trong project: Add JAR / Add Library → trỏ tới file `mysql-connector-j-*.jar`.

**Chạy Server:**

- Run class: **`server.UdpServerMain`**
- Console hiện: `UDP Server listening on port 9000`

**Chạy Client:**

- Run class: **`client.UdpClientMain`**
- Có thể truyền tham số: `localhost 9000` (host port). Mặc định: `localhost`, port `9000`.

---

### Cách 2: Dòng lệnh (Command line)

**Bước 1:** Tải MySQL Connector/J, giải nén và đặt file `mysql-connector-j-*.jar` vào thư mục, ví dụ: `LTM/lib/mysql-connector-j-8.0.33.jar`.

**Bước 2:** Mở terminal tại thư mục **`LTM`** (cùng cấp với `src`).

**Build (compile):**

```bash
# Windows (cmd)
javac -cp "lib\*" -d out src\common\*.java src\server\dao\*.java src\server\handler\*.java src\server\*.java src\client\*.java

# Windows (PowerShell) hoặc Linux/macOS
javac -cp "lib/*" -d out src/common/*.java src/server/dao/*.java src/server/handler/*.java src/server/*.java src/client/*.java
```

**Chạy Server:**

```bash
# Windows
java -cp "out;lib\*" server.UdpServerMain

# Linux / macOS
java -cp "out:lib/*" server.UdpServerMain
```

**Chạy Client** (mở terminal thứ hai):

```bash
# Windows
java -cp "out;lib\*" client.UdpClientMain

# Có thể chỉ định host và port
java -cp "out;lib\*" client.UdpClientMain localhost 9000

# Linux / macOS
java -cp "out:lib/*" client.UdpClientMain
java -cp "out:lib/*" client.UdpClientMain localhost 9000
```

---

## 4. Thứ tự chạy và test nhanh

1. **Bật MySQL** (XAMPP).
2. **Chạy Server** trước (`server.UdpServerMain`).
3. **Chạy Client** sau (`client.UdpClientMain`).
4. Trong menu client:
   - Thêm phòng (Room) → Thêm tài sản (Asset) gắn với phòng
   - Xóa phòng khi còn tài sản → phải báo lỗi **ROOM_NOT_EMPTY**
   - Xóa tài sản (soft delete) → Xem lịch sử → Khôi phục nếu cần

---

## 5. Lỗi thường gặp

| Lỗi | Cách xử lý |
|-----|------------|
| `MySQL JDBC Driver not found` | Thêm file `mysql-connector-j-*.jar` vào classpath (lib và `-cp` khi javac/java). |
| `Access denied` / `Unknown database` | Kiểm tra USER, PASSWORD và tên database trong `Db.java`; đảm bảo đã tạo `ltm_db` và bảng. |
| `Connection refused` (port 3306) | Bật MySQL trong XAMPP; nếu đổi port thì sửa URL trong `Db.java`. |
| Client không kết nối được server | Đảm bảo Server đã chạy; kiểm tra firewall; client dùng đúng host/port (mặc định `localhost` 9000). |

Nếu bạn dùng **database khác** (ví dụ `asset_db` như trong README.md), chỉ cần đổi tên database trong script SQL và trong `Db.java` cho thống nhất.
