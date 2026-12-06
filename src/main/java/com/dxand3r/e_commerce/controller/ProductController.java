package com.dxand3r.e_commerce.controller;


import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dxand3r.e_commerce.dto.request.BatchProductUpdateRequest;
import com.dxand3r.e_commerce.dto.request.CreateProductRequest;
import com.dxand3r.e_commerce.dto.request.PatchProductRequest;
import com.dxand3r.e_commerce.dto.request.UpdateProductRequest;
import com.dxand3r.e_commerce.dto.response.ProductSearchPageResponse;
import com.dxand3r.e_commerce.model.Product;
import com.dxand3r.e_commerce.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @GetMapping("")
    public ResponseEntity<List<Product>> getAllProducts(){
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PostMapping("/create")
    public ResponseEntity <Product> createProduct(@Valid @RequestBody CreateProductRequest productRequest){
         return ResponseEntity 
                    .status(HttpStatus.CREATED)
                    .body(productService.createProduct(productRequest));
    }


    @GetMapping("/{id}")
    public ResponseEntity <Product> getProductById(@PathVariable("id") Long id){
        return ResponseEntity.ok(productService.getProductById(id)); 
    }


    @GetMapping("/search")
    public ResponseEntity <List<Product>> searchProducts(@RequestParam (value = "category") String category, 
                                                @RequestParam (value = "name") String name, 
                                                @RequestParam(value = "description", defaultValue="") String description){
            List<Product> products = productService.searchProducts(category, name, description);
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@Valid @RequestBody UpdateProductRequest updateProductrequest, @PathVariable("id") Long id){
        return ResponseEntity.ok(productService.updateProduct(updateProductrequest,id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Product> patchProduct(@Valid @RequestBody PatchProductRequest patchProductRequest, @PathVariable("id") Long id){
        return ResponseEntity.ok(productService.patchProduct(patchProductRequest,id));
    }

    @PostMapping("/batchUpdate")
    public ResponseEntity<List<Product>> batchProductUpdate(@RequestBody List<@Valid BatchProductUpdateRequest> batchProductUpdateRequest) throws Exception{
        return ResponseEntity.ok(productService.batchProductUpdate(batchProductUpdateRequest));

    }
    

    @DeleteMapping("/{id}")
    public ResponseEntity <String> deleteProduct(@PathVariable("id") Long id){
        return ResponseEntity.ok(productService.deleteProduct(id));
    }

    @GetMapping("/advancedSearch")
    public ResponseEntity<ProductSearchPageResponse> advancedProductSearch(@RequestParam(value = "category", required=false) String category, @RequestParam(value ="name", required=false) String name, @RequestParam(value="minPrice", required=false) BigDecimal minPrice, @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,@PageableDefault(size = 10,
                                                                                                                                                                                                                                                                                                                                                                       sort = "price",
                                                                                                                                                                                                                                                                                                                                                                      direction=Sort.Direction.ASC)Pageable pageable){
       return ResponseEntity.ok(productService.advancedProductSearch(category,name,minPrice,maxPrice,pageable));
    }
        
    
}
