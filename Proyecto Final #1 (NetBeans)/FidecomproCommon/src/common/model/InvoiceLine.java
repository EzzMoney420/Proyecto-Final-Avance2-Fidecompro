package common.model;

import java.io.Serializable;

public class InvoiceLine implements Serializable {
    private static final long serialVersionUID = 1L;

    private String productCode;
    private String productName;
    private int qty;
    private double unitPrice;
    private double taxPercent;

    public InvoiceLine(String productCode, String productName, int qty, double unitPrice, double taxPercent) {
        this.productCode = productCode;
        this.productName = productName;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.taxPercent = taxPercent;
    }

    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public int getQty() { return qty; }
    public double getUnitPrice() { return unitPrice; }
    public double getTaxPercent() { return taxPercent; }

    public double lineSubtotal() { return unitPrice * qty; }
    public double lineTax() { return lineSubtotal() * (taxPercent / 100.0); }
    public double lineTotal() { return lineSubtotal() + lineTax(); }
}
