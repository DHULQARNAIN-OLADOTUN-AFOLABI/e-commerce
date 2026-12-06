package com.dxand3r.e_commerce;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.dxand3r.e_commerce.dto.request.CreateProductRequest;
import com.dxand3r.e_commerce.dto.request.PatchProductRequest;
import com.dxand3r.e_commerce.dto.request.UpdateProductRequest;
import com.dxand3r.e_commerce.dto.response.ProductSearchPageResponse;
import com.dxand3r.e_commerce.exception.EmptySearchParameterException;
import com.dxand3r.e_commerce.exception.ProductCreationFailedException;
import com.dxand3r.e_commerce.exception.ProductNotFoundException;
import com.dxand3r.e_commerce.model.Product;
import com.dxand3r.e_commerce.repository.ProductRepository;
import com.dxand3r.e_commerce.service.ProductService;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private CreateProductRequest createProductRequest;
    private UpdateProductRequest updateProductRequest;
    private PatchProductRequest patchProductRequest;
    private Product product,product1,product2,product3,product4,product5,product6;
    Page <Product> mockPage;
    List<Product> products;
    ProductSearchPageResponse productSearchPageResponse;
    private Long id;

    @BeforeEach
    void setup(){
        product = new Product(1l, "Electronics", "Hp spectre", "Laptop", new BigDecimal("2000"), 2);
        product1 = new Product(2l, "Electronics", "Hp Probook", "Laptop", new BigDecimal("2000"), 2);
        product2 = new Product(3l, "Electronics", "Hp EliteBook", "Laptop", new BigDecimal("3000"), 3);
        product3 = new Product(4l, "Electronics", "Hp Stream", "Laptop", new BigDecimal("4000"), 4);
        product4 = new Product(5l, "Electronics", "M5 Macbook pro", "Laptop", new BigDecimal("5000"), 5);
        product5 = new Product(6l, "Electronics", "M5 Macbook air", "Laptop", new BigDecimal("6000"), 6);
        product6 = new Product(7l, "Electronics", "M4 MacStudio", "Desktop PC", new BigDecimal("7000"), 7);
        createProductRequest = new CreateProductRequest("Electronics", "HP spectre", "Laptop", new BigDecimal("2000"), 5);
        updateProductRequest = new UpdateProductRequest("Electronics", "HP spectre", "Laptop", new BigDecimal("2000"), 5);
        patchProductRequest = new PatchProductRequest("Electronics", "HP spectre", "Laptop", new BigDecimal("2000"), 5);
        id = 0L;
    }


   @Test
   public void productCreatedSuccessTest(){
        when(productRepository.save(any(Product.class))).thenReturn(product);
        assertNotNull(productService.createProduct(createProductRequest));
        verify(productRepository).save(any(Product.class));
   }

   @Test
   public void productCreatedFailureTest(){
        when(productRepository.save(any(Product.class))).thenReturn(null);
        ProductCreationFailedException exception = assertThrows(ProductCreationFailedException.class, () -> productService.createProduct(createProductRequest));
        exception.getMessage();
   }

   @Test
   public void getProductByIDSuccessTest(){
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        assertNotNull(productService.getProductById(id));
        verify(productRepository).findById(id);
   }

   @Test
   public void getProductByIDFailureTest(){
        when(productRepository.findById(id)).thenReturn(Optional.empty());
        ProductNotFoundException exception = assertThrows(ProductNotFoundException.class, () -> productService.getProductById(id));
        exception.getMessage();
   }

   @Test
   public void updateProductSuccessTest(){
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        assertNotNull(productService.updateProduct(updateProductRequest, id));
   }

   @Test 
   public void updateProductFailureTest(){
        when(productRepository.findById(id)).thenReturn(Optional.empty());
        ProductNotFoundException exception = assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(updateProductRequest, id));
        exception.getMessage();
   }

   @Test
   public void patchProductSuccessTest(){
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        assertNotNull(productService.patchProduct(patchProductRequest, id));
   }

   @Test
   public void patchProductFailureTest(){
        when(productRepository.findById(id)).thenReturn(Optional.empty());
        ProductNotFoundException exception = assertThrows(ProductNotFoundException.class, () -> productService.patchProduct(patchProductRequest, id));
        exception.getMessage();
   }

   @Test
   public void advancedSearchNoParameterTest(){
     products = List.of(product1,product2,product3,product4,product5,product6);
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
       assertThrows(EmptySearchParameterException.class, () -> productService.advancedProductSearch(null, null, null, null, pageable));
   }

   @Test
   public void advancedSearchCategoryOnlyTest(){
        products = List.of(product1,product2,product3,product4,product5,product6);
        String category = "Electronics";
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        when(productRepository.findAll(Mockito.<Specification<Product>>any(),any(Pageable.class))).thenReturn(mockPage);
        productSearchPageResponse = productService.advancedProductSearch(category, null, null, null, pageable);
        List <Product> matchedProducts = productSearchPageResponse.matchedProductOnPage();
        assertEquals(6, matchedProducts.size());
        for (Product product : matchedProducts) {
          assertEquals(category, product.getCategory());
        }
        assertEquals(mockPage.getNumber(), productSearchPageResponse.page());
        assertEquals(mockPage.getNumberOfElements(), productSearchPageResponse.numberOfElementsOnPage());
        assertEquals(mockPage.getTotalElements(), productSearchPageResponse.totalMatchedElements());
        assertEquals(mockPage.getTotalPages(), productSearchPageResponse.totalPages());
        assertEquals(mockPage.hasNext(), productSearchPageResponse.hasNextPage());
        assertEquals(mockPage.hasPrevious(), productSearchPageResponse.hasPreviousPage());
        assertEquals(mockPage.isFirst(), productSearchPageResponse.firstPage());
        assertEquals(mockPage.isLast(), productSearchPageResponse.lastPage());
   }

   @Test
   public void advancedSearchCategoryOnlyNextPageTest(){
        products = List.of(product4,product5,product6);
        String category = "Electronics";
        Pageable pageable = PageRequest.of(1, 3,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        when(productRepository.findAll(Mockito.<Specification<Product>>any(),any(Pageable.class))).thenReturn(mockPage);
        productSearchPageResponse = productService.advancedProductSearch(category, null, null, null, pageable);
        List <Product> matchedProducts = productSearchPageResponse.matchedProductOnPage();
        assertEquals(3, matchedProducts.size());
        for (Product product : matchedProducts) {
          assertEquals(category, product.getCategory());
        }
        assertEquals(mockPage.getNumber(), productSearchPageResponse.page());
        assertEquals(mockPage.getNumberOfElements(), productSearchPageResponse.numberOfElementsOnPage());
        assertEquals(mockPage.getTotalElements(), productSearchPageResponse.totalMatchedElements());
        assertEquals(mockPage.getTotalPages(), productSearchPageResponse.totalPages());
        assertEquals(mockPage.hasNext(), productSearchPageResponse.hasNextPage());
        assertEquals(mockPage.hasPrevious(), productSearchPageResponse.hasPreviousPage());
        assertEquals(mockPage.isFirst(), productSearchPageResponse.firstPage());
        assertEquals(mockPage.isLast(), productSearchPageResponse.lastPage());
   }

   @Test
   public void advancedSearchNameOnlyTest(){
        products = List.of(product4);
        String name = "M5 Macbook pro";
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        when(productRepository.findAll(Mockito.<Specification<Product>>any(),any(Pageable.class))).thenReturn(mockPage);
        productSearchPageResponse = productService.advancedProductSearch(null, name, null, null, pageable);
        List <Product> matchedProducts = productSearchPageResponse.matchedProductOnPage();
        assertEquals(1, matchedProducts.size());
        assertEquals(name, matchedProducts.get(0).getName());
        assertEquals(mockPage.getNumber(), productSearchPageResponse.page());
        assertEquals(mockPage.getNumberOfElements(), productSearchPageResponse.numberOfElementsOnPage());
        assertEquals(mockPage.getTotalElements(), productSearchPageResponse.totalMatchedElements());
        assertEquals(mockPage.getTotalPages(), productSearchPageResponse.totalPages());
        assertEquals(mockPage.hasNext(), productSearchPageResponse.hasNextPage());
        assertEquals(mockPage.hasPrevious(), productSearchPageResponse.hasPreviousPage());
        assertEquals(mockPage.isFirst(), productSearchPageResponse.firstPage());
        assertEquals(mockPage.isLast(), productSearchPageResponse.lastPage());
   }

   @Test
   public void advancedSearchNameOnlyWhiteSpaceOnlyTest(){
     products = List.of(product1,product2,product3,product4,product5,product6);
        String name = "              ";
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
       assertThrows(EmptySearchParameterException.class, () -> productService.advancedProductSearch(null, name, null, null, pageable));
   }

   @Test
   public void advancedSearchminPriceOnlyTest(){
     products = List.of(product1);
        BigDecimal minPrice = new BigDecimal("2000");
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        when(productRepository.findAll(Mockito.<Specification<Product>>any(),any(Pageable.class))).thenReturn(mockPage);
        productSearchPageResponse = productService.advancedProductSearch(null, null, minPrice, null, pageable);
        List <Product> matchedProducts = productSearchPageResponse.matchedProductOnPage();
        assertEquals(1, matchedProducts.size());
        assertEquals(minPrice, matchedProducts.get(0).getPrice());
        assertEquals(mockPage.getNumber(), productSearchPageResponse.page());
        assertEquals(mockPage.getNumberOfElements(), productSearchPageResponse.numberOfElementsOnPage());
        assertEquals(mockPage.getTotalElements(), productSearchPageResponse.totalMatchedElements());
        assertEquals(mockPage.getTotalPages(), productSearchPageResponse.totalPages());
        assertEquals(mockPage.hasNext(), productSearchPageResponse.hasNextPage());
        assertEquals(mockPage.hasPrevious(), productSearchPageResponse.hasPreviousPage());
        assertEquals(mockPage.isFirst(), productSearchPageResponse.firstPage());
        assertEquals(mockPage.isLast(), productSearchPageResponse.lastPage());
   }

   @Test
   public void advancedSearchMaxPriceOnlyTest(){
     products = List.of(product6);
        BigDecimal maxPrice = new BigDecimal("7000");
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        when(productRepository.findAll(Mockito.<Specification<Product>>any(),any(Pageable.class))).thenReturn(mockPage);
        productSearchPageResponse = productService.advancedProductSearch(null, null, null, maxPrice, pageable);
        List <Product> matchedProducts = productSearchPageResponse.matchedProductOnPage();
        assertEquals(1, matchedProducts.size());
        assertEquals(maxPrice, matchedProducts.get(0).getPrice());
        assertEquals(mockPage.getNumber(), productSearchPageResponse.page());
        assertEquals(mockPage.getNumberOfElements(), productSearchPageResponse.numberOfElementsOnPage());
        assertEquals(mockPage.getTotalElements(), productSearchPageResponse.totalMatchedElements());
        assertEquals(mockPage.getTotalPages(), productSearchPageResponse.totalPages());
        assertEquals(mockPage.hasNext(), productSearchPageResponse.hasNextPage());
        assertEquals(mockPage.hasPrevious(), productSearchPageResponse.hasPreviousPage());
        assertEquals(mockPage.isFirst(), productSearchPageResponse.firstPage());
        assertEquals(mockPage.isLast(), productSearchPageResponse.lastPage());
   }

    @Test
   public void advancedSearchMinPriceEqualsMaxPriceTest(){
     products = List.of(product,product1);
        BigDecimal minPrice = new BigDecimal("2000");
        BigDecimal maxPrice = new BigDecimal("2000");
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        when(productRepository.findAll(Mockito.<Specification<Product>>any(),any(Pageable.class))).thenReturn(mockPage);
        productSearchPageResponse = productService.advancedProductSearch(null, null, minPrice, maxPrice, pageable);
        List <Product> matchedProducts = productSearchPageResponse.matchedProductOnPage();
        assertEquals(2, matchedProducts.size());
         for (Product product : matchedProducts) {
          assertEquals(minPrice, product.getPrice());
          assertEquals(maxPrice, product.getPrice());
        }
        assertEquals(mockPage.getNumber(), productSearchPageResponse.page());
        assertEquals(mockPage.getNumberOfElements(), productSearchPageResponse.numberOfElementsOnPage());
        assertEquals(mockPage.getTotalElements(), productSearchPageResponse.totalMatchedElements());
        assertEquals(mockPage.getTotalPages(), productSearchPageResponse.totalPages());
        assertEquals(mockPage.hasNext(), productSearchPageResponse.hasNextPage());
        assertEquals(mockPage.hasPrevious(), productSearchPageResponse.hasPreviousPage());
        assertEquals(mockPage.isFirst(), productSearchPageResponse.firstPage());
        assertEquals(mockPage.isLast(), productSearchPageResponse.lastPage());
   }

   @Test
   public void advancedSearchminPriceGreaterThanMaxPriceTest(){
     products = List.of(product1);
        BigDecimal minPrice = new BigDecimal("1000000");
        BigDecimal maxPrice = new BigDecimal("9000");
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        assertThrows(IllegalArgumentException.class, () -> productService.advancedProductSearch(null, null, minPrice, maxPrice, pageable));
   }

   @Test
   public void advancedSearchInvalidSortTest(){
     products = List.of(product6);
        BigDecimal maxPrice = new BigDecimal("7000");
        Pageable pageable = PageRequest.of(0, 10,Sort.by("ratio").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        assertThrows(IllegalArgumentException.class, () -> productService.advancedProductSearch(null, null, null, maxPrice, pageable));
   }

   @Test
   public void advancedSearchAllCombined(){
     products = List.of(product1,product2,product3);
        String category = "Electronics";
        String name = "Hp";
        BigDecimal minPrice = new BigDecimal("0");
        BigDecimal maxPrice = new BigDecimal("1000000000000000");
        Pageable pageable = PageRequest.of(0, 10,Sort.by("price").ascending());
        mockPage = new PageImpl<>(products,pageable,products.size());
        when(productRepository.findAll(Mockito.<Specification<Product>>any(),any(Pageable.class))).thenReturn(mockPage);
        productSearchPageResponse = productService.advancedProductSearch(category, name, minPrice, maxPrice, pageable);
        List <Product> matchedProducts = productSearchPageResponse.matchedProductOnPage();
        assertEquals(3, matchedProducts.size());
        assertEquals(mockPage.getNumber(), productSearchPageResponse.page());
        assertEquals(mockPage.getNumberOfElements(), productSearchPageResponse.numberOfElementsOnPage());
        assertEquals(mockPage.getTotalElements(), productSearchPageResponse.totalMatchedElements());
        assertEquals(mockPage.getTotalPages(), productSearchPageResponse.totalPages());
        assertEquals(mockPage.hasNext(), productSearchPageResponse.hasNextPage());
        assertEquals(mockPage.hasPrevious(), productSearchPageResponse.hasPreviousPage());
        assertEquals(mockPage.isFirst(), productSearchPageResponse.firstPage());
        assertEquals(mockPage.isLast(), productSearchPageResponse.lastPage());   
   }

    
    
}
