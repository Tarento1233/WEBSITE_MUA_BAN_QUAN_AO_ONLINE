package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.SanPham;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPham, Integer> {
    long countBySoluongLessThanAndSoluongGreaterThan(int max, int min);
    List<SanPham> findTop5BySoluongLessThanAndSoluongGreaterThanOrderBySoluongAsc(int max, int min);
    Page<SanPham> findByTenspContainingIgnoreCase(String searchString, Pageable pageable);
}