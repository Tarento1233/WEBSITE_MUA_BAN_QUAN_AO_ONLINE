package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.HoaDon;
import com.huit.G6_ClothesStore.entity.TaiKhoan;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {
   // Tìm hóa đơn theo Tài Khoản và sắp xếp ngày lập giảm dần
    List<HoaDon> findByMatkOrderByNgaylapDesc(TaiKhoan matk);
    // Tìm hóa đơn theo Mã HD và đúng Tài Khoản đó
    HoaDon findByMahdAndMatk(int mahd, TaiKhoan matk);
    
    List<HoaDon> findAllByOrderByNgaylapDesc();
    
    List<HoaDon> findByNgaylapBetweenOrderByNgaylapDesc(java.util.Date startDate, java.util.Date endDate);
    
    @Query("SELECT SUM(h.tongtien) FROM HoaDon h WHERE h.dathanhtoan = true") // LỌC THEO CỘT THANH TOÁN
    BigDecimal sumTongTienDaThu();

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("UPDATE HoaDon h SET h.magg = null WHERE h.magg IS NOT NULL AND h.magg.ngaykt < ?1")
    void nullifyExpiredVouchers(java.util.Date now);
}