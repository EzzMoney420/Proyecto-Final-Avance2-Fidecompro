package client.ui;

import client.net.ServerConnection;
import common.model.*;
import common.net.Request;
import common.net.Response;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InvoiceFrame extends JFrame {
    private final ServerConnection conn;
    private Invoice current;

    public InvoiceFrame(ServerConnection conn) {
        this.conn = conn;
        setTitle("Facturación");
        setSize(600, 320);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JButton bCreate = new JButton("Crear factura");
        JButton bAddLine = new JButton("Agregar producto");
        JButton bEmit = new JButton("Emitir");
        JButton bExport = new JButton("Exportar TXT");

        JTextArea area = new JTextArea();
        area.setEditable(false);

        bCreate.addActionListener(e -> {
            try {
                Response rc = conn.send(new Request("CLIENT_LIST", null));
                if (!rc.isOk()) throw new RuntimeException(rc.getMessage());
                List<Client> clients = (List<Client>) rc.getData();
                Client selected = (Client) JOptionPane.showInputDialog(
                        this, "Seleccione cliente:", "Cliente",
                        JOptionPane.QUESTION_MESSAGE, null,
                        clients.toArray(), clients.isEmpty()? null : clients.get(0)
                );
                if (selected == null) return;

                Map<String, Object> p = new HashMap<>();
                p.put("clientId", selected.getId());
                p.put("user", Session.currentUser);

                Response r = conn.send(new Request("INVOICE_CREATE", p));
                if (!r.isOk()) throw new RuntimeException(r.getMessage());
                current = (Invoice) r.getData();
                area.setText(render(current));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        bAddLine.addActionListener(e -> {
            if (current == null) { JOptionPane.showMessageDialog(this, "Primero cree una factura."); return; }
            try {
                String code = JOptionPane.showInputDialog(this, "Código de producto:");
                if (code == null || code.trim().isEmpty()) return;
                String qtyS = JOptionPane.showInputDialog(this, "Cantidad:");
                int qty = Integer.parseInt(qtyS);

                Map<String, Object> p = new HashMap<>();
                p.put("invoice", current);
                p.put("code", code.trim());
                p.put("qty", qty);

                Response r = conn.send(new Request("INVOICE_ADD_LINE", p));
                if (!r.isOk()) throw new RuntimeException(r.getMessage());
                current = (Invoice) r.getData();
                area.setText(render(current));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        bEmit.addActionListener(e -> {
            if (current == null) { JOptionPane.showMessageDialog(this, "Primero cree una factura."); return; }
            try {
                PaymentMethod pm = (PaymentMethod) JOptionPane.showInputDialog(
                        this, "Método de pago:", "Pago",
                        JOptionPane.QUESTION_MESSAGE, null,
                        PaymentMethod.values(), PaymentMethod.EFECTIVO
                );
                if (pm == null) return;

                Map<String, Object> p = new HashMap<>();
                p.put("invoice", current);
                p.put("payment", pm);

                Response r = conn.send(new Request("INVOICE_EMIT", p));
                if (!r.isOk()) throw new RuntimeException(r.getMessage());
                current = (Invoice) r.getData();
                area.setText(render(current));
                JOptionPane.showMessageDialog(this, r.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        bExport.addActionListener(e -> {
            if (current == null) { JOptionPane.showMessageDialog(this, "No hay factura."); return; }
            try {
                String path = JOptionPane.showInputDialog(this, "Ruta destino (ej: facturas/" + current.getNumber() + ".txt)");
                if (path == null || path.trim().isEmpty()) return;

                Map<String, Object> p = new HashMap<>();
                p.put("invoice", current);
                p.put("path", path.trim());

                Response r = conn.send(new Request("INVOICE_EXPORT_TXT", p));
                if (!r.isOk()) throw new RuntimeException(r.getMessage());
                JOptionPane.showMessageDialog(this, r.getMessage() + "\nArchivo: " + path);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel top = new JPanel();
        top.add(bCreate);
        top.add(bAddLine);
        top.add(bEmit);
        top.add(bExport);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }

    private String render(Invoice inv) {
        StringBuilder sb = new StringBuilder();
        sb.append("Factura: ").append(inv.getNumber()).append("\n");
        sb.append("Cliente: ").append(inv.getClient()).append("\n");
        sb.append("Usuario: ").append(inv.getCreatedBy().getFullName()).append("\n\n");
        sb.append("DETALLES:\n");
        for (InvoiceLine l : inv.getLines()) {
            sb.append(l.getProductCode()).append(" | ")
              .append(l.getProductName()).append(" | x")
              .append(l.getQty()).append(" | total ")
              .append(String.format("%.2f", l.lineTotal())).append("\n");
        }
        sb.append("\nSubtotal: ").append(String.format("%.2f", inv.subtotal())).append("\n");
        sb.append("Impuestos: ").append(String.format("%.2f", inv.taxTotal())).append("\n");
        sb.append("TOTAL: ").append(String.format("%.2f", inv.total())).append("\n");
        return sb.toString();
    }
}
