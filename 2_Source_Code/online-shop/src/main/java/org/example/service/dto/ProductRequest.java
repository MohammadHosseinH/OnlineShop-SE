package org.example.service.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Raw product input of the manager, shared by "create" and "edit".
 * The initial stock is passed separately on creation, because editing never changes stock.
 */
public record ProductRequest(String name, String description, BigDecimal price, String brand,
                             List<String> imageUrls, String categoryId) {
}
