package org.example.model;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable descriptive data of a product (the "Product Data" of the domain stories).
 */
public final class ProductDetails {

    private final String name;
    private final String description;
    private final Money price;
    private final String brand;
    private final List<String> imageUrls;

    public ProductDetails(String name, String description, Money price,
                          String brand, List<String> imageUrls) {
        this.name = Validations.requireNotBlank(name, "product name");
        this.description = description == null ? "" : description.trim();
        this.price = Validations.requireNonNull(price, "price");
        this.brand = brand == null ? "" : brand.trim();
        this.imageUrls = imageUrls == null ? List.of() : List.copyOf(imageUrls);
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Money getPrice() {
        return price;
    }

    public String getBrand() {
        return brand;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    /** Case-insensitive search in name, description and brand. */
    public boolean containsKeyword(String keyword) {
        String needle = keyword.toLowerCase(Locale.ROOT);
        return name.toLowerCase(Locale.ROOT).contains(needle)
                || description.toLowerCase(Locale.ROOT).contains(needle)
                || brand.toLowerCase(Locale.ROOT).contains(needle);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ProductDetails that)) {
            return false;
        }
        return name.equals(that.name) && description.equals(that.description)
                && price.equals(that.price) && brand.equals(that.brand)
                && imageUrls.equals(that.imageUrls);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, price, brand, imageUrls);
    }
}
