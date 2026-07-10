package model;
import com.huit.G6_ClothesStore.entity.HoaDon;
import com.huit.G6_ClothesStore.entity.SanPham;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data // Dùng Lombok để tự gen Getter/Setter
public class DashboardDTO {
    private long soLuongKhachHang;
    private long soLuongDonHang;
    private BigDecimal tongDoanhThu;
    private long soMaGiamGia;
    private long sanPhamSapHetHang;
    private List<SanPham> listSapHetHang;
    private List<HoaDon> donHangMoi;
}
