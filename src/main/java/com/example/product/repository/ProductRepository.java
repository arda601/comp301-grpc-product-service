package com.example.product.repository;

import com.example.product.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductRepository {

    private final Map<Integer, Product> products = new LinkedHashMap<>();

    public ProductRepository() {
        addProduct(1, "Wireless Noise-Canceling Headphones",
                "Over-ear Bluetooth headphones with 30-hour battery life.",
                249.99, true, "Electronics", 4.7f);

        addProduct(2, "Mechanical Keyboard",
                "Compact 75% hot-swappable mechanical keyboard with RGB backlight.",
                119.50, true, "Electronics", 4.6f);

        addProduct(3, "Designing Data-Intensive Applications",
                "Comprehensive guide to reliable, scalable, and maintainable systems.",
                45.00, true, "Books", 4.9f);

        addProduct(4, "Clean Architecture",
                "A craftsman's guide to software structure and design.",
                38.90, false, "Books", 4.5f);

        addProduct(5, "Smart LED Desk Lamp",
                "Adjustable color temperature desk lamp with USB charging port.",
                54.99, true, "Home", 4.4f);

        addProduct(6, "Ceramic Pour-Over Coffee Set",
                "Handcrafted ceramic dripper and glass carafe for pour-over coffee.",
                42.00, true, "Home", 4.8f);

        addProduct(7, "Leather Laptop Sleeve 15-inch",
                "Slim protective sleeve made from full-grain leather.",
                65.00, true, "Accessories", 4.3f);

        addProduct(8, "Braided USB-C Fast Charging Cable",
                "2-meter durable braided cable supporting 100W power delivery.",
                19.99, false, "Accessories", 4.2f);
    }

    private void addProduct(int id, String name, String description,
                            double price, boolean available, String category, float rating) {
        Product product = Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
        products.put(id, product);
    }

    public Optional<Product> findById(int productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    public List<Product> findAvailable() {
        return products.values().stream()
                .filter(Product::getAvailable)
                .collect(Collectors.toList());
    }
}