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
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import com.dxand3r.e_commerce.model.Product;
import com.dxand3r.e_commerce.repository.ProductRepository;
import com.dxand3r.e_commerce.specification.ProductSpecification;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductRepositoryTest {
    @Autowired
    ProductRepository productRepository;

    Pageable pageable;
    Specification<Product> spec;
    Product product1,product2,product3,product4,product5,product6,product7,product8,product9,product10;
    Product savedProduct;
    Optional <Product> getProduct;
    List <Product> getProducts;



    @BeforeEach
    void setup(){
        product1 = new Product(null,"Electronics","Hp probook", "laptop", new BigDecimal("4000.00") ,  5);
        product2 = new Product(null,"Electronics","Macbook Pro M5", "laptop", new BigDecimal("5000.00") ,  4);
        product3 = new Product(null,"Electronics","Macbook Air M4", "laptop", new BigDecimal("6000.00") ,  3);
        product4 = new Product(null,"Electronics","LG Twin Turbo", "Washing machine", new BigDecimal("7000.00") ,  2);
        product5 = new Product(null, "Electronics", "Hp Probook", "Laptop", new BigDecimal("2000"), 2);
        product6 = new Product(null, "Electronics", "Hp EliteBook", "Laptop", new BigDecimal("3000"), 3);
        product7 = new Product(null, "Electronics", "Hp Stream", "Laptop", new BigDecimal("4000"), 4);
        product8 = new Product(null, "Electronics", "M5 Macbook pro", "Laptop", new BigDecimal("5000"), 5);
        product9 = new Product(null, "Electronics", "M5 Macbook air", "Laptop", new BigDecimal("6000"), 6);
        product10 = new Product(null, "Electronics", "M4 MacStudio", "Desktop PC", new BigDecimal("7000"), 7);
        spec = Specification.unrestricted();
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


    @Test 
    public void advancedSearchCategoryOnlyTest(){
        String category = "Electronics";
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasCategory(category));
        pageable = PageRequest.of(0, 10, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        assertEquals(product5.getPrice(), matchedProducts.get(0).getPrice());
        assertEquals(product6.getPrice(), matchedProducts.get(1).getPrice());
        assertEquals(product7.getPrice(), matchedProducts.get(2).getPrice());
        assertEquals(product8.getPrice(), matchedProducts.get(3).getPrice());
        assertEquals(product9.getPrice(), matchedProducts.get(4).getPrice());
        assertEquals(product10.getPrice(), matchedProducts.get(5).getPrice());
        for(Product product: matchedProducts){
            assertEquals("Electronics", product.getCategory());
        }
        assertEquals(0, matchedProductPage.getNumber());
        assertEquals(6, matchedProductPage.getNumberOfElements());
        assertEquals(6, matchedProductPage.getTotalElements());
        assertEquals(1, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(false, matchedProductPage.hasPrevious());
        assertEquals(true, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());

    }

    @Test
    public void advancedSearchCategoryOnlyNextPageTest(){
        String category = "Electronics";
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasCategory(category));
        pageable = PageRequest.of(1, 3, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        assertEquals(product8.getPrice(), matchedProducts.get(0).getPrice());
        assertEquals(product9.getPrice(), matchedProducts.get(1).getPrice());
        assertEquals(product10.getPrice(), matchedProducts.get(2).getPrice());
        for(Product product: matchedProducts){
            assertEquals(category, product.getCategory());
        }
        assertEquals(1, matchedProductPage.getNumber());
        assertEquals(3, matchedProductPage.getNumberOfElements());
        assertEquals(6, matchedProductPage.getTotalElements());
        assertEquals(2, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(true, matchedProductPage.hasPrevious());
        assertEquals(false, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());

    }

    @Test 
    public void advancedSearchCategoryOnlyLowerCaseTest(){
        String category = "electronics";
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasCategory(category));
        pageable = PageRequest.of(0, 10, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        assertEquals(product5.getPrice(), matchedProducts.get(0).getPrice());
        assertEquals(product6.getPrice(), matchedProducts.get(1).getPrice());
        assertEquals(product7.getPrice(), matchedProducts.get(2).getPrice());
        assertEquals(product8.getPrice(), matchedProducts.get(3).getPrice());
        assertEquals(product9.getPrice(), matchedProducts.get(4).getPrice());
        assertEquals(product10.getPrice(), matchedProducts.get(5).getPrice());
        for(Product product: matchedProducts){
            assertEquals("Electronics", product.getCategory());
        }
        assertEquals(0, matchedProductPage.getNumber());
        assertEquals(6, matchedProductPage.getNumberOfElements());
        assertEquals(6, matchedProductPage.getTotalElements());
        assertEquals(1, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(false, matchedProductPage.hasPrevious());
        assertEquals(true, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());

    }

    @Test
    public void advancedSearchNameOnlyTest(){
        String name = "Hp Probook";
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasName(name));
        pageable = PageRequest.of(0, 10, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        for(Product product: matchedProducts){
            assertEquals(product5.getName(), product.getName());
        }
        assertEquals(0, matchedProductPage.getNumber());
        assertEquals(1, matchedProductPage.getNumberOfElements());
        assertEquals(1, matchedProductPage.getTotalElements());
        assertEquals(1, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(false, matchedProductPage.hasPrevious());
        assertEquals(true, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());
    }

    @Test 
    public void advancedSearchNameOnlyPartialStringTest(){
        String name = "Hp";
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasName(name));
        pageable = PageRequest.of(0, 10, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        assertEquals(product5.getPrice(), matchedProducts.get(0).getPrice());
        assertEquals(product6.getPrice(), matchedProducts.get(1).getPrice());
        assertEquals(product7.getPrice(), matchedProducts.get(2).getPrice());
        
        assertEquals(0, matchedProductPage.getNumber());
        assertEquals(3, matchedProductPage.getNumberOfElements());
        assertEquals(3, matchedProductPage.getTotalElements());
        assertEquals(1, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(false, matchedProductPage.hasPrevious());
        assertEquals(true, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());
    }

    @Test 
    public void advancedSearchMinPriceOnlyTest(){
        BigDecimal minPrice = new BigDecimal("3000");
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasPriceMin(minPrice));
        pageable = PageRequest.of(0, 10, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        assertEquals(product6.getPrice(), matchedProducts.get(0).getPrice());
        assertEquals(product7.getPrice(), matchedProducts.get(1).getPrice());
        assertEquals(product8.getPrice(), matchedProducts.get(2).getPrice());
        assertEquals(product9.getPrice(), matchedProducts.get(3).getPrice());
        assertEquals(product10.getPrice(), matchedProducts.get(4).getPrice());
        for(Product product: matchedProducts){
            assertTrue(product.getPrice().compareTo(minPrice) >= 0);
        }
        assertEquals(0, matchedProductPage.getNumber());
        assertEquals(5, matchedProductPage.getNumberOfElements());
        assertEquals(5, matchedProductPage.getTotalElements());
        assertEquals(1, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(false, matchedProductPage.hasPrevious());
        assertEquals(true, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());
    }

    @Test 
    public void advancedSearchMaxPriceOnlyTest(){
        BigDecimal maxPrice = new BigDecimal("6000");
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasPriceMax(maxPrice));
        pageable = PageRequest.of(0, 10, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        assertEquals(product5.getPrice(), matchedProducts.get(0).getPrice());
        assertEquals(product6.getPrice(), matchedProducts.get(1).getPrice());
        assertEquals(product7.getPrice(), matchedProducts.get(2).getPrice());
        assertEquals(product8.getPrice(), matchedProducts.get(3).getPrice());
        assertEquals(product9.getPrice(), matchedProducts.get(4).getPrice());
        for(Product product: matchedProducts){
            assertTrue(product.getPrice().compareTo(maxPrice) <= 0);
        }
        assertEquals(0, matchedProductPage.getNumber());
        assertEquals(5, matchedProductPage.getNumberOfElements());
        assertEquals(5, matchedProductPage.getTotalElements());
        assertEquals(1, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(false, matchedProductPage.hasPrevious());
        assertEquals(true, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());
    }

    @Test 
    public void advancedSearchAllCombinedTest(){
        String category = "Electronics";
        String name = "Mac";
        BigDecimal minPrice = new BigDecimal("4000");
        BigDecimal maxPrice = new BigDecimal("6000");
        productRepository.save(product5);
        productRepository.save(product6);
        productRepository.save(product7);
        productRepository.save(product8);
        productRepository.save(product9);
        productRepository.save(product10);
        spec = spec.and(ProductSpecification.hasName(name));
        spec = spec.and(ProductSpecification.hasCategory(category));
        spec = spec.and(ProductSpecification.hasPriceMin(minPrice));
        spec = spec.and(ProductSpecification.hasPriceMax(maxPrice));
        pageable = PageRequest.of(0, 10, Sort.by("price").ascending());
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        assertEquals(product8.getPrice(), matchedProducts.get(0).getPrice());
        assertEquals(product9.getPrice(), matchedProducts.get(1).getPrice());
        for(Product product: matchedProducts){
            assertTrue(product.getName().contains(name));
        }
        assertEquals(0, matchedProductPage.getNumber());
        assertEquals(2, matchedProductPage.getNumberOfElements());
        assertEquals(2, matchedProductPage.getTotalElements());
        assertEquals(1, matchedProductPage.getTotalPages());
        assertEquals(false, matchedProductPage.hasNext());
        assertEquals(false, matchedProductPage.hasPrevious());
        assertEquals(true, matchedProductPage.isFirst());
        assertEquals(true, matchedProductPage.isLast());
    }

}