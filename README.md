# NutriFit - Ứng dụng quản lý dinh dưỡng và tập luyện

## 📝 Giới thiệu dự án
NutriFit là ứng dụng hỗ trợ người dùng theo dõi chế độ dinh dưỡng, quản lý calo và lên kế hoạch tập luyện cá nhân hóa, giúp duy trì lối sống lành mạnh.

## 🚀 Công nghệ sử dụng
* **Backend:** ASP.NET Core (C#), Entity Framework Core
* **Database:** MySQL
* **Frontend:** Android Studio (Java/Kotlin)
* **Tools:** Visual Studio Code, Git/GitHub

## 🛠 Chức năng chính
* Đăng ký/Đăng nhập người dùng.
* Theo dõi chỉ số dinh dưỡng hằng ngày.
* Tương tác dữ liệu từ App Android thông qua API.

## 👥 Thành viên nhóm
STT | Họ và tên | MSSV | Vai trò chính trong dự án |
| :--- | :--- | :--- | :--- |
| 1 | **Trần Quỳnh Như** | 2400008936 | **Leader**: Setup Base Code MVVM, Git, Ráp nối giao diện & Dữ liệu, Fix bug & Đóng gói APK, Test |
| 2 | **Nguyễn Ngọc Dũng** | 24000008480 | **UI/UX & FE**: Chốt sơ đồ tính năng, Thiết kế Figma, Code giao diện XML/Jetpack Compose |
| 3 | **Nguyễn Hoàng Duy** | 2400008459 | **Database**: Thiết kế sơ đồ thực thể, cấu trúc bảng và cấu hình Room Database |
| 4 | **Lên Minh Khoa** | 2400003471 | **Logic Developer**: Viết ViewModel, xử lý thuật toán đếm Calo, cấu hình mã hóa bảo mật dữ liệu |
## 📦 Hướng dẫn cài đặt

### Backend (thư mục `API`):
1. Cài MySQL, tạo database bằng cách chạy file `API/NutriFit.sql` (file này tự tạo database `NutriFitDB` và toàn bộ bảng cần thiết):
   ```
   mysql -u root -p < API/NutriFit.sql
   ```
2. Copy file mẫu `API/appsettings.Example.json` thành `API/appsettings.json`, rồi sửa lại đúng user/mật khẩu MySQL của bạn trong `ConnectionStrings:DefaultConnection`.
   *(File `appsettings.json` chứa mật khẩu thật nên không được đưa lên Git — mỗi máy phải tự tạo file này một lần.)*
3. Mở thư mục `API` trong Visual Studio / VS Code, chạy lệnh:
   ```
   dotnet run
   ```
   API sẽ chạy ở `http://localhost:5104` (xem Swagger UI tại `http://localhost:5104/swagger` để test thử các endpoint).

### Android App (thư mục `FE`):
1. Mở thư mục `FE` bằng Android Studio.
2. Đảm bảo Backend (`API`) đang chạy.
3. Nếu chạy trên máy ảo (emulator), giữ nguyên URL mặc định `http://10.0.2.2:5104/` trong `RetrofitClient.java` (địa chỉ này tự trỏ về `localhost` của máy tính). Nếu chạy trên điện thoại thật, đổi `10.0.2.2` thành địa chỉ IP LAN của máy tính đang chạy API.
4. Nhấn **Run** để khởi chạy ứng dụng.

*Lưu ý: nút "Đăng nhập bằng Google" cần tự cấu hình Google OAuth Client ID riêng, chưa được thiết lập sẵn trong repo này.*
