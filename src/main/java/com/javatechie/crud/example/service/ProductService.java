package com.javatechie.crud.example.service;

import com.javatechie.crud.example.entity.Product;
import com.javatechie.crud.example.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository repository;

    public Product saveProduct(Product product) {
        logger.info("Creating new product: {}", product.getName());
        Product saved = repository.save(product);
        logger.info("Product created with ID: {}", saved.getId());
        return saved;
    }

    public List<Product> saveProducts(List<Product> products) {
        logger.info("Creating {} products in batch", products.size());
        List<Product> saved = repository.saveAll(products);
        logger.info("Successfully created {} products", saved.size());
        return saved;
    }

    public List<Product> getProducts() {
        logger.debug("Fetching all products");
        return repository.findAll();
    }

    public Product getProductById(int id) {
        logger.debug("Fetching product with ID: {}", id);
        return repository.findById(id).orElse(null);
    }

    public Product getProductByName(String name) {
        logger.debug("Fetching product with name: {}", name);
        return repository.findByName(name);
    }

    public List<Product> searchByKeyword(String keyword) {
        logger.debug("Searching products with keyword: {}", keyword);
        List<Product> results = repository.findAll().stream()
            .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
            .collect(Collectors.toList());
        logger.info("Search returned {} results for keyword: {}", results.size(), keyword);
        return results;
    }

    public void deleteProduct(int id) {
        if (!repository.existsById(id)) {
            logger.warn("Attempted to delete non-existent product with ID: {}", id);
            throw new IllegalArgumentException("Product not found with ID: " + id);
        }
        logger.info("Deleting product with ID: {}", id);
        repository.deleteById(id);
        logger.info("Successfully deleted product with ID: {}", id);
    }

    public Product updateProduct(Product product) {
        logger.debug("Updating product with ID: {}", product.getId());
        Product existingProduct = repository.findById(product.getId())
            .orElseThrow(() -> {
                logger.error("Product not found with ID: {}", product.getId());
                return new IllegalArgumentException("Product not found with ID: " + product.getId());
            });

        existingProduct.setName(product.getName());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setPrice(product.getPrice());

        Product updated = repository.save(existingProduct);
        logger.info("Successfully updated product with ID: {}", updated.getId());
        return updated;
    }
}
