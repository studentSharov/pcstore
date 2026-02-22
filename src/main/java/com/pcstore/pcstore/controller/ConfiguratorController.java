package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.controller.dto.BuildCreateRequest;
import com.pcstore.pcstore.controller.dto.BuildItemResponse;
import com.pcstore.pcstore.controller.dto.BuildItemUpsertRequest;
import com.pcstore.pcstore.controller.dto.BuildResponse;
import com.pcstore.pcstore.entity.*;
import com.pcstore.pcstore.exception.UnauthorizedException;
import com.pcstore.pcstore.repository.BuildItemRepository;
import com.pcstore.pcstore.repository.BuildRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/configurator")
public class ConfiguratorController {

    private final BuildRepository buildRepository;
    private final BuildItemRepository buildItemRepository;
    private final ProductRepository productRepository;

    public ConfiguratorController(BuildRepository buildRepository,
                                  BuildItemRepository buildItemRepository,
                                  ProductRepository productRepository) {
        this.buildRepository = buildRepository;
        this.buildItemRepository = buildItemRepository;
        this.productRepository = productRepository;
    }

    // ✅ Мої збірки
    @GetMapping("/builds")
    public List<BuildResponse> myBuilds(Principal principal) {
        String username = requireUsername(principal);
        return buildRepository.findByOwnerUsernameOrderByCreatedAtDesc(username)
                .stream().map(this::toResponseWithValidation).toList();
    }

    // ✅ Створити нову збірку
    @PostMapping("/builds")
    public BuildResponse create(@Valid @RequestBody BuildCreateRequest req, Principal principal) {
        String username = requireUsername(principal);

        Build b = new Build();
        b.setOwnerUsername(username);
        b.setName(req.getName());

        Build saved = buildRepository.save(b);
        return toResponseWithValidation(saved);
    }

    // ✅ Отримати збірку
    @GetMapping("/builds/{id}")
    public ResponseEntity<BuildResponse> get(@PathVariable Long id, Principal principal) {
        String username = requireUsername(principal);

        Build b = buildRepository.findById(id).orElse(null);
        if (b == null) return ResponseEntity.notFound().build();
        if (!username.equals(b.getOwnerUsername())) return ResponseEntity.status(403).build();

        return ResponseEntity.ok(toResponseWithValidation(b));
    }

    // ✅ Встановити SINGLE-слот (CPU/MB/GPU/PSU/CASE/COOLING)
    @PutMapping("/builds/{buildId}/slot/{slotType}")
    public ResponseEntity<BuildResponse> setSingleSlot(@PathVariable Long buildId,
                                                       @PathVariable BuildSlotType slotType,
                                                       @Valid @RequestBody BuildItemUpsertRequest req,
                                                       Principal principal) {
        String username = requireUsername(principal);

        if (isMulti(slotType)) return ResponseEntity.badRequest().build();

        Build b = buildRepository.findById(buildId).orElse(null);
        if (b == null) return ResponseEntity.notFound().build();
        if (!username.equals(b.getOwnerUsername())) return ResponseEntity.status(403).build();

        Product p = productRepository.findById(req.getProductId()).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();

        // видаляємо попередній item цього слоту
        b.getItems().removeIf(it -> it.getSlotType() == slotType);

        BuildItem item = new BuildItem();
        item.setBuild(b);
        item.setSlotType(slotType);
        item.setProduct(p);
        item.setQuantity(1);
        item.setSubType(req.getSubType());

        b.getItems().add(item);

        Build saved = buildRepository.save(b);
        return ResponseEntity.ok(toResponseWithValidation(saved));
    }

    // ✅ Додати в MULTI-слот (RAM/STORAGE/CASE_FAN) — можна кілька
    @PostMapping("/builds/{buildId}/slot/{slotType}")
    public ResponseEntity<BuildResponse> addToMultiSlot(@PathVariable Long buildId,
                                                        @PathVariable BuildSlotType slotType,
                                                        @Valid @RequestBody BuildItemUpsertRequest req,
                                                        Principal principal) {
        String username = requireUsername(principal);

        if (!isMulti(slotType)) return ResponseEntity.badRequest().build();

        Build b = buildRepository.findById(buildId).orElse(null);
        if (b == null) return ResponseEntity.notFound().build();
        if (!username.equals(b.getOwnerUsername())) return ResponseEntity.status(403).build();

        Product p = productRepository.findById(req.getProductId()).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();

        BuildItem item = new BuildItem();
        item.setBuild(b);
        item.setSlotType(slotType);
        item.setProduct(p);
        item.setQuantity(req.getQuantity() == null ? 1 : req.getQuantity());
        item.setSubType(req.getSubType());

        b.getItems().add(item);

        Build saved = buildRepository.save(b);
        return ResponseEntity.ok(toResponseWithValidation(saved));
    }

    // ✅ Оновити кількість у build item
    @PatchMapping("/builds/{buildId}/items/{itemId}/qty")
    public ResponseEntity<BuildResponse> updateQty(@PathVariable Long buildId,
                                                   @PathVariable Long itemId,
                                                   @RequestBody Map<String, Integer> body,
                                                   Principal principal) {
        String username = requireUsername(principal);

        Build b = buildRepository.findById(buildId).orElse(null);
        if (b == null) return ResponseEntity.notFound().build();
        if (!username.equals(b.getOwnerUsername())) return ResponseEntity.status(403).build();

        BuildItem it = b.getItems().stream().filter(x -> Objects.equals(x.getId(), itemId)).findFirst().orElse(null);
        if (it == null) return ResponseEntity.notFound().build();

        Integer qty = body.get("quantity");
        if (qty == null || qty < 1) return ResponseEntity.badRequest().build();

        it.setQuantity(qty);
        buildRepository.save(b);

        return ResponseEntity.ok(toResponseWithValidation(b));
    }

    // ✅ Видалити item зі збірки
    @DeleteMapping("/builds/{buildId}/items/{itemId}")
    public ResponseEntity<BuildResponse> removeItem(@PathVariable Long buildId,
                                                    @PathVariable Long itemId,
                                                    Principal principal) {
        String username = requireUsername(principal);

        Build b = buildRepository.findById(buildId).orElse(null);
        if (b == null) return ResponseEntity.notFound().build();
        if (!username.equals(b.getOwnerUsername())) return ResponseEntity.status(403).build();

        b.getItems().removeIf(x -> Objects.equals(x.getId(), itemId));
        Build saved = buildRepository.save(b);

        return ResponseEntity.ok(toResponseWithValidation(saved));
    }

    // ✅ Перевірка сумісності / готовності (можна викликати з фронту)
    @GetMapping("/builds/{buildId}/validate")
    public ResponseEntity<BuildResponse> validate(@PathVariable Long buildId, Principal principal) {
        String username = requireUsername(principal);

        Build b = buildRepository.findById(buildId).orElse(null);
        if (b == null) return ResponseEntity.notFound().build();
        if (!username.equals(b.getOwnerUsername())) return ResponseEntity.status(403).build();

        return ResponseEntity.ok(toResponseWithValidation(b));
    }

    // ---------------- helpers ----------------

    private boolean isMulti(BuildSlotType t) {
        return t == BuildSlotType.RAM || t == BuildSlotType.STORAGE || t == BuildSlotType.CASE_FAN;
    }

    private String requireUsername(Principal principal) {
        String username = principal != null ? principal.getName() : null;
        if (username == null || username.isBlank()) throw new UnauthorizedException("Unauthorized");
        return username;
    }

    private BuildResponse toResponseWithValidation(Build b) {
        List<BuildItemResponse> items = b.getItems().stream()
                .map(it -> new BuildItemResponse(it.getId(), it.getSlotType(), it.getProduct(), it.getQuantity(), it.getSubType()))
                .toList();

        double total = 0;
        for (BuildItemResponse it : items) {
            double price = it.getProduct() != null ? it.getProduct().getPrice() : 0;
            total += price * it.getQuantity();
        }

        List<String> issues = validateBuild(b);
        boolean ready = issues.isEmpty();

        return new BuildResponse(
                b.getId(),
                b.getName(),
                b.getOwnerUsername(),
                b.getCreatedAt(),
                items,
                total,
                ready,
                issues
        );
    }

    // ✅ Мінімальна (але “серйозна”) валідація сумісності
    private List<String> validateBuild(Build b) {
        List<String> issues = new ArrayList<>();

        // обов’язкові слоти (GPU обов’язковий)
        List<BuildSlotType> requiredSingle = List.of(
                BuildSlotType.CPU,
                BuildSlotType.MOTHERBOARD,
                BuildSlotType.GPU,
                BuildSlotType.PSU,
                BuildSlotType.CASE,
                BuildSlotType.COOLING
        );
        for (BuildSlotType t : requiredSingle) {
            if (b.getItems().stream().noneMatch(it -> it.getSlotType() == t)) {
                issues.add("Не обрано обов’язковий компонент: " + t.name());
            }
        }
        // RAM і STORAGE теж потрібні хоча б 1
        if (b.getItems().stream().noneMatch(it -> it.getSlotType() == BuildSlotType.RAM)) {
            issues.add("Не додано оперативну пам’ять (RAM).");
        }
        if (b.getItems().stream().noneMatch(it -> it.getSlotType() == BuildSlotType.STORAGE)) {
            issues.add("Не додано накопичувач (Storage).");
        }

        // дістаємо ключові компоненти
        Product cpu = singleProduct(b, BuildSlotType.CPU);
        Product mb  = singleProduct(b, BuildSlotType.MOTHERBOARD);
        Product gpu = singleProduct(b, BuildSlotType.GPU);
        Product psu = singleProduct(b, BuildSlotType.PSU);
        Product pcCase = singleProduct(b, BuildSlotType.CASE);
        Product cooling = singleProduct(b, BuildSlotType.COOLING);

        // CPU ↔ MB: socket
        String cpuSocket = specStr(cpu, "socket");
        String mbSocket = specStr(mb, "socket");
        if (cpu != null && mb != null && cpuSocket != null && mbSocket != null && !cpuSocket.equalsIgnoreCase(mbSocket)) {
            issues.add("Несумісність CPU ↔ Motherboard: socket " + cpuSocket + " ≠ " + mbSocket);
        }

        // RAM ↔ MB: type (DDR4/DDR5)
        String mbRamType = specStr(mb, "ramType");
        for (BuildItem it : b.getItems()) {
            if (it.getSlotType() == BuildSlotType.RAM) {
                String ramType = specStr(it.getProduct(), "type");
                if (mb != null && mbRamType != null && ramType != null && !mbRamType.equalsIgnoreCase(ramType)) {
                    issues.add("Несумісність RAM ↔ Motherboard: " + ramType + " ≠ " + mbRamType);
                    break;
                }
            }
        }

        // Case ↔ MB: formFactor ∈ supportedFormFactors
        String mbForm = specStr(mb, "formFactor");
        List<String> caseForms = specStrList(pcCase, "supportedFormFactors");
        if (mb != null && pcCase != null && mbForm != null && caseForms != null && !caseForms.isEmpty()) {
            boolean ok = caseForms.stream().anyMatch(x -> x.equalsIgnoreCase(mbForm));
            if (!ok) issues.add("Несумісність Case ↔ Motherboard: форм-фактор " + mbForm + " не підтримується корпусом.");
        }

        // PSU watt: cpu.tdp + gpu.tdp + 100, *1.2
        Integer cpuTdp = specInt(cpu, "tdp");
        Integer gpuTdp = specInt(gpu, "tdp");
        Integer psuWatt = specInt(psu, "watt");
        if (psu != null && psuWatt != null && cpuTdp != null && gpuTdp != null) {
            double estimated = cpuTdp + gpuTdp + 100;
            double need = estimated * 1.2;
            if (psuWatt < need) issues.add("Недостатня потужність PSU: " + psuWatt + "W < " + Math.round(need) + "W (із запасом).");
        }

        // Cooling ↔ CPU socket: supportedSockets
        List<String> coolSockets = specStrList(cooling, "supportedSockets");
        if (cooling != null && cpu != null && cpuSocket != null && coolSockets != null && !coolSockets.isEmpty()) {
            boolean ok = coolSockets.stream().anyMatch(x -> x.equalsIgnoreCase(cpuSocket));
            if (!ok) issues.add("Несумісність Cooling ↔ CPU: socket " + cpuSocket + " не підтримується охолодженням.");
        }

        return issues;
    }

    private Product singleProduct(Build b, BuildSlotType t) {
        return b.getItems().stream()
                .filter(it -> it.getSlotType() == t)
                .map(BuildItem::getProduct)
                .findFirst().orElse(null);
    }

    private String specStr(Product p, String key) {
        if (p == null || p.getSpecs() == null) return null;
        Object v = p.getSpecs().get(key);
        return v != null ? String.valueOf(v) : null;
    }

    private Integer specInt(Product p, String key) {
        if (p == null || p.getSpecs() == null) return null;
        Object v = p.getSpecs().get(key);
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    @SuppressWarnings("unchecked")
    private List<String> specStrList(Product p, String key) {
        if (p == null || p.getSpecs() == null) return null;
        Object v = p.getSpecs().get(key);
        if (v == null) return null;

        if (v instanceof List<?> list) {
            return list.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return null;
    }
}
