# StudentJobManagement - Quản lý hỗ trợ và tìm việc làm cho sinh viên

Đồ án môn học sử dụng **Java thuần (JDK 17)**, **JDBC**, **Microsoft SQL Server**, hỗ trợ **hai chế độ chạy độc lập** dùng chung một cơ sở dữ liệu và tầng nghiệp vụ (`Model - DAO - Service - Controller`):
- **Chế độ Console (`main.ConsoleMain`)**: Menu văn bản tương tác qua `Scanner`, bảng dữ liệu định dạng `printf`.
- **Chế độ Giao diện Java Swing (`main.GuiMain`)**: Giao diện đồ họa tông xanh dương – trắng – xám nhạt, dùng `CardLayout`, `JTable` và `SwingWorker`.

---

## 1. Tài khoản

Bản công khai chỉ tạo cấu trúc bảng. Hãy đăng ký tài khoản sinh viên trong ứng dụng. Để cấp quyền quản trị, người quản lý cơ sở dữ liệu cần đổi cột role trong bảng Users thành ADMIN cho tài khoản đã xác minh.

---

## 2. Hướng dẫn cài đặt và chạy chương trình

### Bước 1: Cài đặt JDK 17
- Tải và cài đặt **JDK 17** (Oracle JDK hoặc Eclipse Temurin 17).
- Kiểm tra trong CMD/Terminal:
  ```cmd
  java -version
  javac -version
  ```

### Bước 2: Cài đặt Eclipse IDE
- Cài đặt **Eclipse IDE for Java Developers** (phiên bản hỗ trợ Java 17 trở lên).

### Bước 3: Cài đặt SQL Server và SSMS
- Cài đặt **Microsoft SQL Server** (Express hoặc Developer) và **SQL Server Management Studio (SSMS)**.

### Bước 4: Tạo cơ sở dữ liệu bằng SSMS
1. Mở SSMS và kết nối vào SQL Server.
2. Mở file `database/StudentJobManagement.sql`.
3. Chỉ chạy trên máy thử nghiệm. **Script sẽ xóa cơ sở dữ liệu StudentJobManagement nếu đã tồn tại** rồi tạo lại 7 bảng trống. Hãy sao lưu trước khi chạy.

### Bước 5: Bật TCP/IP và SQL Server Authentication
1. Mở **SQL Server Configuration Manager** -> **SQL Server Network Configuration** -> **Protocols for ...**.
2. Bật **TCP/IP** (`Enabled`), mở **Properties** -> tab **IP Addresses** -> mục **IPAll** đặt **TCP Port = `1433`**.
3. Khởi động lại service **SQL Server**.
4. Trong SSMS, chuột phải vào Server -> **Properties** -> **Security** -> chọn **SQL Server and Windows Authentication mode**.
5. Vào **Security** -> **Logins** -> `sa` -> đặt mật khẩu và đảm bảo **Status = Enabled**.

### Bước 6: Import Java Project vào Eclipse
1. Mở Eclipse -> **File** -> **Import...** -> **General** -> **Existing Projects into Workspace**.
2. Chọn thư mục gốc `StudentJobManagement` (workspace hiện tại) -> nhấn **Finish**.

### Bước 7: Kiểm tra Build Path (JDBC Driver & BCrypt)
Thư mục `lib/` đã có sẵn 2 thư viện:
- `lib/mssql-jdbc-12.8.1.jre11.jar`
- `lib/jbcrypt-0.4.jar`

Nếu Eclipse chưa nhận thư viện: chuột phải Project -> **Build Path** -> **Configure Build Path...** -> tab **Libraries** -> **Classpath** -> **Add JARs...** và chọn 2 file `.jar` trong `lib/`.

### Bước 8: Cấu hình file `database.properties`
1. Sao chép file `config/database.properties.example` thành `config/database.properties`.
2. Mở `config/database.properties` và cập nhật đúng thông tin SQL Server của bạn:
   ```properties
   db.url=jdbc:sqlserver://localhost:1433;databaseName=StudentJobManagement;encrypt=true;trustServerCertificate=true;
   db.username=sa
   db.password=MatKhauSqlServerCuaBan
   ```
   *(Lưu ý: Nếu dùng Named Instance, ví dụ `SQLEXPRESS` hoặc `WEBGAME`, có thể cấu hình `instanceName=TEN_INSTANCE;` trong `db.url` hoặc cấu hình port 1433 cố định).*

### Bước 9: Kiểm tra kết nối SQL Server
- Khi chạy `ConsoleMain.java`, chương trình tự động gọi `DBConnection.testConnection()` và hiển thị thông báo kết nối thành công hoặc hướng dẫn khắc phục nếu có lỗi.

### Bước 10: Chạy chế độ Console trong Eclipse
- Mở `src/main/ConsoleMain.java` -> chuột phải -> **Run As** -> **Java Application**.

### Bước 11: Chạy chế độ Java Swing trong Eclipse
- Mở `src/main/GuiMain.java` -> chuột phải -> **Run As** -> **Java Application**.

---

## 3. Biên dịch và chạy bằng CMD / Terminal (Windows)

Mở CMD hoặc PowerShell tại thư mục gốc của dự án:

**1. Biên dịch toàn bộ mã nguồn (UTF-8, JDK 17):**
```cmd
mkdir bin
dir /s /b src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -cp "lib\*" -d bin @sources.txt
del sources.txt
```

**2. Chạy chế độ Console:**
```cmd
chcp 65001
java -Dfile.encoding=UTF-8 -cp "bin;lib\*" main.ConsoleMain
```

**3. Chạy chế độ Java Swing:**
```cmd
java -Dfile.encoding=UTF-8 -cp "bin;lib\*" main.GuiMain
```

---

## 4. Xử lý các lỗi thường gặp

1. **`Không thể đọc file cấu hình 'config/database.properties'`**:
   - Chưa tạo file `config/database.properties` từ `config/database.properties.example`, hoặc đang chạy từ sai thư mục gốc (Working Directory phải là thư mục gốc chứa `config/` và `lib/`).
2. **`The TCP/IP connection to the host localhost, port 1433 has failed`**:
   - Chưa bật TCP/IP cổng 1433 trong SQL Server Configuration Manager hoặc chưa khởi động lại SQL Server service.
3. **`Login failed for user 'sa'`**:
   - Sai mật khẩu trong `config/database.properties`, chưa bật *SQL Server and Windows Authentication mode*, hoặc tài khoản `sa` đang bị Disable.
4. **Lỗi tiếng Việt bị dấu `?` trên Console Windows**:
   - Chạy lệnh `chcp 65001` trước khi chạy `java -Dfile.encoding=UTF-8 ...`.
