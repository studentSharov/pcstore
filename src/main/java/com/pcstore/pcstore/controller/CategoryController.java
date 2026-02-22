package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.config.OpenApiConfig;
import com.pcstore.pcstore.controller.dto.CategoryCreateRequest;
import com.pcstore.pcstore.controller.dto.CategoryUpdateRequest;
import com.pcstore.pcstore.entity.Category;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.repository.CategoryRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categories", description = "Категории товаров (публично смотреть, админ управляет)")
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryController(CategoryRepository categoryRepository,
                              ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Operation(summary = "Список категорий", description = "Публичный доступ. Возвращает все категории.")
    @GetMapping
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @Operation(summary = "Товары категории", description = "Публичный доступ. Возвращает товары по categoryId. Если категории нет — 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список товаров категории"),
            @ApiResponse(responseCode = "404", description = "Категория не найдена")
    })
    @GetMapping("/{id}/products")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable Long id) {

        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(productRepository.findByCategory_Id(id));
    }

    @Operation(summary = "Создать категорию (ADMIN)", description = "Создаёт новую категорию.")
    @SecurityRequirement(name = OpenApiConfig.BASIC_SCHEME_NAME)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Категория создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Нет прав (не ADMIN)")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            description = "Тело запроса для создания категории",
            content = @io.swagger.v3.oas.annotations.media.Content(
                    mediaType = "application/json",
                    examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                            name = "CreateCategoryExample",
                            value = "{\n  \"name\": \"GPU\"\n}"
                    )
            )
    )
    @PostMapping
    public Category create(@Valid @RequestBody CategoryCreateRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        return categoryRepository.save(category);
    }

    @Operation(summary = "Обновить категорию (ADMIN)", description = "Полностью обновляет имя категории по id.")
    @SecurityRequirement(name = OpenApiConfig.BASIC_SCHEME_NAME)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Категория обновлена"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Нет прав (не ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Категория не найдена")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Category> update(@PathVariable Long id,
                                           @Valid @RequestBody CategoryUpdateRequest request) {

        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) return ResponseEntity.notFound().build();

        category.setName(request.getName());
        Category saved = categoryRepository.save(category);

        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Удалить категорию (ADMIN)",
            description = "Удаляет категорию. Если на неё ссылаются продукты — вернётся 409 Conflict.")
    @SecurityRequirement(name = OpenApiConfig.BASIC_SCHEME_NAME)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Категория удалена"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Нет прав (не ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Категория не найдена"),
            @ApiResponse(responseCode = "409", description = "Есть продукты в категории")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        try {
            categoryRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).build();
        }
    }
}
