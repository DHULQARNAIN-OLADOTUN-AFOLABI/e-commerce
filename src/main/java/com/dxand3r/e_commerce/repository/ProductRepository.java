package com.dxand3r.e_commerce.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dxand3r.e_commerce.model.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product>{

    public List<Product> findByCategoryOrNameOrDescription(String category, String name, String description);
    public List<Product> findByCategory(String category);

    @Modifying
    @Query("UPDATE Product p SET p.price = :price WHERE p.name = :name")
    public int findProductByNameAndUpdatePrice(@Param("price")BigDecimal price, @Param("name") String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p from Product p WHERE p.id = :id")
    public Optional<Product> findByIdForUpdate(@Param("id")Long id);

    
    
}