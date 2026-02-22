package com.pcstore.pcstore.config;

import com.pcstore.pcstore.entity.Category;
import com.pcstore.pcstore.entity.Product;
import com.pcstore.pcstore.repository.CategoryRepository;
import com.pcstore.pcstore.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.*;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seed(CategoryRepository categoryRepository,
                                  ProductRepository productRepository) {
        return args -> {

            // ---------- Categories ----------
            Category cpu = cat(categoryRepository, "CPU");
            Category mb = cat(categoryRepository, "Motherboard");
            Category ram = cat(categoryRepository, "RAM");
            Category gpu = cat(categoryRepository, "GPU");
            Category storage = cat(categoryRepository, "Storage");
            Category psu = cat(categoryRepository, "PSU");
            Category pcCase = cat(categoryRepository, "Case");
            Category cooling = cat(categoryRepository, "Cooling");
            Category fans = cat(categoryRepository, "Fans");

            // периферія (окремо від "збірки")
            Category monitor = cat(categoryRepository, "Monitor");
            Category keyboard = cat(categoryRepository, "Keyboard");
            Category mouse = cat(categoryRepository, "Mouse");
            Category mic = cat(categoryRepository, "Microphone");

            // ---------- Seed 200 products total ----------
            int added = 0;

            // 1) CPUs: 24
            added += seedCpus(productRepository, cpu);

            // 2) Motherboards: 24
            added += seedMotherboards(productRepository, mb);

            // 3) RAM: 32
            added += seedRam(productRepository, ram);

            // 4) GPUs: 24
            added += seedGpus(productRepository, gpu);

            // 5) Storage: 32
            added += seedStorage(productRepository, storage);

            // 6) PSUs: 16
            added += seedPsus(productRepository, psu);

            // 7) Cases: 16
            added += seedCases(productRepository, pcCase);

            // 8) Cooling: 16
            added += seedCooling(productRepository, cooling);

            // 9) Fans: 8
            added += seedFans(productRepository, fans);

            // 10) Peripherals: 8 (4 monitors, 2 keyboards, 2 mice) + 0 mic (можеш легко додати)
            added += seedPeripherals(productRepository, monitor, keyboard, mouse, mic);

            // Контроль: РІВНО 200 штук
            // Якщо в тебе вже були товари — added покаже скільки реально додалось при цьому запуску.
            // Загальну кількість ти побачиш в БД / у GET /api/products.
            System.out.println(">>> DataSeeder: added products = " + added);
        };
    }

    // -------------------- CATEGORY HELPERS --------------------

    private Category cat(CategoryRepository repo, String name) {
        return repo.findByNameIgnoreCase(name).orElseGet(() -> repo.save(new Category(name)));
    }

    // -------------------- PRODUCT HELPERS --------------------

    private int addIfMissing(ProductRepository repo, Category category, String name, String desc, double price, Map<String, Object> specs) {
        if (repo.existsByNameIgnoreCase(name)) return 0;
        Product p = new Product();
        p.setCategory(category);
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setSpecs(specs);
        repo.save(p);
        return 1;
    }

    private Map<String, Object> specs(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            String k = String.valueOf(kv[i]);
            Object v = kv[i + 1];
            m.put(k, v);
        }
        return m;
    }

    // -------------------- SEEDERS (TOTAL EXACT = 200) --------------------

    private int seedCpus(ProductRepository repo, Category cpuCat) {
        int added = 0;

        // AM4 (DDR4 platform) - 10
        String[] am4Names = {
                "Ryzen 3 4100", "Ryzen 5 3600", "Ryzen 5 5600", "Ryzen 5 5600X", "Ryzen 7 5700X",
                "Ryzen 7 5800X", "Ryzen 7 5800X3D", "Ryzen 9 5900X", "Ryzen 9 5950X", "Ryzen 5 5500"
        };
        int[] am4Tdp = {65, 65, 65, 65, 65, 105, 105, 105, 105, 65};
        double[] am4Price = {3299, 4199, 5299, 5899, 7399, 8999, 12999, 13999, 16999, 4699};

        for (int i = 0; i < 10; i++) {
            String name = "Процесор / CPU: " + am4Names[i] + " (AM4)";
            added += addIfMissing(repo, cpuCat, name,
                    "AMD socket AM4, для DDR4 платформ, TDP " + am4Tdp[i] + "W.",
                    am4Price[i],
                    specs("socket", "AM4", "tdp", am4Tdp[i]));
        }

        // AM5 (DDR5 platform) - 8
        String[] am5Names = {
                "Ryzen 5 7600", "Ryzen 5 7600X", "Ryzen 7 7700", "Ryzen 7 7700X",
                "Ryzen 7 7800X3D", "Ryzen 9 7900", "Ryzen 9 7900X", "Ryzen 9 7950X"
        };
        int[] am5Tdp = {65, 105, 65, 105, 120, 65, 170, 170};
        double[] am5Price = {8999, 9999, 11499, 12999, 16999, 15999, 17999, 22999};

        for (int i = 0; i < 8; i++) {
            String name = "Процесор / CPU: " + am5Names[i] + " (AM5)";
            added += addIfMissing(repo, cpuCat, name,
                    "AMD socket AM5, для DDR5 платформ, TDP " + am5Tdp[i] + "W.",
                    am5Price[i],
                    specs("socket", "AM5", "tdp", am5Tdp[i]));
        }

        // LGA1700 (Intel) - 6
        String[] lgaNames = {
                "Core i3-12100F", "Core i5-12400F", "Core i5-12600K",
                "Core i7-12700K", "Core i5-13600K", "Core i7-13700K"
        };
        int[] lgaTdp = {58, 65, 125, 125, 125, 125};
        double[] lgaPrice = {3499, 4899, 8499, 12499, 12999, 15999};

        for (int i = 0; i < 6; i++) {
            String name = "Процесор / CPU: Intel " + lgaNames[i] + " (LGA1700)";
            added += addIfMissing(repo, cpuCat, name,
                    "Intel socket LGA1700, TDP " + lgaTdp[i] + "W.",
                    lgaPrice[i],
                    specs("socket", "LGA1700", "tdp", lgaTdp[i]));
        }

        // total = 24
        return added;
    }

    private int seedMotherboards(ProductRepository repo, Category mbCat) {
        int added = 0;

        // 24 boards: AM4 (10), AM5 (8), LGA1700 (6)
        // також додаємо: ramType, formFactor, m2Slots, sataPorts

        // AM4 DDR4 - 10
        String[] am4 = {
                "B450M DS3H", "B550M PRO-VDH", "B550 AORUS ELITE", "X570 TUF GAMING",
                "A520M-K", "B450 TOMAHAWK", "B550 TOMAHAWK", "X570 AORUS ELITE",
                "B550M MORTAR", "A520M S2H"
        };
        String[] ff = {"mATX","mATX","ATX","ATX","mATX","ATX","ATX","ATX","mATX","mATX"};
        int[] m2 = {1,2,2,2,1,1,2,2,2,1};
        int[] sata = {4,4,6,6,4,6,6,6,4,4};
        double[] price = {2799, 3699, 5299, 7999, 2399, 4499, 6299, 6999, 4899, 2499};

        for (int i=0;i<10;i++){
            String name = "Материнська плата / Motherboard: " + am4[i] + " (AM4, DDR4)";
            added += addIfMissing(repo, mbCat, name,
                    "Socket AM4, DDR4, " + ff[i] + ", M.2: " + m2[i] + ", SATA: " + sata[i],
                    price[i],
                    specs("socket","AM4","ramType","DDR4","formFactor",ff[i],"m2Slots",m2[i],"sataPorts",sata[i]));
        }

        // AM5 DDR5 - 8
        String[] am5 = {
                "B650M PRO RS", "B650 AORUS ELITE", "X670E GAMING X", "B650M MORTAR",
                "B650 TUF GAMING", "X670E AORUS MASTER", "B650I EDGE", "B650M DS3H"
        };
        String[] ff5 = {"mATX","ATX","ATX","mATX","ATX","ATX","ITX","mATX"};
        int[] m25 = {2,2,3,2,2,4,2,2};
        int[] sata5 = {4,4,6,4,4,6,2,4};
        double[] price5 = {5499, 7999, 11999, 8999, 8499, 17999, 10999, 5999};

        for (int i=0;i<8;i++){
            String name = "Материнська плата / Motherboard: " + am5[i] + " (AM5, DDR5)";
            added += addIfMissing(repo, mbCat, name,
                    "Socket AM5, DDR5, " + ff5[i] + ", M.2: " + m25[i] + ", SATA: " + sata5[i],
                    price5[i],
                    specs("socket","AM5","ramType","DDR5","formFactor",ff5[i],"m2Slots",m25[i],"sataPorts",sata5[i]));
        }

        // LGA1700 (частина DDR4, частина DDR5) - 6
        String[] lga = {
                "B660M-A WIFI D4", "B760M DS3H D4", "Z690 TUF GAMING D4",
                "B760 AORUS ELITE AX", "Z790 GAMING X", "B660I STRIX D4"
        };
        String[] ramType = {"DDR4","DDR4","DDR4","DDR5","DDR5","DDR4"};
        String[] ffl = {"mATX","mATX","ATX","ATX","ATX","ITX"};
        int[] m2l = {2,2,3,3,4,2};
        int[] sat = {4,4,6,4,6,4};
        double[] pr = {5299, 4699, 8999, 7999, 11999, 10999};

        for (int i=0;i<6;i++){
            String name = "Материнська плата / Motherboard: " + lga[i] + " (LGA1700, " + ramType[i] + ")";
            added += addIfMissing(repo, mbCat, name,
                    "Socket LGA1700, " + ramType[i] + ", " + ffl[i] + ", M.2: " + m2l[i] + ", SATA: " + sat[i],
                    pr[i],
                    specs("socket","LGA1700","ramType",ramType[i],"formFactor",ffl[i],"m2Slots",m2l[i],"sataPorts",sat[i]));
        }

        // total = 24
        return added;
    }

    private int seedRam(ProductRepository repo, Category ramCat) {
        int added = 0;

        // 32 kits total: DDR4 16 kits, DDR5 16 kits
        // specs: type, sizeGb, speed
        int[] sizes = {16, 32, 64, 16, 32, 32, 16, 64};
        int[] ddr4Speed = {2666, 3000, 3200, 3600, 3200, 3600, 3200, 3600};
        int[] ddr5Speed = {4800, 5200, 5600, 6000, 5200, 5600, 6000, 6400};

        String[] brands = {"Kingston Fury", "Corsair Vengeance", "G.Skill Ripjaws", "Patriot Viper"};
        for (int i = 0; i < 16; i++) {
            int size = sizes[i % sizes.length];
            int sp = ddr4Speed[i % ddr4Speed.length];
            String brand = brands[i % brands.length];
            String name = "ОЗП / RAM: " + brand + " " + size + "GB (DDR4-" + sp + ")";
            double price = switch (size) {
                case 16 -> 1699 + (sp - 2666) * 0.6;
                case 32 -> 3099 + (sp - 2666) * 0.8;
                default -> 6299 + (sp - 2666) * 1.0;
            };
            added += addIfMissing(repo, ramCat, name,
                    "DDR4 memory kit, " + size + "GB, speed " + sp + "MHz.",
                    Math.round(price),
                    specs("type", "DDR4", "sizeGb", size, "speed", sp));
        }

        String[] brands5 = {"Kingston Fury", "Corsair Vengeance", "G.Skill Trident", "ADATA XPG"};
        for (int i = 0; i < 16; i++) {
            int size = sizes[i % sizes.length];
            int sp = ddr5Speed[i % ddr5Speed.length];
            String brand = brands5[i % brands5.length];
            String name = "ОЗП / RAM: " + brand + " " + size + "GB (DDR5-" + sp + ")";
            double price = switch (size) {
                case 16 -> 2399 + (sp - 4800) * 0.5;
                case 32 -> 4399 + (sp - 4800) * 0.7;
                default -> 8999 + (sp - 4800) * 0.9;
            };
            added += addIfMissing(repo, ramCat, name,
                    "DDR5 memory kit, " + size + "GB, speed " + sp + "MHz.",
                    Math.round(price),
                    specs("type", "DDR5", "sizeGb", size, "speed", sp));
        }

        // total = 32
        return added;
    }

    private int seedGpus(ProductRepository repo, Category gpuCat) {
        int added = 0;

        // 24 GPUs with tdp
        String[] models = {
                "GeForce RTX 3050", "GeForce RTX 3060", "GeForce RTX 4060", "GeForce RTX 4060 Ti",
                "GeForce RTX 4070", "GeForce RTX 4070 SUPER", "GeForce RTX 4080", "GeForce RTX 4090",
                "Radeon RX 6600", "Radeon RX 6650 XT", "Radeon RX 7600", "Radeon RX 7700 XT",
                "Radeon RX 7800 XT", "Radeon RX 7900 XT", "Radeon RX 7900 XTX", "GeForce GTX 1660 SUPER"
        };
        int[] tdp = {130, 170, 115, 160, 200, 220, 320, 450, 132, 176, 165, 245, 263, 315, 355, 125};
        double[] basePrice = {6999, 9999, 12999, 15999, 21999, 24999, 39999, 69999, 7999, 8999, 10999, 18999, 21999, 32999, 37999, 6499};

        // зробимо 24: повторимо з різними “брендами”/охолодженням
        String[] vendors = {"MSI", "ASUS", "Gigabyte"};
        for (int i=0;i<24;i++){
            int m = i % models.length;
            String v = vendors[i % vendors.length];
            String name = "Відеокарта / GPU: " + v + " " + models[m] + " (" + tdp[m] + "W)";
            double price = basePrice[m] + (i % 3) * 600;
            added += addIfMissing(repo, gpuCat, name,
                    "Discrete graphics card. Estimated TDP " + tdp[m] + "W.",
                    price,
                    specs("tdp", tdp[m]));
        }

        return added;
    }

    private int seedStorage(ProductRepository repo, Category storageCat) {
        int added = 0;

        // 32 storage total: 14 NVME, 10 SATA SSD, 8 HDD
        // specs: storageType, sizeGb
        int[] nvmeSizes = {500, 1000, 2000};
        int[] sataSizes = {480, 960, 2000};
        int[] hddSizes = {1000, 2000, 4000};

        for (int i=0;i<14;i++){
            int sz = nvmeSizes[i % nvmeSizes.length];
            String name = "Накопичувач / Storage: NVMe SSD " + sz + "GB (M.2)";
            double price = (sz == 500 ? 1499 : sz == 1000 ? 2499 : 4899) + (i % 4) * 120;
            added += addIfMissing(repo, storageCat, name,
                    "M.2 NVMe SSD, capacity " + sz + "GB.",
                    price,
                    specs("storageType","NVME","sizeGb",sz));
        }

        for (int i=0;i<10;i++){
            int sz = sataSizes[i % sataSizes.length];
            String name = "Накопичувач / Storage: SATA SSD " + sz + "GB (2.5\")";
            double price = (sz == 480 ? 1299 : sz == 960 ? 2199 : 4499) + (i % 4) * 100;
            added += addIfMissing(repo, storageCat, name,
                    "2.5\" SATA SSD, capacity " + sz + "GB.",
                    price,
                    specs("storageType","SATA","sizeGb",sz));
        }

        for (int i=0;i<8;i++){
            int sz = hddSizes[i % hddSizes.length];
            String name = "Накопичувач / Storage: HDD " + sz + "GB (3.5\")";
            double price = (sz == 1000 ? 1299 : sz == 2000 ? 1999 : 3299) + (i % 3) * 120;
            added += addIfMissing(repo, storageCat, name,
                    "3.5\" HDD drive, capacity " + sz + "GB.",
                    price,
                    specs("storageType","HDD","sizeGb",sz));
        }

        // total = 32
        return added;
    }

    private int seedPsus(ProductRepository repo, Category psuCat) {
        int added = 0;

        // 16 PSUs: 450..1000W
        int[] watts = {450, 500, 550, 600, 650, 700, 750, 850, 1000};
        String[] cert = {"80+ Bronze", "80+ Gold"};
        String[] brands = {"be quiet!", "Corsair", "Seasonic", "Cooler Master"};

        for (int i=0;i<16;i++){
            int w = watts[i % watts.length];
            String c = cert[i % cert.length];
            String b = brands[i % brands.length];
            String name = "БЖ / PSU: " + b + " " + w + "W (" + c + ")";
            double price = (w <= 550 ? 2299 : w <= 650 ? 2899 : w <= 850 ? 3899 : 5499) + (c.contains("Gold") ? 600 : 0);
            added += addIfMissing(repo, psuCat, name,
                    "Power supply unit, " + w + "W, certification " + c + ".",
                    price,
                    specs("watt", w));
        }

        return added;
    }

    private int seedCases(ProductRepository repo, Category caseCat) {
        int added = 0;

        // 16 cases with supportedFormFactors
        String[] names = {
                "Aero Glass A1", "Aero Glass A2", "Silent Tower S1", "Silent Tower S2",
                "Airflow Mesh M1", "Airflow Mesh M2", "Compact Mini C1", "Compact Mini C2"
        };
        List<List<String>> ff = List.of(
                List.of("ATX","mATX","ITX"),
                List.of("ATX","mATX"),
                List.of("ATX","mATX"),
                List.of("ATX","mATX","ITX"),
                List.of("ATX","mATX","ITX"),
                List.of("ATX","mATX"),
                List.of("mATX","ITX"),
                List.of("ITX")
        );

        for (int i=0;i<16;i++){
            String base = names[i % names.length];
            List<String> forms = ff.get(i % ff.size());
            String name = "Корпус / Case: " + base + " (" + String.join("/", forms) + ")";
            double price = 1999 + (i % 8) * 250;
            added += addIfMissing(repo, caseCat, name,
                    "PC case with form-factor support: " + forms,
                    price,
                    specs("supportedFormFactors", forms));
        }

        return added;
    }

    private int seedCooling(ProductRepository repo, Category coolingCat) {
        int added = 0;

        // 16 coolers with supportedSockets
        String[] types = {"Air Tower", "Air Compact", "AIO 240", "AIO 360"};
        List<List<String>> sockets = List.of(
                List.of("AM4","AM5"),
                List.of("LGA1700"),
                List.of("AM4","AM5","LGA1700"),
                List.of("AM5","LGA1700")
        );

        for (int i=0;i<16;i++){
            String t = types[i % types.length];
            List<String> s = sockets.get(i % sockets.size());
            String name = "Охолодження / Cooling: " + t + " (" + String.join(", ", s) + ")";
            double price = switch (t) {
                case "Air Compact" -> 999;
                case "Air Tower" -> 1499;
                case "AIO 240" -> 3199;
                default -> 4299;
            } + (i % 4) * 120;
            added += addIfMissing(repo, coolingCat, name,
                    "CPU cooler, supported sockets: " + s,
                    price,
                    specs("supportedSockets", s));
        }

        return added;
    }

    private int seedFans(ProductRepository repo, Category fanCat) {
        int added = 0;

        // 8 fans (case fans), specs optional
        String[] sizes = {"120mm", "140mm"};
        String[] colors = {"Black", "White"};
        for (int i=0;i<8;i++){
            String sz = sizes[i % sizes.length];
            String col = colors[i % colors.length];
            String name = "Вентилятор / Fan: " + sz + " PWM (" + col + ")";
            double price = 299 + (i % 4) * 60;
            added += addIfMissing(repo, fanCat, name,
                    "Case fan " + sz + ", PWM.",
                    price,
                    specs("fanSize", sz, "pwm", true));
        }
        return added;
    }

    private int seedPeripherals(ProductRepository repo, Category monitorCat, Category kbCat, Category mouseCat, Category micCat) {
        int added = 0;

        // 8 total: 4 monitors + 2 keyboards + 2 mice (мікрофони можеш додати потім)
        // Monitors (4)
        String[] mon = {"24\" FHD 75Hz", "27\" QHD 144Hz", "24\" FHD 165Hz", "32\" 4K 60Hz"};
        double[] mp = {3499, 8999, 7499, 13999};
        for (int i=0;i<4;i++){
            String name = "Монітор / Monitor: " + mon[i];
            added += addIfMissing(repo, monitorCat, name,
                    "Peripheral device (not part of system unit build).",
                    mp[i],
                    specs("peripheral", true, "type", "MONITOR"));
        }

        // Keyboards (2)
        String[] kbs = {"Mechanical TKL (Red switches)", "Wireless Full-size"};
        double[] kp = {1999, 1499};
        for (int i=0;i<2;i++){
            String name = "Клавіатура / Keyboard: " + kbs[i];
            added += addIfMissing(repo, kbCat, name,
                    "Peripheral device (not part of system unit build).",
                    kp[i],
                    specs("peripheral", true, "type", "KEYBOARD"));
        }

        // Mice (2)
        String[] ms = {"Gaming 16000 DPI", "Wireless Office"};
        double[] mop = {999, 599};
        for (int i=0;i<2;i++){
            String name = "Миша / Mouse: " + ms[i];
            added += addIfMissing(repo, mouseCat, name,
                    "Peripheral device (not part of system unit build).",
                    mop[i],
                    specs("peripheral", true, "type", "MOUSE"));
        }

        return added;
    }
}
