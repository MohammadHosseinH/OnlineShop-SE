package org.example.service.dto;

import java.math.BigDecimal;
import java.util.List;

/** Raw product input of the manager. The stock quantity is only used when creating a product. */
public record ProductRequest(String name, String description, BigDecimal price, String brand,
                             List<String> imageUrls, int stockQuantity, String categoryId) {
}
