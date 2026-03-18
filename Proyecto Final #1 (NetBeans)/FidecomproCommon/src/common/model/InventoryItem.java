package common.model;

import java.io.Serializable;

public class InventoryItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String productCode;
    private int stock;
    private int minStock;

    public InventoryItem(String productCode, int stock, int minStock) {
        this.productCode = productCode;
        this.stock = stock;
        this.minStock = minStock;
    }

    public String getProductCode() { return productCode; }
    public int getStock() { return stock; }
    public int getMinStock() { return minStock; }

    public void setMinStock(int minStock) { this.minStock = minStock; }

    public void add(int qty) { stock += qty; }

    public boolean remove(int qty) {
        if (qty <= 0) return false;
        if (stock < qty) return false;
        stock -= qty;
        return true;
    }

    public boolean needsReorder() { return stock <= minStock; }
}
