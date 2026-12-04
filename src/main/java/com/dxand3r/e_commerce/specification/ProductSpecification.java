package com.dxand3r.e_commerce.specification;

import java.math.BigDecimal;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.dxand3r.e_commerce.model.Product;

public class ProductSpecification {
    
    public static final Specification<Product> hasCategory(String category){
        return (root, query, cb) -> 
            cb.equal(cb.lower(root.get("category")), category.toLowerCase(Locale.ROOT));
    }

    public static final Specification<Product> hasName(String name){
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%" );
    }

    public static final Specification<Product> hasPriceMin(BigDecimal price){
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), price);
    }

    public static final Specification<Product> hasPriceMax(BigDecimal price){
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), price);
    }
}
