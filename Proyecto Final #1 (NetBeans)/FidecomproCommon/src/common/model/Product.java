package common.model;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String code;
    private String name;
    private String description;
    private Category category;
    private double unitPrice;
    private double taxPercent;
    private boolean active;

    public Product(int id, String code, String name, String description, Category category, double unitPrice, double taxPercent) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.category = category;
        this.unitPrice = unitPrice;
        this.taxPercent = taxPercent;
        this.active = true;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public double getTaxPercent() { return taxPercent; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setCategory(Category category) { this.category = category; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public void setTaxPercent(double taxPercent) { this.taxPercent = taxPercent; }
    public void setActive(boolean active) { this.active = active; }

    public double priceWithTax() {
        return unitPrice * (1.0 + taxPercent / 100.0);
    }

    @Override
    public String toString() { return code + " - " + name; }
}
