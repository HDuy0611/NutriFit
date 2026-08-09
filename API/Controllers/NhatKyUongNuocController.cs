using Dapper;
using Microsoft.AspNetCore.Mvc;
using MySqlConnector;

namespace NutriFit.API.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class NhatKyUongNuocController : ControllerBase
    {
        private readonly string _connectionString;

        public NhatKyUongNuocController(IConfiguration configuration)
        {
            _connectionString = configuration.GetConnectionString("DefaultConnection")
                ?? throw new ArgumentNullException("Không tìm thấy chuỗi kết nối CSDL!");
        }

        // =======================================================
        // API: THÊM LƯỢT UỐNG NƯỚC (CHỈ CẦN SỐ ML, KHÔNG PHÂN LOẠI)
        // =======================================================
        [HttpPost("add")]
        public async Task<IActionResult> AddNhatKyUongNuoc([FromBody] AddNhatKyUongNuocRequest request)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);

                var insertQuery = @"INSERT INTO NhatKyUongNuoc (id_nguoi_dung, ngay_uong, so_ml)
                                     VALUES (@IdNguoiDung, @NgayUong, @SoMl)";

                var result = await db.ExecuteAsync(insertQuery, request);

                if (result > 0)
                {
                    return Ok(new { success = true, message = "Đã thêm nước uống!" });
                }
                return BadRequest(new { success = false, message = "Lỗi khi lưu lượt uống nước" });
            }
            catch (Exception ex)
            {
                Console.WriteLine("CRASH C#: " + ex.Message);
                return StatusCode(500, new { success = false, message = ex.Message });
            }
        }

        // =======================================================
        // API: LẤY DANH SÁCH LƯỢT UỐNG NƯỚC THEO NGƯỜI DÙNG + NGÀY
        // =======================================================
        [HttpGet("get-by-date")]
        public async Task<IActionResult> GetNhatKyUongNuocByDate([FromQuery] int idNguoiDung, [FromQuery] string ngay)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);

                var query = @"SELECT id AS Id, so_ml AS SoMl
                              FROM NhatKyUongNuoc
                              WHERE id_nguoi_dung = @IdNguoiDung AND ngay_uong = @NgayUong
                              ORDER BY id ASC";

                var list = await db.QueryAsync<dynamic>(query, new { IdNguoiDung = idNguoiDung, NgayUong = ngay });

                return Ok(new { success = true, data = list, total = list.Count() });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi Server: " + ex.Message });
            }
        }

        // =======================================================
        // API: RESET NƯỚC UỐNG TRONG NGÀY VỀ 0 (XÓA HẾT LƯỢT ĐÃ GHI)
        // =======================================================
        [HttpDelete("reset")]
        public async Task<IActionResult> ResetNhatKyUongNuoc([FromQuery] int idNguoiDung, [FromQuery] string ngay)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);
                var query = "DELETE FROM NhatKyUongNuoc WHERE id_nguoi_dung = @IdNguoiDung AND ngay_uong = @NgayUong";

                await db.ExecuteAsync(query, new { IdNguoiDung = idNguoiDung, NgayUong = ngay });

                return Ok(new { success = true, message = "Đã reset nước về 0!" });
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
    public class AddNhatKyUongNuocRequest
    {
        public int IdNguoiDung { get; set; }
        public string NgayUong { get; set; } = "";   // Gửi lên dạng "2026-08-04"
        public int SoMl { get; set; }
    }
}
