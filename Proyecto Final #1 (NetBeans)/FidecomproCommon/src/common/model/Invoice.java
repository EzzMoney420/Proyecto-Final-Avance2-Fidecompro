package common.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String number;
    private Client client;
    private User createdBy;
    private LocalDateTime createdAt;
    private InvoiceStatus status;
    private PaymentMethod paymentMethod;
    private List<InvoiceLine> lines;

    public Invoice(int id, String number, Client client, User createdBy) {
        this.id = id;
        this.number = number;
        this.client = client;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.status = InvoiceStatus.EMITIDA;
        this.lines = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNumber() { return number; }
    public Client getClient() { return client; }
    public User getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public InvoiceStatus getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public List<InvoiceLine> getLines() { return lines; }

    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setStatus(InvoiceStatus status) { this.status = status; }

    public void addLine(InvoiceLine line) { lines.add(line); }

    public double subtotal() {
        return lines.stream().mapToDouble(InvoiceLine::lineSubtotal).sum();
    }
    public double taxTotal() {
        return lines.stream().mapToDouble(InvoiceLine::lineTax).sum();
    }
    public double total() {
        return subtotal() + taxTotal();
    }
}
