package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.CTHoaDon;
import com.huit.G6_ClothesStore.entity.CTHoaDonPK;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CTHoaDonRepository extends JpaRepository<CTHoaDon, CTHoaDonPK> {
  // Tìm danh sách chi tiết hóa đơn dựa vào Mã Hóa Đơn (nằm trong Khóa chính kép)
    @Query("SELECT c FROM CTHoaDon c WHERE c.cTHoaDonPK.mahd = ?1")
    List<CTHoaDon> findByMahdCustom(int mahd);
}