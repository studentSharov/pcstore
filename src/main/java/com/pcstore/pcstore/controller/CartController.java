// src/main/java/com/pcstore/pcstore/controller/CartController.java
package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.controller.dto.CartItemResponse;
import com.pcstore.pcstore.controller.dto.CartResponse;
import com.pcstore.pcstore.controller.dto.UpdateQuantityRequest;
import com.pcstore.pcstore.entity.Build;
import com.pcstore.pcstore.entity.BuildItem;
import com.pcstore.pcstore.entity.Cart;
import com.pcstore.pcstore.entity.CartItem;
import com.pcstore.pcstore.entity.CartStatus;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.exception.UnauthorizedException;
import com.pcstore.pcstore.repository.BuildRepository;
import com.pcstore.pcstore.repository.CartItemRepository;
import com.pcstore.pcstore.repository.CartRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "Cart", description = "Корзина пользователя (нужна авторизация)")
@SecurityRequirement(name = com.pcstore.pcstore.config.OpenApiConfig.BASIC_SCHEME_NAME)
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final BuildRepository buildRepository;

    public CartController(CartRepository cartRepository,
                          CartItemRepository cartItemRepository,
                          ProductRepository productRepository,
                          BuildRepository buildRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.buildRepository = buildRepository;
        System.out.println(">>> CartController LOADED OK");
    }

    @Operation(summary = "Получить мою корзину (ACTIVE)",
            description = "Возвращает активную корзину текущего пользователя. Если её нет — создаёт новую.")
    @GetMapping
    public CartResponse getMyCart(Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);
        return toResponse(cart);
    }

    @Operation(summary = "История оформленных корзин",
            description = "Возвращает все корзины со статусом CHECKED_OUT текущего пользователя (аналог заказов без Order).")
    @GetMapping("/history")
    public List<CartResponse> history(Principal principal) {
        String username = requireUsername(principal);

        return cartRepository
                .findByOwnerUsernameAndStatusOrderByUpdatedAtDesc(username, CartStatus.CHECKED_OUT)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Operation(summary = "Добавить товар в корзину",
            description = "Добавляет товар в активную корзину. Если такой товар уже есть — увеличивает quantity.")
    @PostMapping("/items/product/{productId}")
    public ResponseEntity<CartResponse> addProduct(@PathVariable Long productId, Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();

        CartItem item = cartItemRepository.findByCart_IdAndProduct_Id(cart.getId(), productId).orElse(null);
        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(1);
            cart.getItems().add(item);
        } else {
            item.setQuantity(item.getQuantity() + 1);
        }

        cartRepository.save(cart);
        return ResponseEntity.ok(toResponse(cart));
    }

    @Operation(summary = "Добавить сборку в корзину",
            description = "Добавляет сборку в активную корзину. Если уже есть — увеличивает quantity.")
    @PostMapping("/items/build/{buildId}")
    public ResponseEntity<CartResponse> addBuild(@PathVariable Long buildId, Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);

        Build build = buildRepository.findById(buildId).orElse(null);
        if (build == null) return ResponseEntity.notFound().build();

        CartItem item = cartItemRepository.findByCart_IdAndBuild_Id(cart.getId(), buildId).orElse(null);
        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setBuild(build);
            item.setQuantity(1);
            cart.getItems().add(item);
        } else {
            item.setQuantity(item.getQuantity() + 1);
        }

        cartRepository.save(cart);
        return ResponseEntity.ok(toResponse(cart));
    }

    @Operation(summary = "Изменить количество позиции",
            description = "Меняет quantity у позиции в текущей корзине. Нельзя менять чужой item.")
    @PatchMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateQuantity(@PathVariable Long itemId,
                                                      @RequestBody UpdateQuantityRequest request,
                                                      Principal principal) {

        if (request == null || request.getQuantity() == null) {
            return ResponseEntity.badRequest().build();
        }

        int qty = request.getQuantity();
        if (qty < 1) {
            return ResponseEntity.badRequest().build();
        }

        Cart cart = getOrCreateActiveCart(principal);

        CartItem item = cartItemRepository.findById(itemId).orElse(null);
        if (item == null) return ResponseEntity.notFound().build();

        if (!item.getCart().getId().equals(cart.getId())) {
            return ResponseEntity.status(403).build();
        }

        item.setQuantity(qty);
        cartItemRepository.save(item);

        return ResponseEntity.ok(toResponse(cart));
    }

    @Operation(summary = "Удалить позицию из корзины",
            description = "Удаляет позицию из активной корзины. Нельзя удалять чужой item.")
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(@PathVariable Long itemId, Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);

        CartItem item = cartItemRepository.findById(itemId).orElse(null);
        if (item == null) return ResponseEntity.notFound().build();

        if (!item.getCart().getId().equals(cart.getId())) {
            return ResponseEntity.status(403).build();
        }

        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        cartRepository.save(cart);

        return ResponseEntity.ok(toResponse(cart));
    }

    @Operation(summary = "Очистить корзину", description = "Удаляет все позиции из активной корзины.")
    @PostMapping("/clear")
    public ResponseEntity<CartResponse> clearCart(Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);
        cart.getItems().clear();
        cartRepository.save(cart);
        return ResponseEntity.ok(toResponse(cart));
    }

    @Operation(summary = "Оформить корзину (checkout)",
            description = "Переводит текущую ACTIVE корзину в CHECKED_OUT и создаёт новую пустую ACTIVE корзину.")
    @PostMapping("/checkout")
    public ResponseEntity<CartResponse> checkout(Principal principal) {

        Cart active = getOrCreateActiveCart(principal);

        if (active.getItems() == null || active.getItems().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        active.setStatus(CartStatus.CHECKED_OUT);
        Cart checkedOut = cartRepository.save(active);

        Cart newCart = new Cart();
        newCart.setOwnerUsername(checkedOut.getOwnerUsername());
        newCart.setStatus(CartStatus.ACTIVE);
        cartRepository.save(newCart);

        return ResponseEntity.ok(toResponse(checkedOut));
    }

    private String requireUsername(Principal principal) {
        String username = (principal != null) ? principal.getName() : null;
        if (username == null || username.isBlank()) {
            throw new UnauthorizedException("Unauthorized");
        }
        return username;
    }

    private Cart getOrCreateActiveCart(Principal principal) {
        String username = requireUsername(principal);

        return cartRepository.findByOwnerUsernameAndStatus(username, CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setOwnerUsername(username);
                    c.setStatus(CartStatus.ACTIVE);
                    return cartRepository.save(c);
                });
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = new ArrayList<>();
        double total = 0;

        for (CartItem item : cart.getItems()) {

            String type;
            double unitPrice;

            if (item.getProduct() != null) {
                type = "PRODUCT";
                unitPrice = item.getProduct().getPrice();
            } else if (item.getBuild() != null) {
                type = "BUILD";
                unitPrice = calcBuildPrice(item.getBuild());
            } else {
                type = "UNKNOWN";
                unitPrice = 0;
            }

            double lineTotal = unitPrice * item.getQuantity();
            total += lineTotal;

            items.add(new CartItemResponse(
                    item.getId(),
                    type,
                    item.getQuantity(),
                    item.getProduct(),
                    item.getBuild(),
                    unitPrice,
                    lineTotal
            ));
        }

        return new CartResponse(
                cart.getId(),
                cart.getOwnerUsername(),
                cart.getStatus().name(),
                cart.getCreatedAt(),
                cart.getUpdatedAt(),
                items,
                total
        );
    }

    private double calcBuildPrice(Build build) {
    double sum = 0;
    if (build.getItems() != null) {
        for (BuildItem it : build.getItems()) {
            if (it.getProduct() != null) {
                sum += it.getProduct().getPrice() * Math.max(1, it.getQuantity());
            }
        }
    }
    return sum;
}

}
