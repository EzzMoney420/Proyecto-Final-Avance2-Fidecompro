package client.ui;

import client.net.ServerConnection;
import common.model.InventoryItem;
import common.net.Request;
import common.net.Response;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class InventoryFrame extends JFrame {
    private final ServerConnection conn;

    public InventoryFrame(ServerConnection conn) {
        this.conn = conn;
        setTitle("Inventario");
        setSize(500, 260);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JTextField code = new JTextField();
        JTextField add = new JTextField("0");
        JTextField remove = new JTextField("0");
        JTextField minStock = new JTextField("5");

        JButton bCheck = new JButton("Ver Stock");
        JButton bApply = new JButton("Aplicar Ajuste");

        JLabel lbl = new JLabel("Stock actual: -");

        bCheck.addActionListener(e -> {
            try {
                Map<String, Object> p = new HashMap<>();
                p.put("code", code.getText().trim());
                Response r = conn.send(new Request("INV_GET", p));
                if (!r.isOk()) throw new RuntimeException(r.getMessage());
                InventoryItem it = (InventoryItem) r.getData();
                lbl.setText("Stock actual: " + it.getStock() + " | Stock mínimo: " + it.getMinStock());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        bApply.addActionListener(e -> {
            try {
                Map<String, Object> p = new HashMap<>();
                p.put("code", code.getText().trim());
                p.put("add", Integer.parseInt(add.getText().trim()));
                p.put("remove", Integer.parseInt(remove.getText().trim()));
                p.put("minStock", Integer.parseInt(minStock.getText().trim()));

                Response r = conn.send(new Request("INV_ADJUST", p));
                if (!r.isOk()) throw new RuntimeException(r.getMessage());
                JOptionPane.showMessageDialog(this, r.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel p = new JPanel(new GridLayout(6,2,8,8));
        p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        p.add(new JLabel("Código producto:")); p.add(code);
        p.add(new JLabel("Aumentar (+):")); p.add(add);
        p.add(new JLabel("Disminuir (-):")); p.add(remove);
        p.add(new JLabel("Stock mínimo:")); p.add(minStock);
        p.add(bCheck); p.add(bApply);
        p.add(lbl); p.add(new JLabel(""));

        add(p);
    }
}
