package com.huit.G6_ClothesStore.repository;
import com.huit.G6_ClothesStore.entity.Size1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SizeRepository extends JpaRepository<Size1, Integer> {}