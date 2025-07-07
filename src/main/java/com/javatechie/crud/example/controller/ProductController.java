package com.javatechie.crud.example.controller;

import com.javatechie.crud.example.entity.Product;
import com.javatechie.crud.example.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.Optional;
import org.springframework.http.ResponseEntity;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;



@RestController
public class ProductController {

    @Autowired
    private ProductService service;

    @PostMapping("/addProduct")
    public Product addProduct(@RequestBody Product product) {
        return service.saveProduct(product);
    }

    @PostMapping("/addProducts")
    public List<Product> addProducts(@RequestBody List<Product> products) {
        return service.saveProducts(products);
    }

    @GetMapping("/products")
    public List<Product> findAllProducts() {
        return service.getProducts();
    }

    @GetMapping("/productById/{id}")
    public Product findProductById(@PathVariable int id) {
        return service.getProductById(id);
    }

    @GetMapping("/product/{name}")
    public Product findProductByName(@PathVariable String name) {
        return service.getProductByName(name);
    }

    @PutMapping("/update")
    public Product updateProduct(@RequestBody Product product) {
        return service.updateProduct(product);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteProduct(@PathVariable int id) {
        return service.deleteProduct(id);
    }

    @GetMapping("/product/search")
    public List<Product> searchProducts(@RequestParam String keyword) {
        return service.getProducts().stream()
        .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
        .collect(Collectors.toList());
    }

    @GetMapping("/products/search")
    public ResponseEntity<?> searchProducts(@RequestParam Optional<String> keyword) {
        if (keyword.isEmpty() || keyword.get().isBlank()) {
            return ResponseEntity.badRequest().body("Keyword is required");
        }
        List<Product> results = service.getProducts().stream()
            .filter(p -> p.getName().toLowerCase().contains(keyword.get().toLowerCase()))
            .collect(Collectors.toList());

        if (results.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No products found");
        }
    return ResponseEntity.ok(results);
    }

}
