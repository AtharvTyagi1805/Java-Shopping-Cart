package model;

import java.util.*;

public class ShoppingCart {
    private Map<String, CartItem> items = new LinkedHashMap<>();

    public void addProduct(Product p) {
        CartItem item = items.get(p.getId());
        if (item == null) {
            items.put(p.getId(), new CartItem(p));
        } else {
            item.setQuantity(item.getQuantity() + 1);
        }
    }
    public void removeProduct(String productId) {
        items.remove(productId);
    }
    public void updateQuantity(String productId, int qty) {
        CartItem item = items.get(productId);
        if (item != null) {
            if (qty <= 0) items.remove(productId);
            else item.setQuantity(qty);
        }
    }
    public Collection<CartItem> getItems() {
        return items.values();
    }
    public double getGrandTotal() {
        return items.values().stream().mapToDouble(CartItem::getTotalPrice).sum();
    }
    public void clear() {
        items.clear();
    }
}
