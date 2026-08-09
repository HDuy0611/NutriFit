CREATE DATABASE NutriFitDB;
USE NutriFitDB;

-- PHẦN 1: TẠO CẤU TRÚC CÁC BẢNG (TABLES)
-- Bảng 1: Tài khoản người dùng đăng nhập
CREATE TABLE TaiKhoan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE, 
    email VARCHAR(100) NOT NULL UNIQUE,         
    so_dien_thoai VARCHAR(15) NULL UNIQUE,
    mat_khau VARCHAR(255) NOT NULL,
    quyen_han VARCHAR(20) DEFAULT 'user'    
);

-- Bảng 2: Thông tin cá nhân chi tiết (Profile)
CREATE TABLE HoSoNguoiDung (
    id_tai_khoan INT PRIMARY KEY,
    ho_ten VARCHAR(100),
    gioi_tinh VARCHAR(10),
    chieu_cao FLOAT,
    can_nang FLOAT,
    muc_tieu VARCHAR(50),
    anh_dai_dien VARCHAR(500),
    FOREIGN KEY (id_tai_khoan) REFERENCES TaiKhoan(id) ON DELETE CASCADE
);

-- Bảng 3: Danh sách các bài tập 
CREATE TABLE BaiTap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nhom_co VARCHAR(100) NOT NULL,
    ten_bai_tap VARCHAR(255) NOT NULL,
    mo_ta TEXT,
    hinh_anh_url VARCHAR(500)
);

-- Bảng 4: Lịch tập theo ngày
CREATE TABLE LichTap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_nguoi_dung INT,
    ngay_tap DATE NOT NULL, -- Định dạng chuẩn: YYYY-MM-DD
    ghi_chu TEXT,
    FOREIGN KEY (id_nguoi_dung) REFERENCES TaiKhoan(id) ON DELETE CASCADE
);

-- Bảng 5: Chi tiết bài tập trong ngày đó
CREATE TABLE ChiTietLichTap (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_lich_tap INT NOT NULL,
    id_bai_tap INT NOT NULL,
    gio_tap VARCHAR(10) NOT NULL,
    FOREIGN KEY (id_lich_tap) REFERENCES LichTap(id) ON DELETE CASCADE,
    FOREIGN KEY (id_bai_tap) REFERENCES BaiTap(id) ON DELETE CASCADE
);

-- Bảng 6: Nhật ký ăn uống thực tế 
CREATE TABLE NhatKyAnUong (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_nguoi_dung INT,
    ngay_an DATE NOT NULL,
    bua_an VARCHAR(50),            
    ten_mon_an VARCHAR(255) NOT NULL,
    calo_thuc_te INT NOT NULL,
    protein FLOAT DEFAULT 0,
    carbs FLOAT DEFAULT 0,
    fat FLOAT DEFAULT 0,
    api_food_id VARCHAR(100) NULL,
    FOREIGN KEY (id_nguoi_dung) REFERENCES TaiKhoan(id) ON DELETE CASCADE
);

-- Bảng 7: Theo dõi cân nặng theo thời gian để vẽ biểu đồ
CREATE TABLE TheoDoiSucKhoe (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_nguoi_dung INT,
    ngay_ghi_nhan DATE NOT NULL,
    can_nang_hien_tai FLOAT NOT NULL,
    FOREIGN KEY (id_nguoi_dung) REFERENCES TaiKhoan(id) ON DELETE CASCADE
);

-- Bảng 8: Nhật ký uống nước (chỉ cần số ml, không phân loại)
CREATE TABLE NhatKyUongNuoc (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_nguoi_dung INT,
    ngay_uong DATE NOT NULL,
    so_ml INT NOT NULL,
    FOREIGN KEY (id_nguoi_dung) REFERENCES TaiKhoan(id) ON DELETE CASCADE
);

-- DỮ LIỆU MẪU
-- 1. Thêm user
INSERT INTO TaiKhoan (ten_dang_nhap, email, so_dien_thoai, mat_khau, quyen_han) VALUES
('test', 'testn@gmail.com', '0123456789', '123456', 'user'),  
('test1', 'test1@gmail.com', '0123456798', '123456', 'user'),     
('admin', 'admin@gmail.com', NULL, 'admin123', 'admin');   

-- 2. Thêm hồ sơ
INSERT INTO HoSoNguoiDung (id_tai_khoan, ho_ten, gioi_tinh, chieu_cao, can_nang, muc_tieu) VALUES
(1, 'Nguyễn Ngọc Dũng', 'Nam', 170.5, 85.0, 'Tăng cơ'),
(2, 'Trần Quỳnh Như', 'Nữ', 160.0, 60.2, 'Giảm cân');

-- 3. Bài tập cho 7 ô giao diện
INSERT INTO BaiTap (nhom_co, ten_bai_tap, mo_ta, hinh_anh_url) VALUES
-- 1. CƠ NGỰC
('Ngực', 'Đẩy tạ đòn trên ghế phẳng', 'Tác dụng: Phát triển toàn diện cơ ngực giữa, tăng cường độ dày và sức mạnh cho thân trên.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Barbell-Bench-Press.gif'),
('Ngực', 'Đẩy tạ đơn ghế dốc lên', 'Tác dụng: Tập trung kích thích phần ngực trên, giúp ngực cắt nét rõ ràng và đầy đặn hơn.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Incline-Dumbbell-Press.gif'),
('Ngực', 'Banh ngực tạ đơn', 'Tác dụng: Ép và kéo dãn cơ ngực tối đa, tạo rãnh ngực sâu và mở rộng lồng ngực.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Fly.gif'),
('Ngực', 'Hít đất cơ bản', 'Tác dụng: Bài tập bodyweight kinh điển giúp săn chắc ngực, tay sau và tăng sức bền cốt lõi.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Push-Up.gif'),
('Ngực', 'Ép ngực với cáp', 'Tác dụng: Duy trì sức căng liên tục lên cơ ngực trong suốt chuyển động, giúp cơ ngực phát triển đồng đều.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Cable-Crossover.gif'),

-- 2. CƠ BỤNG 
('Bụng', 'Gập bụng cơ bản', 'Tác dụng: Siết chặt và tạo múi cho vùng bụng trên, giúp vòng 2 thon gọn săn chắc.', 'https://fitnessprogramer.com/wp-content/uploads/2015/11/Crunch.gif'),
('Bụng', 'Nhảy đầu gối cao', 'Tác dụng: nhắm vào cơ xiên, cơ chân, cơ hông và cơ gập hông, đồng thời hoạt động trên đùi, gân đầu gối, cơ tứ đầu và vai.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/High-Knee-Skips_Cardio.gif'),
('Bụng', 'Plank toàn thân', 'Tác dụng: một bài tập hiệu quả giúp tăng sự ổn định ở vùng lõi, cột sống và hông bằng cách cung cấp sự co thắt đẳng áp.', 'https://fitnessprogramer.com/wp-content/uploads/2025/07/body-saw-plank.gif'),
('Bụng', 'Gập bụng đạp xe', 'Tác dụng: Đốt mỡ và cắt nét hoàn hảo cho nhóm cơ liên sườn hai bên hông.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Bicycle-Crunch.gif'),
('Bụng', 'Gập bụng nâng chân', 'Tác dụng: Nó nhắm vào cơ bụng dưới và bụng trên cùng một lúc: Bài tập giòn giã với nâng chân nhắm vào cơ bụng trực tràng và cơ xiên, để cơ bụng trên và cơ bụng dưới phát triển đồng thời.', 'https://fitnessprogramer.com/wp-content/uploads/2021/05/Crunch-With-Leg-Raise.gif'),

-- 3. CƠ TAY 
('Tay', 'Cuốn tạ đơn tập bắp tay trước', 'Tác dụng: Tăng kích thước bắp tay trước (chuột), giúp cánh tay trông to khỏe hơn.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Curl.gif'),
('Tay', 'Kéo cáp đè xuống tập tay sau', 'Tác dụng: Săn chắc bắp tay sau, khắc phục triệt để tình trạng mỡ thừa lỏng lẻo ở cánh tay.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Pushdown.gif'),
('Tay', 'Dây cáp (Hammer Curl)', 'Tác dụng: Sự phát triển của cơ cánh tay giúp tăng cường khả năng cầm nắm của bạn và có thể làm cho cơ cánh tay của bạn trông khỏe hơn và đồ sộ hơn.', 'https://fitnessprogramer.com/wp-content/uploads/2021/06/rope-bicep-curls.gif'),
('Tay', 'Kéo cáp một tay (Preacher Curl)', 'Tác dụng: Cải thiện mất cân bằng cơ, tăng kích hoạt cơ bắp, hỗ trợ chuyển động trong khi cơ gấp cổ tay hoạt động như chất ổn định.', 'https://fitnessprogramer.com/wp-content/uploads/2021/04/cable-preacher-curls.gif'),
('Tay', 'Kéo xà', 'Tác dụng: Trở nên mạnh mẽ, khiến các động tác kéo lên hoàn toàn trở nên dễ dàng hơn.', 'https://fitnessprogramer.com/wp-content/uploads/2021/04/Brachialis-Pull-up.gif'),

-- 4. CƠ VAI 
('Vai', 'Đẩy tạ (Dumbbell Push Press)', 'Tác dụng: chủ yếu nhắm vào các cơ của phần trên cơ thể, bao gồm vai (cơ delta), cơ tam đầu và ngực.', 'https://fitnessprogramer.com/wp-content/uploads/2023/10/Dumbbell-Push-Press.gif'),
('Vai', 'Nâng tạ đơn hai bên (Lateral Raise)', 'Tác dụng: Cô lập và phát triển cơ vai giữa, giúp vai tròn trịa và tạo ảo giác eo nhỏ lại.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Lateral-Raise.gif'),
('Vai', 'Kéo cáp về phía trước', 'Tác dụng: sự phát triển cơ bắp và tăng sức mạnh phụ thuộc trực tiếp vào mức độ căng cơ trong quá trình tập luyện, máy cáp làm mỏi cơ nhanh hơn và tăng sức mạnh hơn.', 'https://fitnessprogramer.com/wp-content/uploads/2021/08/Two-Arm-Cable-Front-Raise.gif'),
('Vai', 'Nâng tạ đơn trước mặt', 'Tác dụng: Tập trung cô lập phần vai trước, bổ trợ cực tốt cho các bài tập đẩy ngực nặng.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Front-Raise.gif'),
('Vai', 'Nâng tạ (Dumbbell Raise)', 'Tác dụng: ăng cường cơ hình thang giúp ổn định cổ và lưng, cũng như giảm căng cơ cổ và vai.', 'https://fitnessprogramer.com/wp-content/uploads/2021/04/Dumbbell-Raise.gif'),

-- 5. CƠ CHÂN
('Chân', 'Ngồi xổm nâng tạ', 'Tác dụng: Cải thiện độ sâu ngồi xổm, tăng cường sức khỏe, thúc đẩy gập lưng ở mắt cá chân và cải thiện cơ học chuyển động ở hông..', 'https://fitnessprogramer.com/wp-content/uploads/2025/07/Heel-Elevated-Goblet-Squat.gif'),
('Chân', 'Gập gối', 'Tác dụng: Phát triển cơ bắp, cân bằng phối hợp và ổn định cốt lõi, ổn định khớp vận động và phòng ngừa chấn thương.', 'https://fitnessprogramer.com/wp-content/uploads/2023/07/bodyweight-lunges.gif'),
('Chân', 'Bước gập gối tạ đơn (Lunges)', 'Tác dụng: Cải thiện khả năng thăng bằng cơ thể, làm săn chắc vùng hông và đùi trong.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Lunge.gif'),
('Chân', 'Cử tạ ngồi xổm', 'Tác dụng: Xây dựng sức mạnh toàn thân, tăng cường xương khớp, tăng cường chuyển động chức năng.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/BARBELL-SQUAT.gif'),
('Chân', 'Máy ép chân (Leg Press)', 'Tác dụng: Tăng nồng độ hormone tăng trưởng và testosterone, kích thích sự phát triển cơ bắp và phát triển đôi chân khỏe hơn, rõ ràng hơn.', 'https://fitnessprogramer.com/wp-content/uploads/2015/11/Leg-Press.gif'),

-- 6. CƠ MÔNG
('Mông', 'Gập gối nâng tạ hai bên (Cossack Squat)', 'Tác dụng: Cải thiện khả năng vận động của phần dưới cơ thể, Tăng cường sự cân bằng phối hợp và tính linh hoạt.', 'https://fitnessprogramer.com/wp-content/uploads/2024/09/dumbbell-cossack-squat.gif'),
('Mông', 'Deadlift Romania', 'Tác dụng: Xây dựng sức mạnh và khối lượng cơ bắp trong các cơ được nhắm mục tiêu. Chúng liên quan đến mức độ kích hoạt cơ bắp cao, kích thích tăng trưởng và phát triển cơ bắp.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Barbell-Romanian-Deadlift.gif'),
('Mông', 'Đẩy hông với tạ đòn (Hip Thrust)', 'Tác dụng: Bài tập xây dựng vòng 3 tối ưu nhất, kích thích cơ mông phát triển cực đại.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/Barbell-Hip-Thrust.gif'),
('Mông', 'Hít xì dầu (Squat)', 'Tác dụng: Nhắm mục tiêu vào đùi trong và mông, cải thiện khả năng vận động của hông và háng.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/BODYWEIGHT-SUMO-SQUAT.gif'),
('Mông', 'Nâng hông sang ngang', 'Tác dụng: Biến thể squat mở rộng chân tập trung ép sâu vào vùng mông và đùi trong.', 'https://fitnessprogramer.com/wp-content/uploads/2021/05/Bridge-Hip-Abduction.gif'),

-- 7. CARDIO
('Cardio', 'Burpee với chống đẩy', 'Tác dụng: Tăng cường sức bền tim mạch bằng cách tham gia liên tục vào các nhóm cơ lớn, đốt cháy một lượng lớn calo giảm mỡ nhanh.', 'https://fitnessprogramer.com/wp-content/uploads/2025/08/Burpee-with-Push-Up.gif'),
('Cardio', 'Chống đẩy và nâng gối', 'Tác dụng: Hoạt động ngực, cánh tay, cốt lõi, cơ mông và chân trong một chuyển động duy nhất, nỗ lực cao, tăng nhịp tim nhanh chóng lý tưởng cho việc điều hòa và giảm mỡ.', 'https://fitnessprogramer.com/wp-content/uploads/2023/10/Navy-Seal-Burpee.gif'),
('Cardio', 'Cử tạ (Kettlebell Swings)', 'Tác dụng: Tập luyện toàn thân, điều hòa tim mạch, đốt cháy chất béo.', 'https://fitnessprogramer.com/wp-content/uploads/2021/09/Kettlebell-Swings.gif'),
('Cardio', 'Nhảy nhanh (Snap Jumps)', 'Tác dụng: cải thiện sức khỏe tim mạch, sức chịu đựng và sức bền của bạn, tập luyện toàn thân vào nhiều nhóm cơ, bao gồm ngực, cánh tay, vai, cơ mông và chân.', 'https://fitnessprogramer.com/wp-content/uploads/2021/02/SNAP-JUMPS.gif'),
('Cardio', 'Nâng tạ số 8', 'Tác dụng: Tăng sức bền cho thân trên, đốt mỡ bụng cực tốt.', 'https://fitnessprogramer.com/wp-content/uploads/2022/09/Kettlebell-Figure-8.gif');

-- 4. Thêm lịch tập mẫu
INSERT INTO LichTap (id, id_nguoi_dung, ngay_tap, ghi_chu) VALUES
(1, 1, '2026-07-17', 'Buổi tập Thứ Sáu năng suất');

-- 5. Dữ liệu mẫu bảng Chi Tiết Lịch Tập
INSERT INTO ChiTietLichTap (id_lich_tap, id_bai_tap, gio_tap) VALUES
(1, 13, '06:30'),
(1, 1, '17:30');

-- 6. Nhật ký ăn uống & Theo dõi sức khỏe 
INSERT INTO NhatKyAnUong (id_nguoi_dung, ngay_an, bua_an, ten_mon_an, calo_thuc_te, protein, carbs, fat, api_food_id) VALUES
(1, '2026-07-16', 'Sáng', 'Phở bò', 450, 30.5, 50.0, 15.2, 'API_PHO_123'),
(2, '2026-07-16', 'Sáng', 'Phở bò', 450, 30.5, 50.0, 15.2, 'API_PHO_123');

INSERT INTO TheoDoiSucKhoe (id_nguoi_dung, ngay_ghi_nhan, can_nang_hien_tai) VALUES
(1, '2026-06-16', 85.0),
(1, '2026-07-16', 84.2);