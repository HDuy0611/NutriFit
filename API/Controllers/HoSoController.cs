using Dapper;
using Microsoft.AspNetCore.Mvc;
using MySqlConnector;

namespace NutriFit.API.Controllers
{
    [ApiController]
    [Route("api/[controller]")] // Đường dẫn sẽ là: api/hoso
    public class HoSoController : ControllerBase
    {
        private readonly string _connectionString;

        public HoSoController(IConfiguration configuration)
        {
            _connectionString = configuration.GetConnectionString("DefaultConnection")
                ?? throw new ArgumentNullException("Không tìm thấy chuỗi kết nối CSDL!");
        }

        // =======================================================
        // API 1: LẤY HỒ SƠ (NỐI TaiKhoan + HoSoNguoiDung)
        // =======================================================
        [HttpGet("{idTaiKhoan}")]
        public async Task<IActionResult> GetHoSo(int idTaiKhoan)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);

                // LEFT JOIN vì tài khoản có thể chưa có dòng HoSoNguoiDung tương ứng
                var query = @"SELECT tk.id AS IdTaiKhoan,
                                     tk.ten_dang_nhap AS TenDangNhap,
                                     tk.email AS Email,
                                     hs.ho_ten AS HoTen,
                                     hs.gioi_tinh AS GioiTinh,
                                     hs.chieu_cao AS ChieuCao,
                                     hs.can_nang AS CanNang,
                                     hs.muc_tieu AS MucTieu,
                                     hs.anh_dai_dien AS AnhDaiDien
                              FROM TaiKhoan tk
                              LEFT JOIN HoSoNguoiDung hs ON hs.id_tai_khoan = tk.id
                              WHERE tk.id = @IdTaiKhoan";

                var hoSo = await db.QueryFirstOrDefaultAsync<dynamic>(query, new { IdTaiKhoan = idTaiKhoan });

                if (hoSo == null)
                {
                    return NotFound(new { success = false, message = "Không tìm thấy tài khoản!" });
                }

                return Ok(new { success = true, data = hoSo });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi Server: " + ex.Message });
            }
        }

        // =======================================================
        // API 2: CẬP NHẬT HỒ SƠ (UPSERT VÀO HoSoNguoiDung)
        // =======================================================
        [HttpPut("{idTaiKhoan}")]
        public async Task<IActionResult> UpdateHoSo(int idTaiKhoan, [FromBody] UpdateHoSoRequest request)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);

                var checkQuery = "SELECT id_tai_khoan FROM HoSoNguoiDung WHERE id_tai_khoan = @IdTaiKhoan";
                var exists = await db.QueryFirstOrDefaultAsync<int?>(checkQuery, new { IdTaiKhoan = idTaiKhoan });

                if (exists == null)
                {
                    var insertQuery = @"INSERT INTO HoSoNguoiDung (id_tai_khoan, ho_ten, gioi_tinh, chieu_cao, can_nang, muc_tieu)
                                         VALUES (@IdTaiKhoan, @HoTen, @GioiTinh, @ChieuCao, @CanNang, @MucTieu)";
                    await db.ExecuteAsync(insertQuery, new
                    {
                        IdTaiKhoan = idTaiKhoan,
                        request.HoTen,
                        request.GioiTinh,
                        request.ChieuCao,
                        request.CanNang,
                        request.MucTieu
                    });
                }
                else
                {
                    var updateQuery = @"UPDATE HoSoNguoiDung
                                         SET ho_ten = @HoTen, gioi_tinh = @GioiTinh, chieu_cao = @ChieuCao,
                                             can_nang = @CanNang, muc_tieu = @MucTieu
                                         WHERE id_tai_khoan = @IdTaiKhoan";
                    await db.ExecuteAsync(updateQuery, new
                    {
                        IdTaiKhoan = idTaiKhoan,
                        request.HoTen,
                        request.GioiTinh,
                        request.ChieuCao,
                        request.CanNang,
                        request.MucTieu
                    });
                }

                return Ok(new { success = true, message = "Cập nhật hồ sơ thành công!" });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi Server: " + ex.Message });
            }
        }

        // =======================================================
        // API 3: UPLOAD ẢNH ĐẠI DIỆN (LƯU FILE + UPSERT ĐƯỜNG DẪN)
        // =======================================================
        [HttpPost("{idTaiKhoan}/avatar")]
        public async Task<IActionResult> UploadAvatar(int idTaiKhoan, IFormFile file)
        {
            try
            {
                if (file == null || file.Length == 0)
                {
                    return BadRequest(new { success = false, message = "Chưa chọn ảnh!" });
                }

                // 1. Lưu file vật lý vào wwwroot/avatars
                var folderPath = Path.Combine(Directory.GetCurrentDirectory(), "wwwroot", "avatars");
                Directory.CreateDirectory(folderPath);

                var extension = Path.GetExtension(file.FileName);
                if (string.IsNullOrEmpty(extension)) extension = ".jpg";
                var fileName = $"{idTaiKhoan}_{Guid.NewGuid()}{extension}";
                var filePath = Path.Combine(folderPath, fileName);

                using (var stream = new FileStream(filePath, FileMode.Create))
                {
                    await file.CopyToAsync(stream);
                }

                // 2. Lưu đường dẫn tương đối vào HoSoNguoiDung (upsert giống API 2)
                var avatarUrl = $"/avatars/{fileName}";

                using var db = new MySqlConnection(_connectionString);

                var checkQuery = "SELECT id_tai_khoan FROM HoSoNguoiDung WHERE id_tai_khoan = @IdTaiKhoan";
                var exists = await db.QueryFirstOrDefaultAsync<int?>(checkQuery, new { IdTaiKhoan = idTaiKhoan });

                if (exists == null)
                {
                    await db.ExecuteAsync(
                        "INSERT INTO HoSoNguoiDung (id_tai_khoan, anh_dai_dien) VALUES (@IdTaiKhoan, @AvatarUrl)",
                        new { IdTaiKhoan = idTaiKhoan, AvatarUrl = avatarUrl });
                }
                else
                {
                    await db.ExecuteAsync(
                        "UPDATE HoSoNguoiDung SET anh_dai_dien = @AvatarUrl WHERE id_tai_khoan = @IdTaiKhoan",
                        new { IdTaiKhoan = idTaiKhoan, AvatarUrl = avatarUrl });
                }

                return Ok(new { success = true, message = "Cập nhật ảnh đại diện thành công!", avatarUrl });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi Server: " + ex.Message });
            }
        }
    }

    // =======================================================
    // MODEL DÙNG ĐỂ HỨNG DATA TỪ ANDROID GỬI LÊN (DTO)
    // =======================================================
    public record UpdateHoSoRequest(string HoTen, string GioiTinh, float? ChieuCao, float? CanNang, string MucTieu);
}
