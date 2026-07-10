package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.GiamGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface GiamGiaRepository extends JpaRepository<GiamGia, Integer> {
    long countByNgayktAfter(java.util.Date date); // Voucher còn hạn
    List<GiamGia> findAllByOrderByNgaybdDesc();

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query("DELETE FROM GiamGia g WHERE g.ngaykt < ?1")
    void deleteExpiredVouchers(java.util.Date now);
}