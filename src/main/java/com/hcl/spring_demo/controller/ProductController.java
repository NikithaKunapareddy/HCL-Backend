package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.exception.InvalidProductException;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Create product
    @PostMapping
    public ResponseEntity<Product> save(@Valid @RequestBody Product product) {
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    // Read all products
    @GetMapping
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    // Search products by name, price, or both
    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double price) {

        if (name != null && name.isBlank()) {
            throw new InvalidProductException("Product name cannot be empty");
        }
        if (price != null && price < 0) {
            throw new InvalidProductException("Price cannot be negative");
        }

        List<Product> products;
        if (name != null && price != null) {
            products = productRepository.findByNameAndPrice(name, price);
        } else if (name != null) {
            products = productRepository.findByName(name);
        } else if (price != null) {
            products = productRepository.findByPrice(price);
        } else {
            throw new InvalidProductException("Please provide name or price to search");
        }

        if (products.isEmpty()) {
            throw new ProductNotFoundException("No matching products found");
        }
        return products;
    }

    // Read product by ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));
    }

    // Update product
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Integer id, @Valid @RequestBody Product product) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));

        existingProduct.setName(product.getName());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setPrice(product.getPrice());
        return productRepository.save(existingProduct);
    }

    // Delete product by ID
    @DeleteMapping("/{id}")
    public String deleteProductById(@PathVariable Integer id) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));

        productRepository.delete(existingProduct);
        return "Product deleted successfully";
    }

    // Partially update product
    @PatchMapping("/{id}")
    public Product patchProduct(@PathVariable Integer id, @RequestBody Product product) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));

        if (product.getName() != null) {
            if (product.getName().isBlank()) {
                throw new InvalidProductException("Product name cannot be empty");
            }
            existingProduct.setName(product.getName());
        }

        if (product.getQuantity() != null) {
            if (product.getQuantity() < 0) {
                throw new InvalidProductException("Quantity cannot be negative");
            }
            existingProduct.setQuantity(product.getQuantity());
        }

        if (product.getPrice() != null) {
            if (product.getPrice() < 0) {
                throw new InvalidProductException("Price cannot be negative");
            }
            existingProduct.setPrice(product.getPrice());
        }

        return productRepository.save(existingProduct);
    }

    //search by name
    @GetMapping
}
