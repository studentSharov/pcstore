package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.controller.dto.BuildCreateRequest;
import com.pcstore.pcstore.controller.dto.BuildResponse;
import com.pcstore.pcstore.entity.Build;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.repository.BuildRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/builds")
public class BuildController {

    private final BuildRepository buildRepository;
    private final ProductRepository productRepository;

    public BuildController(BuildRepository buildRepository,
                           ProductRepository productRepository) {
        this.buildRepository = buildRepository;
        this.productRepository = productRepository;
        System.out.println(">>> BuildController LOADED OK");
    }

    // ✅ 1.1 Получить список сборок
    // GET /api/builds
    @GetMapping
    public List<BuildResponse> getAllBuilds() {
        return buildRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ✅ Создать сборку
    // POST /api/builds
   @PostMapping
public BuildResponse createBuild(@Valid @RequestBody BuildCreateRequest request) {

    Build build = new Build();
    build.setName(request.getName());

    Build saved = buildRepository.save(build);
    return toResponse(saved);
}

    // ✅ Добавить товар в сборку (1 товар на категорию)
    // POST /api/builds/{buildId}/add/{productId}
    @PostMapping("/{buildId}/add/{productId}")
    public ResponseEntity<BuildResponse> addToBuild(@PathVariable Long buildId,
                                                    @PathVariable Long productId) {

        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();

        // правило: 1 товар на категорию (если категория задана)
        build.getProducts().removeIf(p ->
                p.getCategory() != null &&
                product.getCategory() != null &&
                p.getCategory().getId().equals(product.getCategory().getId())
        );

        build.getProducts().add(product);

        Build saved = buildRepository.save(build);
        return ResponseEntity.ok(toResponse(saved));
    }

    // ✅ Получить сборку
    // GET /api/builds/{buildId}
    @GetMapping("/{buildId}")
    public ResponseEntity<BuildResponse> getBuild(@PathVariable Long buildId) {

        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(toResponse(build));
    }

    // ✅ 1.2 Удалить сборку
    // DELETE /api/builds/{buildId}
    //
    // ВАЖНО: если есть таблицы с FK на builds (например cart.build_id),
    // Postgres может запретить удаление. Тогда вернём 409 Conflict.
    @DeleteMapping("/{buildId}")
    public ResponseEntity<Void> deleteBuild(@PathVariable Long buildId) {

        if (!buildRepository.existsById(buildId)) {
            return ResponseEntity.notFound().build();
        }

        try {
            buildRepository.deleteById(buildId);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            // например: cart_build_id_fkey зависит от builds
            return ResponseEntity.status(409).build();
        }
    }

    // ✅ 1.3 Удалить компонент из сборки по productId
    // DELETE /api/builds/{buildId}/remove/{productId}
    @DeleteMapping("/{buildId}/remove/{productId}")
    public ResponseEntity<BuildResponse> removeFromBuild(@PathVariable Long buildId,
                                                         @PathVariable Long productId) {

        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();

        boolean removed = build.getProducts().removeIf(p ->
                p.getId() != null && p.getId().equals(productId)
        );

        if (!removed) {
            // продукт не был в сборке
            return ResponseEntity.ok(toResponse(build));
        }

        Build saved = buildRepository.save(build);
        return ResponseEntity.ok(toResponse(saved));
    }

    // ✅ 1.3 (альтернатива) Удалить компонент из сборки по categoryId
    // DELETE /api/builds/{buildId}/removeByCategory/{categoryId}
    @DeleteMapping("/{buildId}/removeByCategory/{categoryId}")
    public ResponseEntity<BuildResponse> removeByCategory(@PathVariable Long buildId,
                                                          @PathVariable Long categoryId) {

        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();

        build.getProducts().removeIf(p ->
                p.getCategory() != null &&
                p.getCategory().getId() != null &&
                p.getCategory().getId().equals(categoryId)
        );

        Build saved = buildRepository.save(build);
        return ResponseEntity.ok(toResponse(saved));
    }

    // ✅ 1.4 Очистить сборку
    // POST /api/builds/{buildId}/clear
    @PostMapping("/{buildId}/clear")
    public ResponseEntity<BuildResponse> clearBuild(@PathVariable Long buildId) {

        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();

        build.getProducts().clear();

        Build saved = buildRepository.save(build);
        return ResponseEntity.ok(toResponse(saved));
    }

    private BuildResponse toResponse(Build build) {
        List<Product> products = build.getProducts();
        double total = 0;

        for (Product p : products) {
            total += p.getPrice();
        }

        return new BuildResponse(
                build.getId(),
                build.getName(),
                build.getCreatedAt(),
                products,
                total
        );
    }
}