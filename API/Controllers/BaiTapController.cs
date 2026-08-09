using Dapper;
using Microsoft.AspNetCore.Mvc;
using MySqlConnector;

namespace NutriFit.API.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class BaiTapController : ControllerBase
    {
        private readonly string _connectionString;

        public BaiTapController(IConfiguration configuration)
        {
            _connectionString = configuration.GetConnectionString("DefaultConnection")
                ?? throw new ArgumentNullException("Không tìm thấy chuỗi kết nối CSDL!");
        }

        // API 1: Lấy tất cả bài tập
        [HttpGet]
        public async Task<IActionResult> GetAllLocalExercises()
        {
            try
            {
                using var db = new MySqlConnection(_connectionString);
                var query = "SELECT * FROM BaiTap ORDER BY id ASC";
                var list = await db.QueryAsync<dynamic>(query);

                return Ok(new { success = true, data = list, total = list.Count() });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi truy xuất CSDL: " + ex.Message });
            }
        }

        // API 2: Lọc theo nhóm cơ (ĐÃ CẬP NHẬT 7 NHÓM CƠ ĐỘC LẬP & CHỐNG LỖI CHUỖI)
        [HttpGet("filter")]
        public async Task<IActionResult> GetLocalExercisesByNhomCo([FromQuery] string nhomco)
        {
            if (string.IsNullOrWhiteSpace(nhomco))
            {
                return BadRequest(new { success = false, message = "Vui lòng truyền tên nhóm cơ cần lọc!" });
            }

            // Chuyển hết thành chữ thường để dễ soi từ khóa
            string cleanNhomCo = nhomco.ToLower();
            string dbNhomCo = nhomco.Trim(); // Biến chứa tên nhóm cơ chuẩn để ném vào SQL

            // BẮT TỪ KHÓA: Chia đúng 7 nhóm cơ như trong DB mới
            if (cleanNhomCo.Contains("ngực") || cleanNhomCo.Contains("nguc"))
            {
                dbNhomCo = "Ngực";
            }
            else if (cleanNhomCo.Contains("bụng") || cleanNhomCo.Contains("bung"))
            {
                dbNhomCo = "Bụng";
            }
            else if (cleanNhomCo.Contains("tay"))
            {
                dbNhomCo = "Tay"; // Đã tách riêng Tay
            }
            else if (cleanNhomCo.Contains("vai"))
            {
                dbNhomCo = "Vai"; // Đã tách riêng Vai
            }
            else if (cleanNhomCo.Contains("chân") || cleanNhomCo.Contains("chan"))
            {
                dbNhomCo = "Chân"; // Đã tách riêng Chân
            }
            else if (cleanNhomCo.Contains("mông") || cleanNhomCo.Contains("mong"))
            {
                dbNhomCo = "Mông"; // Đã tách riêng Mông
            }
            else if (cleanNhomCo.Contains("cardio"))
            {
                dbNhomCo = "Cardio";
            }

            try
            {
                using var db = new MySqlConnection(_connectionString);
                var query = "SELECT * FROM BaiTap WHERE nhom_co = @NhomCo ORDER BY id ASC";
                var list = await db.QueryAsync<dynamic>(query, new { NhomCo = dbNhomCo });

                return Ok(new { success = true, data = list, total = list.Count() });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { success = false, message = "Lỗi truy xuất CSDL Local: " + ex.Message });
            }
        }
    }
}