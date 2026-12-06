package com.dxand3r.e_commerce.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.dxand3r.e_commerce.dto.request.BatchProductUpdateRequest;
import com.dxand3r.e_commerce.dto.request.CreateProductRequest;
import com.dxand3r.e_commerce.dto.request.PatchProductRequest;
import com.dxand3r.e_commerce.dto.request.UpdateProductRequest;
import com.dxand3r.e_commerce.dto.response.ProductSearchPageResponse;
import com.dxand3r.e_commerce.exception.EmptySearchParameterException;
import com.dxand3r.e_commerce.exception.ProductCreationFailedException;
import com.dxand3r.e_commerce.exception.ProductNotFoundException;
import com.dxand3r.e_commerce.exception.ProductQuantityException;
import com.dxand3r.e_commerce.model.Product;
import com.dxand3r.e_commerce.repository.ProductRepository;
import com.dxand3r.e_commerce.specification.ProductSpecification;

import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private static final Set<String> ALLOWED_SORT_FIELD = Set.of("category","name","price","quantity");

    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    private String productNotFoundMessage (Long id){
        return "Product with id = " +id+ " was not found";
    }

    private String stringSearchChecker(String string){
        if(string != null){
            string = string.trim();
            if(string.isEmpty() == false){
                return string;
            }
        }
        return null;
    }

    public Product createProduct(CreateProductRequest productRequest) {
        Product newProduct = productRepository.save(new Product(null,productRequest.category(),productRequest.name(),productRequest.description(),productRequest.price(),productRequest.quantity()));
        if (newProduct != null){
            return newProduct;
        }
        throw new ProductCreationFailedException("Product Creation Failed");
    }
    
    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }

    
    public Product getProductById(Long id){
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(productNotFoundMessage(id)));
    }
    
    public List<Product> searchProducts(String category, String name, String description){
        return productRepository.findByCategoryOrNameOrDescription(category, name, description);
    }

    public Product updateProduct(UpdateProductRequest updateProductRequest, Long id){
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(productNotFoundMessage(id)));
        product.setCategory(updateProductRequest.category());
        product.setName(updateProductRequest.name());
        product.setDescription(updateProductRequest.description());
        product.setPrice(updateProductRequest.price());
        product.setQuantity(updateProductRequest.quantity());
        return productRepository.save(product);
    }

    public Product patchProduct(PatchProductRequest updateProductRequest, Long id){
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(productNotFoundMessage(id)));
            String category = updateProductRequest.category();
            String name = updateProductRequest.name();
            String description = updateProductRequest.description();
            BigDecimal price = updateProductRequest.price();
            Integer quantity = updateProductRequest.quantity();
            
            if(category != null){
                product.setCategory(category);
            }
            if(name != null){
                product.setName(name);
            }
            if(description != null){
                product.setDescription(description);
            }
            if(price != null){
                product.setPrice(price);
            }
            if(quantity != null){
                product.setQuantity(quantity);
            }

        return productRepository.save(product);
    }


    @Transactional
    public List<Product> batchProductUpdate(List<BatchProductUpdateRequest> batchProductUpdateRequest){
        List<BatchProductUpdateRequest> sortedBatchProductUpdateRequests = new ArrayList<>(batchProductUpdateRequest.stream().collect(Collectors.toMap(eachUpdate -> eachUpdate.id(), eachUpdate -> eachUpdate, (existing,replacement) -> {throw new IllegalArgumentException("Duplicate Update on the same id = " + existing.id() + " is not permitted");},TreeMap::new)).values());
        List<Product> productsToUpdate = new ArrayList<>();
        for(BatchProductUpdateRequest updateParameter : sortedBatchProductUpdateRequests){
            productsToUpdate.add(productRepository.findByIdForUpdate(updateParameter.id()).orElseThrow(() -> new ProductNotFoundException("product with id = " + updateParameter.id() + " was not found")));
        }

        for(int i = 0; i < productsToUpdate.size(); i++){
            int quantity = sortedBatchProductUpdateRequests.get(i).quantity();
            if(quantity >= 0){
                productsToUpdate.get(i).setQuantity(quantity);
            }else{
                throw new ProductQuantityException("Product with id = "+ productsToUpdate.get(i).getId() + " quantity cannot be less than 0");
            }
        }
        return productsToUpdate;
    }
    

    public String deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(productNotFoundMessage(id)));
        productRepository.delete(product);
        return "Product deleted Successfully";
    }

    public ProductSearchPageResponse advancedProductSearch(String category, String name, BigDecimal minPrice,
            BigDecimal maxPrice, Pageable pageable) {
        Specification<Product> spec = Specification.unrestricted();
        category = stringSearchChecker(category);
        name = stringSearchChecker(name);
        if(category != null){
            spec = spec.and(ProductSpecification.hasCategory(category));
        }
        if(name != null){
            spec = spec.and(ProductSpecification.hasName(name));
        }
        if(minPrice != null && maxPrice !=null){
            if(minPrice.compareTo(maxPrice) <= 0){
                spec = spec.and(ProductSpecification.hasPriceMin(minPrice));
                spec = spec.and(ProductSpecification.hasPriceMax(maxPrice));
            }else{
                throw new IllegalArgumentException("minPrice must not be greater than maxPrice");
            }
        }else if(minPrice != null){
            spec = spec.and(ProductSpecification.hasPriceMin(minPrice));
        }else if(maxPrice != null){
            spec = spec.and(ProductSpecification.hasPriceMax(maxPrice));
        }

        if(category == null && name == null && minPrice == null && maxPrice == null){
            throw new EmptySearchParameterException("You Have to Supply at least 1 search paramter");
        }

        for(Sort.Order order: pageable.getSort()){
            if(!ALLOWED_SORT_FIELD.contains(order.getProperty())){
                throw new IllegalArgumentException("Invalid Sort Field");
            }   
        }
        Page<Product> matchedProductPage = productRepository.findAll(spec, pageable);
        List<Product> matchedProducts = matchedProductPage.getContent();
        ProductSearchPageResponse productSearchPageResponse = new ProductSearchPageResponse(matchedProducts, matchedProductPage.getNumber(), matchedProductPage.getNumberOfElements(), matchedProductPage.getTotalElements(), matchedProductPage.getTotalPages(), matchedProductPage.hasNext(), matchedProductPage.hasPrevious(), matchedProductPage.isFirst(), matchedProductPage.isLast());
       return productSearchPageResponse;
    }
}
