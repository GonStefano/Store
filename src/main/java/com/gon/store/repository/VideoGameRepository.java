package com.gon.store.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gon.store.entity.VideoGame;

import java.math.BigDecimal;

public interface VideoGameRepository extends JpaRepository<VideoGame, Long> {
    Page<VideoGame> findByPlatform(String platform, Pageable pageable);
    Page<VideoGame> findByPriceBetween(BigDecimal min, BigDecimal max, Pageable pageable);
    Page<VideoGame> findByStockEquals(Integer stock, Pageable pageable);

    @Modifying
    @Query("UPDATE VideoGame v SET v.stock = v.stock - 1 WHERE v.id = :id")
    void decrementStock(@Param("id") Long id);
}
