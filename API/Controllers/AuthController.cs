using Dapper;
using Google.Apis.Auth;
using Microsoft.AspNetCore.Mvc;
using MySqlConnector;

namespace NutriFit.API.Controllers
{
    [ApiController]
    [Route("api/[controller]")] // Đường dẫn sẽ là: api/auth
    public class AuthController : ControllerBase
    {
        private readonly IConfiguration _configuration;
        private readonly string _connectionString;

        public AuthController(IConfiguration configuration)
        {
            _configuration = configuration;
            _connectionString = _configuration.GetConnectionString("DefaultConnection");
        }

        // Định nghĩa DTO hứng dữ liệu ngay trong này hoặc chuyển qua thư mục DTOs
        public record LoginRequest(string UsernameOrEmail, string Password);
        [HttpPost("login")] // Endpoint: POST api/auth/login
        public async Task<IActionResult> Login([FromBody] LoginRequest request)
        {
            using var db = new MySqlConnection(_connectionString);

            // Logic truy vấn MySQL
            var query = "SELECT * FROM TaiKhoan WHERE ten_dang_nhap = @Input OR email = @Input OR so_dien_thoai = @Input";
            var user = await db.QueryFirstOrDefaultAsync<dynamic>(query, new { Input = request.UsernameOrEmail });

            if (user == null)
            {
                return Unauthorized(new { message = "Tài khoản không tồn tại!" });
            }

            if (request.Password != user.mat_khau)
            {
                return Unauthorized(new { message = "Sai mật khẩu rồi m ơi!" });
            }

            // Ở đây m kẹp hàm tạo JWT Token vào rồi trả về cho Android là hết bài
            return Ok(new
            {
                message = "Đăng nhập thành công!",
                id = user.id,
                quyenHan = user.quyen_han
            });
        }
        public record GoogleLoginRequest(string IdToken);
        [HttpPost("google")]
        public async Task<IActionResult> GoogleLogin([FromBody] GoogleLoginRequest request)
        {
            try
            {
                // 1. Dùng thư viện Google để kiểm tra xem Token Android gửi lên có chuẩn không (hay token fake)
                var payload = await GoogleJsonWebSignature.ValidateAsync(request.IdToken);

                using var db = new MySqlConnection(_connectionString);

                // 2. Tra trong bảng TaiKhoan xem cái Email này đã tồn tại chưa
                var checkQuery = "SELECT * FROM TaiKhoan WHERE email = @Email";
                var user = await db.QueryFirstOrDefaultAsync<dynamic>(checkQuery, new { Email = payload.Email });

                // 3. NẾU EMAIL CHƯA CÓ -> TỰ ĐỘNG ĐĂNG KÝ TÀI KHOẢN MỚI CHO USER
                if (user == null)
                {
                    var insertQuery = @"
                INSERT INTO TaiKhoan (ten_dang_nhap, email, mat_khau, quyen_han) 
                VALUES (@Username, @Email, @Password, 'user');
                SELECT LAST_INSERT_ID();";

                    // Tạo tự động Username dựa trên tên thật của họ trên Gmail
                    string randomUsername = payload.Name.Replace(" ", "").ToLower() + Random.Shared.Next(100, 999);

                    var newId = await db.ExecuteScalarAsync<int>(insertQuery, new
                    {
                        Username = randomUsername,
                        Email = payload.Email,
                        Password = Guid.NewGuid().ToString()
                    });

                    // Lấy lại thông tin user vừa được tạo
                    user = await db.QueryFirstOrDefaultAsync<dynamic>("SELECT * FROM TaiKhoan WHERE id = @Id", new { Id = newId });
                }

                // 4. ĐĂNG NHẬP THÀNH CÔNG -> Trả dữ liệu về cho Android
                // Chỗ này mốt m kẹp thêm hàm tạo JWT Token vào là hoàn hảo
                return Ok(new
                {
                    message = "Đăng nhập Google thành công!",
                    id = user.id,
                    quyenHan = user.quyen_han,
                    tenDangNhap = user.ten_dang_nhap
                });
            }
            catch (InvalidJwtException)
            {
                // Token hết hạn hoặc sai
                return BadRequest(new { message = "Token Google không hợp lệ!" });
            }
        }

        public record RegisterRequest(string TenDangNhap, string Email, string SoDienThoai, string MatKhau);
        [HttpPost("register")]
        public async Task<IActionResult> Register([FromBody] RegisterRequest request)
        {
            using var db = new MySqlConnection(_connectionString);

            // 1. Lấy hết những thằng bị trùng lên
            var checkQuery = "SELECT ten_dang_nhap, email, so_dien_thoai FROM TaiKhoan WHERE ten_dang_nhap = @Username OR email = @Email OR so_dien_thoai = @Phone";
            var existingUsers = await db.QueryAsync<dynamic>(checkQuery, new
            {
                Username = request.TenDangNhap,
                Email = request.Email,
                Phone = request.SoDienThoai
            });

            bool isUserExist = false, isEmailExist = false, isPhoneExist = false;

            // 2. Xem trùng chính xác cái gì
            foreach (var u in existingUsers)
            {
                if (u.ten_dang_nhap == request.TenDangNhap) isUserExist = true;
                if (u.email == request.Email) isEmailExist = true;
                if (u.so_dien_thoai == request.SoDienThoai) isPhoneExist = true;
            }

            // 3. Trả về chi tiết cho Android biết để nó bôi đỏ
            if (isUserExist || isEmailExist || isPhoneExist)
            {
                return BadRequest(new
                {
                    duplicateUser = isUserExist,
                    duplicateEmail = isEmailExist,
                    duplicatePhone = isPhoneExist
                });
            }

            // 4. Nếu pass qua hết thì Insert vào DB bình thường
            var insertQuery = @"
        INSERT INTO TaiKhoan (ten_dang_nhap, email, so_dien_thoai, mat_khau, quyen_han) 
        VALUES (@Username, @Email, @Phone, @Password, 'user')";

            await db.ExecuteAsync(insertQuery, new
            {
                Username = request.TenDangNhap,
                Email = request.Email,
                Phone = request.SoDienThoai,
                Password = request.MatKhau
            });

            return Ok(new { message = "Đăng ký thành công!" });
        }
    }
}