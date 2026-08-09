using Dapper;
using Microsoft.AspNetCore.Mvc;
using MySqlConnector;

namespace NutriFit.API.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class NhatKyAnUongController : ControllerBase
    {
        private readonly string _connectionString;

        public NhatKyAnUongController(IConfiguration configuration)
        {
            _connectionString = configuration.GetConnectionString("DefaultConnection")
                ?? throw new ArgumentNullException("Không tìm thấy chuỗi kết nối CSDL!");
        }

        // =======================================================
        // API 1: THÊM MÓN ĂN VÀO NHẬT KÝ ĂN UỐNG
        // =======================================================
        [HttpPost("add")]
        public async Task<IActionResult> AddNhatKyAnUong([FromBody] AddNhatKyAnUongRequest request)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);

                var insertQuery = @"INSERT INTO NhatKyAnUong
                                        (id_nguoi_dung, ngay_an, bua_an, ten_mon_an, calo_thuc_te, protein, carbs, fat)
                                     VALUES
                                        (@IdNguoiDung, @NgayAn, @BuaAn, @TenMonAn, @CaloThucTe, @Protein, @Carbs, @Fat)";

                var result = await db.ExecuteAsync(insertQuery, request);

                if (result > 0)
                {
                    return Ok(new { success = true, message = "Đã thêm món ăn vào thực đơn!" });
                }
                return BadRequest(new { success = false, message = "Lỗi khi lưu món ăn" });
            }
            catch (Exception ex)
            {
                Console.WriteLine("CRASH C#: " + ex.Message);
                return StatusCode(500, new { success = false, message = ex.Message });
            }
        }

        // =======================================================
        // API 2: LẤY DANH SÁCH MÓN ĂN THEO NGƯỜI DÙNG + NGÀY
        // =======================================================
        [HttpGet("get-by-date")]
        public async Task<IActionResult> GetNhatKyAnUongByDate([FromQuery] int idNguoiDung, [FromQuery] string ngay)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);

                var query = @"SELECT id AS Id,
                                     bua_an AS BuaAn,
                                     ten_mon_an AS TenMonAn,
                                     calo_thuc_te AS CaloThucTe,
                                     protein AS Protein,
                                     carbs AS Carbs,
                                     fat AS Fat
                              FROM NhatKyAnUong
                              WHERE id_nguoi_dung = @IdNguoiDung AND ngay_an = @NgayAn
                              ORDER BY id ASC";

                var list = await db.QueryAsync<dynamic>(query, new { IdNguoiDung = idNguoiDung, NgayAn = ngay });

                return Ok(new { success = true, data = list, total = list.Count() });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi Server: " + ex.Message });
            }
        }

        // =======================================================
        // API 3: XÓA MÓN ĂN KHỎI NHẬT KÝ THEO ID
        // =======================================================
        [HttpDelete("delete/{id}")]
        public async Task<IActionResult> DeleteNhatKyAnUong(int id)
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);
                var query = "DELETE FROM NhatKyAnUong WHERE id = @Id";

                var result = await db.ExecuteAsync(query, new { Id = id });

                if (result > 0)
                {
                    return Ok(new { success = true, message = "Đã xóa món ăn khỏi thực đơn!" });
                }
                return BadRequest(new { success = false, message = "Không tìm thấy món ăn để xóa" });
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
    public class AddNhatKyAnUongRequest
    {
        public int IdNguoiDung { get; set; }
        public string NgayAn { get; set; } = "";   // Gửi lên dạng "2026-08-04"
        public string BuaAn { get; set; } = "";     // Sáng / Trưa / Chiều / Tối
        public string TenMonAn { get; set; } = "";
        public int CaloThucTe { get; set; }
        public float Protein { get; set; }
        public float Carbs { get; set; }
        public float Fat { get; set; }
    }
}
