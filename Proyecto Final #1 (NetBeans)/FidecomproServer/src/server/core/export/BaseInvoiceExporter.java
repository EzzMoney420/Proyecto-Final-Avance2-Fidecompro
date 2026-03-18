package server.core.export;

import common.model.Invoice;
import common.model.InvoiceLine;

public abstract class BaseInvoiceExporter implements InvoiceExporter {

    protected String header(Invoice inv) {
        return "Fidecompro - Factura\n"
                + "Numero: " + inv.getNumber() + "\n"
                + "Cliente: " + inv.getClient().getName() + "\n"
                + "----------------------------------\n";
    }

    protected String lines(Invoice inv) {
        StringBuilder sb = new StringBuilder();
        for (InvoiceLine l : inv.getLines()) {
            sb.append(l.getProductCode()).append(" | ")
              .append(l.getProductName()).append(" | ")
              .append(l.getQty()).append(" | ")
              .append(l.lineTotal()).append("\n");
        }
        sb.append("----------------------------------\n");
        return sb.toString();
    }

    protected String totals(Invoice inv) {
        return "Subtotal: " + inv.subtotal() + "\n"
             + "Impuestos: " + inv.taxTotal() + "\n"
             + "TOTAL: " + inv.total() + "\n";
    }
}