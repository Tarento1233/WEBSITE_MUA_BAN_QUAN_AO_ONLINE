package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.BinhLuan;
import com.huit.G6_ClothesStore.entity.BinhLuanPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BinhLuanRepository extends JpaRepository<BinhLuan, BinhLuanPK> {
   // Check xem user đã đánh giá sản phẩm này chưa dựa vào Khóa chính kép
    boolean existsByBinhLuanPK_MatkAndBinhLuanPK_Masp(int matk, int masp);
}