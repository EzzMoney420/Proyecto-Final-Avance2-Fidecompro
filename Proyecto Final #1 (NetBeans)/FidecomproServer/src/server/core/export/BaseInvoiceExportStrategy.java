package server.core.export;

import common.model.Invoice;
import common.model.InvoiceLine;

public abstract class BaseInvoiceExportStrategy implements InvoiceExportStrategy {

    protected String buildHeader(Invoice inv) {
        return "Fidecompro - Factura\n"
                + "Numero: " + inv.getNumber() + "\n"
                + "Cliente: " + inv.getClient().getName() + " - " + inv.getClient().getIdentification() + "\n"
                + "Atendido por: " + inv.getCreatedBy().getFullName() + "\n"
                + "Metodo pago: " + inv.getPaymentMethod() + "\n"
                + "----------------------------------------------\n";
    }

    protected String buildLines(Invoice inv) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-10s %-18s %5s %10s %10s\n", "COD", "PRODUCTO", "CANT", "P.UNIT", "TOTAL"));
        sb.append("----------------------------------------------\n");
        for (InvoiceLine line : inv.getLines()) {
            sb.append(String.format("%-10s %-18s %5d %10.2f %10.2f\n",
                    line.getProductCode(),
                    cut(line.getProductName(), 18),
                    line.getQty(),
                    line.getUnitPrice(),
                    line.lineTotal()));
        }
        sb.append("----------------------------------------------\n");
        return sb.toString();
    }

    protected String buildTotals(Invoice inv) {
        return String.format("Subtotal: %.2f\n", inv.subtotal())
                + String.format("Impuestos: %.2f\n", inv.taxTotal())
                + String.format("TOTAL: %.2f\n", inv.total());
    }

    protected String cut(String s, int n) {
        if (s == null) return "";
        return s.length() <= n ? s : s.substring(0, n);
    }
}
