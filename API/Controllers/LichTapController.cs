using Dapper;
using Microsoft.AspNetCore.Mvc;
using MySqlConnector;

namespace NutriFit.API.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class LichTapController : ControllerBase
    {
        private readonly string _connectionString;

        public LichTapController(IConfiguration configuration)
        {
            _connectionString = configuration.GetConnectionString("DefaultConnection")
                ?? throw new ArgumentNullException("Không tìm thấy chuỗi kết nối CSDL!");
        }

        // =======================================================
        // API 1: THÊM LỊCH TẬP MỚI (XỬ LÝ 2 BẢNG CHA - CON)
        // =======================================================
        [HttpPost("add")]
        public async Task<IActionResult> AddLichTap([FromBody] AddLichTapRequest request)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);
                await db.OpenAsync();

                // 1. Kiểm tra Lịch Tập (Bảng Cha) đã có chưa?
                var checkQuery = "SELECT id FROM LichTap WHERE id_nguoi_dung = @IdNguoiDung AND ngay_tap = @NgayTap";
                var idLichTap = await db.QueryFirstOrDefaultAsync<int?>(checkQuery, new { request.IdNguoiDung, request.NgayTap });

                // 2. Nếu chưa có, TẠO MỚI (Đã tách rời 2 lệnh để MySQL không giãy nảy)
                if (idLichTap == null || idLichTap == 0)
                {
                    // Lệnh 1: Insert
                    var insertLichQuery = "INSERT INTO LichTap (id_nguoi_dung, ngay_tap, ghi_chu) VALUES (@IdNguoiDung, @NgayTap, @GhiChu)";
                    await db.ExecuteAsync(insertLichQuery, request);

                    // Lệnh 2: Lấy ID an toàn tuyệt đối
                    idLichTap = await db.QuerySingleAsync<int>("SELECT LAST_INSERT_ID()");
                }

                // 3. Nhét ID vào bảng Chi Tiết (Bảng Con)
                var insertChiTietQuery = "INSERT INTO ChiTietLichTap (id_lich_tap, id_bai_tap, gio_tap) VALUES (@IdLichTap, @IdBaiTap, @GioTap)";
                var result = await db.ExecuteAsync(insertChiTietQuery, new
                {
                    IdLichTap = idLichTap,
                    IdBaiTap = request.IdBaiTap,
                    GioTap = request.GioTap
                });

                if (result > 0)
                {
                    return Ok(new { success = true, message = "Thêm bài tập vào lịch thành công!" });
                }
                return BadRequest(new { success = false, message = "Lỗi khi lưu chi tiết bài tập" });
            }
            catch (Exception ex)
            {
                // Ném thẳng lỗi ra Console C# để debug dễ hơn
                Console.WriteLine("CRASH C#: " + ex.Message);
                return StatusCode(500, new { success = false, message = ex.Message });
            }
        }

        // =======================================================
        // API 2: LẤY LỊCH TẬP (ĐÃ THÊM IdChiTiet ĐỂ LÀM CHỨC NĂNG XÓA)
        // =======================================================
        [HttpGet("get-by-date")]
        public async Task<IActionResult> GetLichTapByDate([FromQuery] int idNguoiDung, [FromQuery] string ngay)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);

                // Nối 3 bảng lấy ra Id, Giờ, Tên bài và Mô tả
                var query = @"SELECT ct.id AS IdChiTiet, 
                                     ct.gio_tap AS GioTap, 
                                     b.ten_bai_tap AS TenBaiTap, 
                                     b.mo_ta AS MoTa
                              FROM ChiTietLichTap ct
                              INNER JOIN LichTap l ON ct.id_lich_tap = l.id
                              INNER JOIN BaiTap b ON ct.id_bai_tap = b.id
                              WHERE l.id_nguoi_dung = @IdNguoiDung AND l.ngay_tap = @NgayTap
                              ORDER BY ct.gio_tap ASC";

                var list = await db.QueryAsync<dynamic>(query, new { IdNguoiDung = idNguoiDung, NgayTap = ngay });

                return Ok(new { success = true, data = list, total = list.Count() });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi Server: " + ex.Message });
            }
        }

        // =======================================================
        // API 3: XÓA BÀI TẬP KHỎI LỊCH THEO ID
        // =======================================================
        [HttpDelete("delete/{id}")]
        public async Task<IActionResult> DeleteChiTietLichTap(int id)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);
                var query = "DELETE FROM ChiTietLichTap WHERE id = @Id";

                var result = await db.ExecuteAsync(query, new { Id = id });

                if (result > 0)
                {
                    return Ok(new { success = true, message = "Đã xóa bài tập khỏi lịch!" });
                }
                return BadRequest(new { success = false, message = "Không tìm thấy bài tập để xóa" });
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
    public class AddLichTapRequest
    {
        public int IdNguoiDung { get; set; }
        public string NgayTap { get; set; }  // Gửi lên dạng "2026-07-17"
        public int IdBaiTap { get; set; }    // ID Bài Tập
        public string GioTap { get; set; }   // Gửi lên dạng "06:30"
        public string GhiChu { get; set; } = "";
    }
}