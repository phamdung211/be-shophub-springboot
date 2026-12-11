package com.shophub.model;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Thực thể Sản phẩm của ShopHub (ánh xạ từ product.model.ts và kế thừa BaseEntity).
 */
public class Product extends BaseEntity {

    public static final double MAX_DISCOUNT_PERCENT = 100.0;
    public static final double MAX_RATING = 5.0;

    private String title;
    private String description;
    private BigDecimal price = BigDecimal.ZERO;
    private double discountPercentage;
    private double rating;
    private int stock;
    private String brand;
    private String category;
    private String thumbnail;
    private String[] images;

    public Product() {
        super();
        this.images = new String[0];
    }

    public Product(Long id, String title, long price, double discountPercentage, int stock, String category) {
        this(id, title, "", price, discountPercentage, 0.0, stock, "", category, "", new String[0]);
    }

    public Product(Long id, String title, long price, int stock, String category) {
        this(id, title, price, 0.0, stock, category);
    }

    public Product(Long id, String title, String description, long price, double discountPercentage,
                   double rating, int stock, String brand, String category, String thumbnail, String[] images) {
        super(id);
        setTitle(title);
        setDescription(description);
        setPrice(price);
        setDiscountPercentage(discountPercentage);
        setRating(rating);
        setStock(stock);
        this.brand = brand;
        setCategory(category);
        this.thumbnail = thumbnail;
        setImages(images);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống.");
        }
        this.title = title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public long getPrice() {
        return price.longValue();
    }

    public void setPrice(long price) {
        setExactPrice(BigDecimal.valueOf(price));
    }

    public BigDecimal getExactPrice() {
        return price;
    }

    public void setExactPrice(BigDecimal price) {
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Giá sản phẩm không được âm: " + price);
        }
        this.price = price;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > MAX_DISCOUNT_PERCENT) {
            throw new IllegalArgumentException("Phần trăm giảm giá phải từ 0 đến 100.");
        }
        this.discountPercentage = discountPercentage;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating < 0 || rating > MAX_RATING) {
            throw new IllegalArgumentException("Điểm đánh giá phải từ 0.0 đến 5.0.");
        }
        this.rating = rating;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không được âm: " + stock);
        }
        this.stock = stock;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Danh mục sản phẩm không được để trống.");
        }
        this.category = category.trim();
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String[] getImages() {
        return Arrays.copyOf(images, images.length);
    }

    public void setImages(String[] images) {
        this.images = images != null ? Arrays.copyOf(images, images.length) : new String[0];
    }

    /**
     * Tính đơn giá thực tế sau khi trừ phần trăm khuyến mãi.
     */
    public long getDiscountedPrice() {
        return Math.round(getPrice() * (1.0 - discountPercentage / 100.0));
    }

    public boolean isInStock() {
        return stock > 0;
    }

    /**
     * Giảm tồn kho an toàn khi khách đặt hàng (Encapsulation).
     */
    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng xuất kho phải lớn hơn 0.");
        }
        if (quantity > stock) {
            throw new IllegalStateException(
                    "Sản phẩm '" + title + "' không đủ tồn kho (còn " + stock + ", yêu cầu " + quantity + ").");
        }
        this.stock -= quantity;
    }

    /**
     * Nhập bổ sung tồn kho.
     */
    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng nhập kho phải lớn hơn 0.");
        }
        this.stock += quantity;
    }

    @Override
    public String getSummary() {
        return String.format("[Product #%d] %s | Giá gốc: %d đ | Sau giảm (%.1f%%): %d đ | Kho: %d",
                getId(), title, price, discountPercentage, getDiscountedPrice(), stock);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return getId() != null && java.util.Objects.equals(getId(), product.getId());
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(getId());
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + getId() +
                ", title='" + title + '\'' +
                ", price=" + price +
                ", discountPercentage=" + discountPercentage +
                ", stock=" + stock +
                ", category='" + category + '\'' +
                '}';
    }
}
