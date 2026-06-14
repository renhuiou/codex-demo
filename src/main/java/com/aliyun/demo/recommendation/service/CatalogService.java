package com.aliyun.demo.recommendation.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import com.aliyun.demo.recommendation.model.Product;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

    private final List<Product> products = List.of(
            new Product("SKU-1001", "Aurora Pro Noise Cancelling Headphones", "Aurora",
                    "electronics", Set.of("audio", "commute", "premium"), BigDecimal.valueOf(1299), 85,
                    0.93, 0.18, 0.62, Set.of("app", "web")),
            new Product("SKU-1002", "LiteFit Smart Watch", "LiteFit",
                    "electronics", Set.of("fitness", "wearable", "gift"), BigDecimal.valueOf(699), 130,
                    0.88, 0.16, 0.57, Set.of("app", "web")),
            new Product("SKU-2001", "CloudSoft Cotton Bedding Set", "CloudSoft",
                    "home", Set.of("sleep", "cotton", "comfort"), BigDecimal.valueOf(399), 240,
                    0.81, 0.21, 0.51, Set.of("app", "web")),
            new Product("SKU-2002", "Nordic Ceramic Dinnerware Pack", "Nordic Home",
                    "home", Set.of("kitchen", "minimal", "gift"), BigDecimal.valueOf(269), 160,
                    0.74, 0.19, 0.46, Set.of("web")),
            new Product("SKU-3001", "TrailRun Carbon Running Shoes", "TrailRun",
                    "sports", Set.of("running", "outdoor", "premium"), BigDecimal.valueOf(899), 73,
                    0.9, 0.15, 0.59, Set.of("app", "web")),
            new Product("SKU-3002", "Flex Yoga Training Mat", "Flex",
                    "sports", Set.of("fitness", "yoga", "entry"), BigDecimal.valueOf(129), 310,
                    0.79, 0.25, 0.42, Set.of("app", "web")),
            new Product("SKU-4001", "Daily Hydration Serum", "ClearLab",
                    "beauty", Set.of("skin-care", "daily", "hydration"), BigDecimal.valueOf(189), 195,
                    0.86, 0.22, 0.64, Set.of("app", "web")),
            new Product("SKU-4002", "Matte Long-Wear Lip Color", "Colorway",
                    "beauty", Set.of("makeup", "gift", "trend"), BigDecimal.valueOf(129), 0,
                    0.67, 0.17, 0.58, Set.of("app", "web")),
            new Product("SKU-5001", "BeanCraft Single Origin Coffee", "BeanCraft",
                    "grocery", Set.of("coffee", "morning", "subscription"), BigDecimal.valueOf(88), 420,
                    0.77, 0.28, 0.38, Set.of("app", "web")),
            new Product("SKU-5002", "Organic Mixed Nuts Gift Box", "GoodFarm",
                    "grocery", Set.of("snack", "healthy", "gift"), BigDecimal.valueOf(158), 155,
                    0.76, 0.23, 0.41, Set.of("app", "web")),
            new Product("SKU-6001", "UrbanShield Lightweight Jacket", "UrbanShield",
                    "fashion", Set.of("outdoor", "commute", "new-season"), BigDecimal.valueOf(499), 104,
                    0.83, 0.14, 0.55, Set.of("app", "web")),
            new Product("SKU-6002", "SoftStep Everyday Sneakers", "SoftStep",
                    "fashion", Set.of("comfort", "commute", "entry"), BigDecimal.valueOf(329), 210,
                    0.8, 0.18, 0.48, Set.of("app", "web"))
    );

    public List<Product> findAll() {
        return products;
    }
}
