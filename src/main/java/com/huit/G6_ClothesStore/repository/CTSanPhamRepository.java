package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.CTSanPham;
import com.huit.G6_ClothesStore.entity.CTSanPhamPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CTSanPhamRepository extends JpaRepository<CTSanPham, CTSanPhamPK> {}