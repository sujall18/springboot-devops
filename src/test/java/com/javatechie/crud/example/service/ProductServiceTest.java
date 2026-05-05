package com.javatechie.crud.example.service;

import com.javatechie.crud.example.entity.Product;
import com.javatechie.crud.example.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product(1, "Laptop", 5, 55000.0);
    }

    @Test
    void testSaveProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Product savedProduct = productService.saveProduct(testProduct);

        assertNotNull(savedProduct);
        assertEquals("Laptop", savedProduct.getName());
        assertEquals(55000.0, savedProduct.getPrice());
        verify(productRepository, times(1)).save(testProduct);
    }

    @Test
    void testSaveProducts() {
        Product product2 = new Product(2, "Mouse", 20, 1500.0);
        List<Product> products = Arrays.asList(testProduct, product2);

        when(productRepository.saveAll(any(List.class))).thenReturn(products);

        List<Product> savedProducts = productService.saveProducts(products);

        assertNotNull(savedProducts);
        assertEquals(2, savedProducts.size());
        verify(productRepository, times(1)).saveAll(products);
    }

    @Test
    void testGetProducts() {
        Product product2 = new Product(2, "Mouse", 20, 1500.0);
        List<Product> products = Arrays.asList(testProduct, product2);

        when(productRepository.findAll()).thenReturn(products);

        List<Product> allProducts = productService.getProducts();

        assertNotNull(allProducts);
        assertEquals(2, allProducts.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testGetProductById() {
        when(productRepository.findById(1)).thenReturn(Optional.of(testProduct));

        Product foundProduct = productService.getProductById(1);

        assertNotNull(foundProduct);
        assertEquals("Laptop", foundProduct.getName());
        verify(productRepository, times(1)).findById(1);
    }

    @Test
    void testGetProductByIdNotFound() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        Product foundProduct = productService.getProductById(999);

        assertNull(foundProduct);
        verify(productRepository, times(1)).findById(999);
    }

    @Test
    void testGetProductByName() {
        when(productRepository.findByName("Laptop")).thenReturn(testProduct);

        Product foundProduct = productService.getProductByName("Laptop");

        assertNotNull(foundProduct);
        assertEquals("Laptop", foundProduct.getName());
        verify(productRepository, times(1)).findByName("Laptop");
    }

    @Test
    void testSearchByKeyword() {
        Product product2 = new Product(2, "Desktop", 3, 75000.0);
        List<Product> products = Arrays.asList(testProduct, product2);

        when(productRepository.findAll()).thenReturn(products);

        List<Product> results = productService.searchByKeyword("top");

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Laptop", results.get(0).getName());
    }

    @Test
    void testSearchByKeywordNoResults() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct));

        List<Product> results = productService.searchByKeyword("Mouse");

        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    void testUpdateProduct() {
        Product updatedProduct = new Product(1, "Gaming Laptop", 3, 75000.0);
        when(productRepository.findById(1)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        Product result = productService.updateProduct(updatedProduct);

        assertNotNull(result);
        assertEquals("Gaming Laptop", result.getName());
        assertEquals(75000.0, result.getPrice());
        verify(productRepository, times(1)).findById(1);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateProductNotFound() {
        Product nonExistentProduct = new Product(999, "Unknown", 0, 0.0);
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productService.updateProduct(nonExistentProduct));
        verify(productRepository, times(1)).findById(999);
    }

    @Test
    void testDeleteProduct() {
        when(productRepository.existsById(1)).thenReturn(true);

        productService.deleteProduct(1);

        verify(productRepository, times(1)).existsById(1);
        verify(productRepository, times(1)).deleteById(1);
    }

    @Test
    void testDeleteProductNotFound() {
        when(productRepository.existsById(999)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> productService.deleteProduct(999));
        verify(productRepository, times(1)).existsById(999);
        verify(productRepository, never()).deleteById(anyInt());
    }
}
