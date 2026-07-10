package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.LoaiSp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoaiSpRepository extends JpaRepository<LoaiSp, Integer> {}