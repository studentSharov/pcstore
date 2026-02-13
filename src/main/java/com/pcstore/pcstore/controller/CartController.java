package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.controller.dto.CartItemResponse;
import com.pcstore.pcstore.controller.dto.CartResponse;
import com.pcstore.pcstore.controller.dto.UpdateQuantityRequest;
import com.pcstore.pcstore.entity.Build;
import com.pcstore.pcstore.entity.Cart;
import com.pcstore.pcstore.entity.CartItem;
import com.pcstore.pcstore.entity.CartStatus;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.repository.BuildRepository;
import com.pcstore.pcstore.repository.CartItemRepository;
import com.pcstore.pcstore.repository.CartRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@io.swagger.v3.oas.annotations.tags.Tag(
        name = "Cart",
        description = "Корзина пользователя (нужна авторизация)"
)
@io.swagger.v3.oas.annotations.security.SecurityRequirement(
        name = com.pcstore.pcstore.config.OpenApiConfig.BASIC_SCHEME_NAME
)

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

    // ✅ Получить (или создать) активную корзину текущего пользователя
    @GetMapping
    public CartResponse getMyCart(Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);
        return toResponse(cart);
    }

    // ✅ Добавить ОТДЕЛЬНЫЙ товар в корзину
    // POST /api/cart/items/product/{productId}
    @PostMapping("/items/product/{productId}")
    public ResponseEntity<CartResponse> addProduct(@PathVariable Long productId, Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();

        // если такой product уже есть в корзине — увеличиваем quantity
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

    // ✅ Добавить СБОРКУ целиком в корзину (как один item)
    // POST /api/cart/items/build/{buildId}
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
    
@io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        description = "Изменение количества позиции корзины",
        content = @io.swagger.v3.oas.annotations.media.Content(
                mediaType = "application/json",
                examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                        name = "UpdateQuantityExample",
                        value = "{\n  \"quantity\": 2\n}"
                )
        )
)

   // ✅ Изменить количество
// PATCH /api/cart/items/{itemId} body: {"quantity":2}
@PatchMapping("/items/{itemId}")
public ResponseEntity<CartResponse> updateQuantity(@PathVariable Long itemId,
                                                  @Valid @RequestBody UpdateQuantityRequest request,
                                                  Principal principal) {

    int qty = request.getQuantity();

    Cart cart = getOrCreateActiveCart(principal);

    CartItem item = cartItemRepository.findById(itemId).orElse(null);
    if (item == null) return ResponseEntity.notFound().build();

    // защита: нельзя менять чужой item
    if (!item.getCart().getId().equals(cart.getId())) {
        return ResponseEntity.status(403).build();
    }

    item.setQuantity(qty);
    cartItemRepository.save(item);

    return ResponseEntity.ok(toResponse(cart));
}

    // ✅ Удалить позицию из корзины
    // DELETE /api/cart/items/{itemId}
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(@PathVariable Long itemId, Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);

        CartItem item = cartItemRepository.findById(itemId).orElse(null);
        if (item == null) return ResponseEntity.notFound().build();

        if (!item.getCart().getId().equals(cart.getId())) {
            return ResponseEntity.status(403).build();
        }

        // удаляем через коллекцию, чтобы orphanRemoval сработал
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        cartRepository.save(cart);

        return ResponseEntity.ok(toResponse(cart));
    }

    // ✅ Очистить корзину
    // POST /api/cart/clear
    @PostMapping("/clear")
    public ResponseEntity<CartResponse> clearCart(Principal principal) {
        Cart cart = getOrCreateActiveCart(principal);
        cart.getItems().clear();
        cartRepository.save(cart);
        return ResponseEntity.ok(toResponse(cart));
    }

    // ===== Helpers =====

    private Cart getOrCreateActiveCart(Principal principal) {
        String username = (principal != null) ? principal.getName() : null;
        if (username == null || username.isBlank()) {
            // если security включён, сюда не должны попадать без авторизации
            throw new RuntimeException("Unauthorized");
        }

        return cartRepository.findByOwnerUsernameAndStatus(username, CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setOwnerUsername(username);
                    c.setStatus(CartStatus.ACTIVE);
                    return cartRepository.save(c);
                });
    }

    private CartResponse toResponse(Cart cart) {
        // ВАЖНО: чтобы items были актуальны, берём из cart.getItems()
        // (Hibernate может подгружать лениво — но при REST обычно хватает)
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
                // некорректная запись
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
        if (build.getProducts() != null) {
            for (Product p : build.getProducts()) {
                sum += p.getPrice();
            }
        }
        return sum;
    }
}