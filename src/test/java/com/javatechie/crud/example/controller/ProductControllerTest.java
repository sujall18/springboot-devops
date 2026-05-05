package com.javatechie.crud.example.controller;

import com.javatechie.crud.example.entity.Product;
import com.javatechie.crud.example.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product(1, "Laptop", 5, 55000.0);
    }

    @Test
    void testCreateProduct() throws Exception {
        when(productService.saveProduct(any(Product.class))).thenReturn(testProduct);

        mockMvc.perform(post("/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Laptop\", \"quantity\": 5, \"price\": 55000.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(55000.0));

        verify(productService, times(1)).saveProduct(any(Product.class));
    }

    @Test
    void testCreateProductWithInvalidData() throws Exception {
        mockMvc.perform(post("/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"\", \"quantity\": -5, \"price\": -100.0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetAllProducts() throws Exception {
        Product product2 = new Product(2, "Mouse", 20, 1500.0);
        List<Product> products = Arrays.asList(testProduct, product2);

        when(productService.getProducts()).thenReturn(products);

        mockMvc.perform(get("/v1/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Mouse"));

        verify(productService, times(1)).getProducts();
    }

    @Test
    void testGetProductById() throws Exception {
        when(productService.getProductById(1)).thenReturn(testProduct);

        mockMvc.perform(get("/v1/products/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"));

        verify(productService, times(1)).getProductById(1);
    }

    @Test
    void testGetProductByIdNotFound() throws Exception {
        when(productService.getProductById(999)).thenReturn(null);

        mockMvc.perform(get("/v1/products/{id}", 999)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).getProductById(999);
    }

    @Test
    void testSearchProducts() throws Exception {
        List<Product> searchResults = Arrays.asList(testProduct);

        when(productService.searchByKeyword("Laptop")).thenReturn(searchResults);

        mockMvc.perform(get("/v1/products/search")
                .param("keyword", "Laptop")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Laptop"));

        verify(productService, times(1)).searchByKeyword("Laptop");
    }

    @Test
    void testSearchProductsWithoutKeyword() throws Exception {
        mockMvc.perform(get("/v1/products/search")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSearchProductsNoResults() throws Exception {
        when(productService.searchByKeyword("NonExistent")).thenReturn(Arrays.asList());

        mockMvc.perform(get("/v1/products/search")
                .param("keyword", "NonExistent")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).searchByKeyword("NonExistent");
    }

    @Test
    void testUpdateProduct() throws Exception {
        Product updatedProduct = new Product(1, "Gaming Laptop", 3, 75000.0);
        when(productService.updateProduct(any(Product.class))).thenReturn(updatedProduct);

        mockMvc.perform(put("/v1/products/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Gaming Laptop\", \"quantity\": 3, \"price\": 75000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gaming Laptop"))
                .andExpect(jsonPath("$.price").value(75000.0));

        verify(productService, times(1)).updateProduct(any(Product.class));
    }

    @Test
    void testUpdateProductNotFound() throws Exception {
        when(productService.updateProduct(any(Product.class)))
                .thenThrow(new IllegalArgumentException("Product not found"));

        mockMvc.perform(put("/v1/products/{id}", 999)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Unknown\", \"quantity\": 0, \"price\": 0.0}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteProduct() throws Exception {
        mockMvc.perform(delete("/v1/products/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).deleteProduct(1);
    }

    @Test
    void testDeleteProductNotFound() throws Exception {
        doThrow(new IllegalArgumentException("Product not found"))
                .when(productService).deleteProduct(999);

        mockMvc.perform(delete("/v1/products/{id}", 999)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).deleteProduct(999);
    }
}
