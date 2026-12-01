package com.gon.store.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.gon.store.entity.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long>{
    Page<Sale> findByCustomerId(Long customerId, Pageable pageable);
    

}
