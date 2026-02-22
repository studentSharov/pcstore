package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.controller.dto.BuildCreateRequest;
import com.pcstore.pcstore.controller.dto.BuildItemResponse;
import com.pcstore.pcstore.controller.dto.BuildResponse;
import com.pcstore.pcstore.entity.Build;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.exception.UnauthorizedException;
import com.pcstore.pcstore.repository.BuildRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

    // GET /api/builds (публічно)
    @GetMapping
    public List<BuildResponse> getAllBuilds() {
        return buildRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // POST /api/builds (тільки авторизовані)
    @PostMapping
    public BuildResponse createBuild(@Valid @RequestBody BuildCreateRequest request, Principal principal) {
        String username = requireUsername(principal);

        Build build = new Build();
        build.setName(request.getName());
        build.setOwnerUsername(username);

        Build saved = buildRepository.save(build);
        return toResponse(saved);
    }

    // GET /api/builds/{buildId} (публічно)
    @GetMapping("/{buildId}")
    public ResponseEntity<BuildResponse> getBuild(@PathVariable Long buildId) {
        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(toResponse(build));
    }

    // DELETE /api/builds/{buildId} (тільки власник)
    @DeleteMapping("/{buildId}")
    public ResponseEntity<Void> deleteBuild(@PathVariable Long buildId, Principal principal) {

        String username = requireUsername(principal);

        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();

        if (!username.equals(build.getOwnerUsername())) {
            return ResponseEntity.status(403).build();
        }

        try {
            buildRepository.deleteById(buildId);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).build();
        }
    }

    private String requireUsername(Principal principal) {
        String username = (principal != null) ? principal.getName() : null;
        if (username == null || username.isBlank()) {
            throw new UnauthorizedException("Unauthorized");
        }
        return username;
    }

    private BuildResponse toResponse(Build build) {

        // Якщо у твоєму Build метод називається НЕ getItems(),
        // нижче я дам 1 команду як швидко знайти правильний.
        var buildItems = build.getItems();

        List<BuildItemResponse> items = new ArrayList<>();
        if (buildItems != null) {
            for (var it : buildItems) {
                Product p = it.getProduct();
                int qty = it.getQuantity();

                items.add(new BuildItemResponse(
                        it.getId(),
                        it.getSlotType(),
                        p,
                        qty,
                        it.getSubType()
                ));
            }
        }

        double total = 0;
        for (BuildItemResponse it : items) {
            if (it.getProduct() != null) {
                total += it.getProduct().getPrice() * it.getQuantity();
            }
        }

        boolean canAddToCart = !items.isEmpty();
        List<String> issues = new ArrayList<>();
        if (items.isEmpty()) issues.add("Збірка порожня.");

        LocalDateTime createdAt = build.getCreatedAt();

        return new BuildResponse(
                build.getId(),
                build.getName(),
                build.getOwnerUsername(),
                createdAt,
                items,
                total,
                canAddToCart,
                issues
        );
    }
}
