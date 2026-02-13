package com.pcstore.pcstore.config;

import com.pcstore.pcstore.entity.Category;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.repository.CategoryRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedData(CategoryRepository categoryRepository,
                                      ProductRepository productRepository) {
        return args -> {

            // 1) Категории (основные комплектующие ПК)
            Map<String, Category> categories = new LinkedHashMap<>();
            categories.put("CPU", getOrCreateCategory(categoryRepository, "CPU"));
            categories.put("GPU", getOrCreateCategory(categoryRepository, "GPU"));
            categories.put("RAM", getOrCreateCategory(categoryRepository, "RAM"));
            categories.put("Motherboard", getOrCreateCategory(categoryRepository, "Motherboard"));
            categories.put("Storage", getOrCreateCategory(categoryRepository, "Storage"));
            categories.put("PSU", getOrCreateCategory(categoryRepository, "PSU"));
            categories.put("Case", getOrCreateCategory(categoryRepository, "Case"));
            categories.put("Cooling", getOrCreateCategory(categoryRepository, "Cooling"));
            categories.put("Monitor", getOrCreateCategory(categoryRepository, "Monitor"));
            categories.put("Keyboard", getOrCreateCategory(categoryRepository, "Keyboard"));
            categories.put("Mouse", getOrCreateCategory(categoryRepository, "Mouse"));

            // 2) Товары (добавляем только если такого имени ещё нет)
            // CPU
            addProductIfMissing(productRepository, categories.get("CPU"),
                    "Ryzen 5 5600", "6 ядер / 12 потоков", 4999.99);
            addProductIfMissing(productRepository, categories.get("CPU"),
                    "Intel Core i5-12400F", "6 ядер / 12 потоков", 5699.99);

            // GPU
            addProductIfMissing(productRepository, categories.get("GPU"),
                    "RTX 4060", "Видеокарта", 15999.99);
            addProductIfMissing(productRepository, categories.get("GPU"),
                    "RX 7600", "Видеокарта AMD", 14999.99);

            // RAM
            addProductIfMissing(productRepository, categories.get("RAM"),
                    "DDR4 16GB (2x8) 3200MHz", "Оперативная память", 1999.99);
            addProductIfMissing(productRepository, categories.get("RAM"),
                    "DDR5 32GB (2x16) 5600MHz", "Оперативная память", 4599.99);

            // Motherboard
            addProductIfMissing(productRepository, categories.get("Motherboard"),
                    "B550 ATX", "Материнская плата AM4", 3899.99);
            addProductIfMissing(productRepository, categories.get("Motherboard"),
                    "B760 mATX", "Материнская плата LGA1700", 4299.99);

            // Storage
            addProductIfMissing(productRepository, categories.get("Storage"),
                    "SSD NVMe 1TB", "PCIe 3.0", 2999.99);
            addProductIfMissing(productRepository, categories.get("Storage"),
                    "HDD 2TB", "7200 RPM", 2199.99);

            // PSU
            addProductIfMissing(productRepository, categories.get("PSU"),
                    "PSU 650W 80+ Bronze", "Блок питания", 2499.99);
            addProductIfMissing(productRepository, categories.get("PSU"),
                    "PSU 750W 80+ Gold", "Блок питания", 3599.99);

            // Case
            addProductIfMissing(productRepository, categories.get("Case"),
                    "ATX Case", "Корпус ATX", 1999.99);
            addProductIfMissing(productRepository, categories.get("Case"),
                    "mATX Case", "Компактный корпус", 1699.99);

            // Cooling
            addProductIfMissing(productRepository, categories.get("Cooling"),
                    "Air Cooler", "Кулер башенный", 1299.99);
            addProductIfMissing(productRepository, categories.get("Cooling"),
                    "AIO 240mm", "Водяное охлаждение", 3299.99);

            // Monitor
            addProductIfMissing(productRepository, categories.get("Monitor"),
                    "24\" 1080p 144Hz", "Игровой монитор", 6999.99);

            // Keyboard
            addProductIfMissing(productRepository, categories.get("Keyboard"),
                    "Mechanical Keyboard", "Механическая клавиатура", 1999.99);

            // Mouse
            addProductIfMissing(productRepository, categories.get("Mouse"),
                    "Gaming Mouse", "Игровая мышь", 999.99);

            System.out.println(">>> DataSeeder: categories/products ensured");
        };
    }

    private Category getOrCreateCategory(CategoryRepository repo, String name) {
        // лучше сделать поиск по имени, но у тебя пока нет метода -> обходимся через findAll
        return repo.findAll().stream()
                .filter(c -> c.getName() != null && c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> repo.save(new Category(name)));
    }

    private void addProductIfMissing(ProductRepository productRepo,
                                     Category category,
                                     String name,
                                     String description,
                                     double price) {

        boolean exists = productRepo.findAll().stream()
                .anyMatch(p -> p.getName() != null && p.getName().equalsIgnoreCase(name));

        if (exists) return;

        Product p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(price);
        p.setCategory(category);

        productRepo.save(p);
    }
}
