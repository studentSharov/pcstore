package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.controller.dto.ProductCreateRequest;
import com.pcstore.pcstore.controller.dto.ProductUpdateRequest;
import com.pcstore.pcstore.entity.Category;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.repository.CategoryRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductRepository productRepository,
                             CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // публичный доступ (GET разрешён всем)
    @GetMapping
    public List<Product> getAll(@RequestParam(required = false) Long categoryId) {
        if (categoryId != null) {
            return productRepository.findByCategory_Id(categoryId);
        }
        return productRepository.findAll();
    }
    
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        description = "Тело запроса для создания товара",
        content = @io.swagger.v3.oas.annotations.media.Content(
                mediaType = "application/json",
                examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                        name = "CreateProductExample",
                        value = "{\n  \"name\": \"RTX 4060\",\n  \"description\": \"Видеокарта\",\n  \"price\": 15999.99,\n  \"categoryId\": 2\n}"
                )
        )
    )

    // только ADMIN
    @PostMapping
    public Product create(@Valid @RequestBody ProductCreateRequest request) {

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + request.getCategoryId()));

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(category);

        return productRepository.save(product);
    }

    // только ADMIN
    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id,
                                          @Valid @RequestBody ProductUpdateRequest request) {

        Product product = productRepository.findById(id).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + request.getCategoryId()));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(category);

        Product saved = productRepository.save(product);
        return ResponseEntity.ok(saved);
    }

    // только ADMIN
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}