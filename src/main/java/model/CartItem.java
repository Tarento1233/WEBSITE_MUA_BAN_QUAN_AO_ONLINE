package model; 

public class CartItem {
    
    private Integer maSP;
    private String tenSP;
    private String image;
    private Double gia;
    private Integer soLuong;
    private Integer maMau;
    private Integer maSize;

    // Constructor rỗng (Bắt buộc phải có để Spring Boot tự động map dữ liệu)
    public CartItem() {
    }

    // --- BẮT ĐẦU GETTER VÀ SETTER ---
    public Integer getMaSP() { return maSP; }
    public void setMaSP(Integer maSP) { this.maSP = maSP; }

    public String getTenSP() { return tenSP; }
    public void setTenSP(String tenSP) { this.tenSP = tenSP; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Double getGia() { return gia; }
    public void setGia(Double gia) { this.gia = gia; }

    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }

    public Integer getMaMau() { return maMau; }
    public void setMaMau(Integer maMau) { this.maMau = maMau; }

    public Integer getMaSize() { return maSize; }
    public void setMaSize(Integer maSize) { this.maSize = maSize; }

    // --- HÀM TỰ ĐỘNG TÍNH THÀNH TIỀN (Giá * Số lượng) ---
    public Double getThanhTien() {
        if (gia == null || soLuong == null) return 0.0;
        return gia * soLuong;
    }
}