package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.TaiKhoan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Integer> {
    long countByMaquyen_Maquyen(int maquyen); // Đếm theo mã quyền
    List<TaiKhoan> findAllByOrderByMaquyenAscTenkhAsc();
}