package com.dxand3r.e_commerce;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dxand3r.e_commerce.controller.ProductController;
import com.dxand3r.e_commerce.dto.request.CreateProductRequest;
import com.dxand3r.e_commerce.dto.request.PatchProductRequest;
import com.dxand3r.e_commerce.dto.request.UpdateProductRequest;
import com.dxand3r.e_commerce.exception.ProductCreationFailedException;
import com.dxand3r.e_commerce.exception.ProductNotFoundException;
import com.dxand3r.e_commerce.model.Product;
import com.dxand3r.e_commerce.service.ProductService;

import tools.jackson.databind.ObjectMapper;


@WebMvcTest(ProductController.class)
public class ProductControllerTest{

    @Autowired
    MockMvc mockMvc;
    
    @MockitoBean
    ProductService productService;

    List<Product> products;
    Product product1,product2,product3;
    CreateProductRequest createProductRequest;
    PatchProductRequest patchProductRequest;
    UpdateProductRequest updateProductRequest;
    ObjectMapper objectMapper = new ObjectMapper();
    Long id;
    
    


    @BeforeEach
    void setup(){
        products = new ArrayList<>();
        product1 = new Product(1L,"Electronics","Hp Spectre", "Laptop", new BigDecimal("3000"), 5);
        product2 = new Product(2L,"Electronics","Hp EliteBook", "Laptop", new BigDecimal("4000"), 5);
        product3 = new Product(3L,"Electronics","Hp Probook", "Laptop", new BigDecimal("5000"), 5);
        createProductRequest = new CreateProductRequest("Electronics","Hp Spectre", "Laptop", new BigDecimal("3000"), 5);
        patchProductRequest = new PatchProductRequest("Electronics", "Hp spectre", "Laptop", new BigDecimal("3000"), 5);
        updateProductRequest = new UpdateProductRequest("Electronics", "LG Twin Turbo", "Washing Machine", new BigDecimal("3000"), 1);
        products.add(product1);
        products.add(product2);
        products.add(product3);
    }


    @Test
    public void getAllProductTest() throws Exception{
        when(productService.getAllProducts()).thenReturn(products);
        mockMvc.perform(get("/products").accept(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON))
               .andExpect(jsonPath("$[*].id").value(hasItem(1)))
               .andExpect(jsonPath("$[*].id").value(hasItem(2)))
               .andExpect(jsonPath("$[*].id").value(hasItem(3)))
        ;
    }

    @Test
    public void getAllProductNoProductTest() throws Exception{
        when(productService.getAllProducts()).thenReturn(List.of());
        mockMvc.perform(get("/products").accept(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
        ;
    }

    @Test
    public void createProductSuccessTest() throws Exception{
        when(productService.createProduct(any(CreateProductRequest.class))).thenReturn(product1);
        mockMvc.perform(post("/products/create").accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(createProductRequest)))
               .andExpect(status().isCreated())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON))
               .andExpect(jsonPath("$.id").value("1")
            );

    }

    @Test
    public void createProductFailureTest() throws Exception{
        when(productService.createProduct(any(CreateProductRequest.class))).thenThrow(new ProductCreationFailedException("Product Creation Failed"));
        mockMvc.perform(post("/products/create").accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(createProductRequest)))
               .andExpect(status().isInternalServerError())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON)
            );

    }

    @Test
    public void getProductByIdSuccessTest() throws Exception{
        id = 1L;
        when(productService.getProductById(id)).thenReturn(product1);
        mockMvc.perform(get("/products/"+id))
               .andExpect(status().isOk())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON))
               .andExpect(jsonPath("$.id").value(1)
            );
    }

    @Test
    public void getProductByIdFailureTest() throws Exception{
        id = -1L;
        when(productService.getProductById(id)).thenThrow(new ProductNotFoundException("Product Not Found"));
        mockMvc.perform(get("/products/{id}",id))
               .andExpect(status().isNotFound()
            );
    }

    @Test
    public void searchProductSuccessTest() throws Exception{
        String category = "Electronics";
        String name = "Hp Spectre";
        String description = "Laptop";
        when(productService.searchProducts(category,name,description)).thenReturn(List.of(product1));
        mockMvc.perform(get("/products/search").param("category", category).param("name", name).param("description", description))
               .andExpect(status().isOk())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON))
               .andExpect(jsonPath("$[0].id").value(1))
               .andExpect(jsonPath("$[0].category").value(category))
               .andExpect(jsonPath("$[0].name").value(name))
               .andExpect(jsonPath("$[0].description").value(description)
            );
               
    }

      @Test
    public void searchProductNoProductTest() throws Exception{
        String category = "Electronics";
        String name = "Hp Spectre";
        String description = "Laptop";
        when(productService.searchProducts(category,name,description)).thenReturn(List.of());
        mockMvc.perform(get("/products/search").param("category", category).param("name", name).param("description", description))
               .andExpect(status().isOk())
               .andExpect(content().json("[]"));
               
    }

    @Test
    public void patchProductSuccessTest() throws Exception{
        id = 1L;
        when(productService.patchProduct(any(PatchProductRequest.class), eq(id))).thenReturn(new Product(id, "Electronics", "Hp spectre", "Laptop", new BigDecimal("3000"), 5));
        mockMvc.perform(patch("/products/{id}",id).accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(patchProductRequest)))
               .andExpect(status().isOk())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON))
               .andExpect(jsonPath("$.id").value(1))
               .andExpect(jsonPath("$.category").value("Electronics"))
               .andExpect(jsonPath("$.name").value("Hp spectre"))
               .andExpect(jsonPath("$.description").value("Laptop"))
               .andExpect(jsonPath("$.price").value(3000))
               .andExpect(jsonPath("$.quantity").value(5))
               ;
    }

    @Test
    public void patchProductFailureTest() throws Exception{
        id = -1L;
        when(productService.patchProduct(any(PatchProductRequest.class), eq(id))).thenThrow(new ProductNotFoundException("Product id not found"));
        mockMvc.perform(patch("/products/{id}",id).accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(patchProductRequest)))
               .andExpect(status().isNotFound());
    }

    @Test
    public void updateProductSuccessTest() throws Exception{
        id = 1L;
        when(productService.updateProduct(any(UpdateProductRequest.class), eq(id))).thenReturn(new Product(id, "Electronics", "LG Twin Turbo", "Washing Machine", new BigDecimal("50000"), 1));
        mockMvc.perform(put("/products/{id}",id).accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(updateProductRequest)))
               .andExpect(status().isOk())
               .andExpect(content().contentType(MediaType.APPLICATION_JSON))
               .andExpect(jsonPath("$.id").value(1))
               .andExpect(jsonPath("$.category").value("Electronics"))
               .andExpect(jsonPath("$.name").value("LG Twin Turbo"))
               .andExpect(jsonPath("$.description").value("Washing Machine"))
               .andExpect(jsonPath("$.price").value(50000))
               .andExpect(jsonPath("$.quantity").value(1))
               ;
    }

    @Test
    public void updateProductFailureTest() throws Exception{
        id = -1L;
        when(productService.updateProduct(any(UpdateProductRequest.class), eq(id))).thenThrow(new ProductNotFoundException("Product Not Found"));
        mockMvc.perform(put("/products/{id}",id).accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(updateProductRequest)))
               .andExpect(status().isNotFound());
    }

    @Test
    public void deleteProductSuccessTest() throws Exception{
        id = 1L;
        when(productService.deleteProduct(id)).thenReturn("Product deleted successfully");
        mockMvc.perform(delete("/products/{id}",id))
               .andExpect(status().isOk());
    }

    @Test
    public void deleteProductFailureTest() throws Exception{
        id = -1L;
        when(productService.deleteProduct(id)).thenThrow(new ProductNotFoundException("Product not Found"));
        mockMvc.perform(delete("/products/{id}",id))
               .andExpect(status().isNotFound());
    }




    





    



}