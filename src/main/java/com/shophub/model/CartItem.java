package com.shophub.model;

/**
 * Một dòng sản phẩm trong giỏ hàng (áp dụng Composition HAS-A thay vì kế thừa Product).
 */
public class CartItem {

    private Product product;
    private int quantity;

    public CartItem(Product product) {
        this(product, 1);
    }

    public CartItem(Product product, int quantity) {
        setProduct(product);
        setQuantity(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Sản phẩm trong giỏ hàng không được null.");
        }
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng mua phải lớn hơn 0.");
        }
        this.quantity = quantity;
    }

    /**
     * Tính thành tiền của dòng sản phẩm theo đơn giá đã áp dụng giảm giá.
     */
    public long getSubtotal() {
        return product.getDiscountedPrice() * quantity;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "product='" + product.getTitle() + '\'' +
                ", unitPrice=" + product.getDiscountedPrice() +
                ", quantity=" + quantity +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}
