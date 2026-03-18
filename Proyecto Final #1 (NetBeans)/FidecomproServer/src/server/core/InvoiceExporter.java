package server.core;

import common.model.Invoice;
import common.model.InvoiceLine;

import java.io.File;
import java.io.FileWriter;
import java.time.format.DateTimeFormatter;

public class InvoiceExporter {

    public static File exportToTxt(Invoice inv, String path) {
        try {
            File f = new File(path);
            f.getParentFile().mkdirs();

            try (FileWriter w = new FileWriter(f)) {
                w.write("Fidecompro - Factura\n");
                w.write("Numero: " + inv.getNumber() + "\n");
                w.write("Fecha: " + inv.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n");
                w.write("Cliente: " + inv.getClient().getName() + " - " + inv.getClient().getIdentification() + "\n");
                w.write("Atendido por: " + inv.getCreatedBy().getFullName() + "\n");
                w.write("Metodo pago: " + inv.getPaymentMethod() + "\n");
                w.write("--------------------------------------------------\n");
                w.write(String.format("%-10s %-18s %5s %10s %10s\n", "COD", "PRODUCTO", "CANT", "P.UNIT", "TOTAL"));
                w.write("--------------------------------------------------\n");

                for (InvoiceLine line : inv.getLines()) {
                    w.write(String.format("%-10s %-18s %5d %10.2f %10.2f\n",
                            line.getProductCode(),
                            cut(line.getProductName(), 18),
                            line.getQty(),
                            line.getUnitPrice(),
                            line.lineTotal()));
                }

                w.write("--------------------------------------------------\n");
                w.write(String.format("Subtotal: %.2f\n", inv.subtotal()));
                w.write(String.format("Impuestos: %.2f\n", inv.taxTotal()));
                w.write(String.format("TOTAL: %.2f\n", inv.total()));
            }
            return f;
        } catch (Exception e) {
            throw new RuntimeException("Error exportando factura: " + e.getMessage(), e);
        }
    }

    private static String cut(String s, int n) {
        if (s == null) return "";
        return s.length() <= n ? s : s.substring(0, n);
    }
}
