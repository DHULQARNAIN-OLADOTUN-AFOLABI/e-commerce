package com.dxand3r.e_commerce;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import com.dxand3r.e_commerce.model.Product;
import com.dxand3r.e_commerce.repository.ProductRepository;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductRepositoryTest {
    @Autowired
    ProductRepository productRepository;

    Product product1,product2,product3,product4;
    Product savedProduct;
    Optional <Product> getProduct;
    List <Product> getProducts;



    @BeforeEach
    void setup(){
        product1 = new Product(null,"Electronics","Hp probook", "laptop", new BigDecimal("4000.00") ,  5);
        product2 = new Product(null,"Electronics","Macbook Pro M5", "laptop", new BigDecimal("5000.00") ,  4);
        product3 = new Product(null,"Electronics","Macbook Air M4", "laptop", new BigDecimal("6000.00") ,  3);
        product4 = new Product(null,"Electronics","LG Twin Turbo", "Washing machine", new BigDecimal("7000.00") ,  2);
        getProducts = new ArrayList<>();
    }

    @Test
    public void productPersistentTest(){
        savedProduct = productRepository.save(product1);
        getProduct = productRepository.findById(savedProduct.getId());
        assertFalse(getProduct.isEmpty());
        assertEquals(savedProduct.getId(), getProduct.get().getId());
    }

    @Test
    public void findProductByCategory(){
        productRepository.save(product1);
        getProducts = productRepository.findByCategory("Electronics");
        assertFalse(getProducts.isEmpty());
        assertEquals(getProducts.get(0).getCategory(), product1.getCategory());
    }

    @Test
    public void testModifyingQuery(){
        productRepository.save(product1);
        int result = productRepository.findProductByNameAndUpdatePrice(new BigDecimal("5000"), product1.getName());
        assertEquals(1, result);

    }

    @Test
    public void paginationAndSortingTest(){
        productRepository.save(product1);
        productRepository.save(product2);
        productRepository.save(product3);
        productRepository.save(product4);
        
        Page<Product> productsPage1 = productRepository.findAll(PageRequest.of(0, 2, Sort.by("price").descending()));
        Page<Product> productsPage2 = productRepository.findAll(PageRequest.of(1, 2, Sort.by("price").descending()));
        List<Product> page1 = productsPage1.getContent();
        List<Product> page2 = productsPage2.getContent();
        assertEquals(2, page1.size());
        assertEquals(2, page2.size());
        assertEquals(product4.getPrice(), page1.get(0).getPrice());
        assertEquals(product3.getPrice(), page1.get(1).getPrice());
        assertTrue(productsPage1.hasNext());
    }

    


}