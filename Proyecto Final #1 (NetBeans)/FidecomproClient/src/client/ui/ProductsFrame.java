package client.ui;

import client.net.ServerConnection;
import common.model.Category;
import common.model.Product;
import common.net.Request;
import common.net.Response;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductsFrame extends JFrame {
    private final ServerConnection conn;
    private DefaultTableModel modelCats;
    private DefaultTableModel modelProds;

    public ProductsFrame(ServerConnection conn) {
        this.conn = conn;
        setTitle("Categorías y Productos");
        setSize(900, 500);
        setLocationRelativeTo(null);
        buildUI();
        reloadAll();
    }

    private void buildUI() {
        modelCats = new DefaultTableModel(new Object[]{"ID", "Nombre", "Descripción", "Activo"}, 0);
        modelProds = new DefaultTableModel(new Object[]{"ID", "Código", "Nombre", "Categoría", "Precio", "Imp(%)", "Activo"}, 0);

        JTable tCats = new JTable(modelCats);
        JTable tProds = new JTable(modelProds);

        JButton bAddCat = new JButton("Nueva Categoría");
        JButton bAddProd = new JButton("Nuevo Producto");
        JButton bReload = new JButton("Refrescar");

        bAddCat.addActionListener(e -> addCategoryDialog());
        bAddProd.addActionListener(e -> addProductDialog());
        bReload.addActionListener(e -> reloadAll());

        JPanel top = new JPanel();
        top.add(bAddCat);
        top.add(bAddProd);
        top.add(bReload);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tCats), new JScrollPane(tProds));
        split.setResizeWeight(0.35);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    private void reloadAll() {
        loadCategories();
        loadProducts();
    }

    private void loadCategories() {
        try {
            Response r = conn.send(new Request("CATEGORY_LIST", null));
            if (!r.isOk()) throw new RuntimeException(r.getMessage());
            List<Category> list = (List<Category>) r.getData();

            modelCats.setRowCount(0);
            for (Category c : list) {
                modelCats.addRow(new Object[]{c.getId(), c.getName(), c.getDescription(), c.isActive()});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadProducts() {
        try {
            Response r = conn.send(new Request("PRODUCT_LIST", null));
            if (!r.isOk()) throw new RuntimeException(r.getMessage());
            List<Product> list = (List<Product>) r.getData();

            modelProds.setRowCount(0);
            for (Product p : list) {
                modelProds.addRow(new Object[]{p.getId(), p.getCode(), p.getName(), p.getCategory().getName(),
                        p.getUnitPrice(), p.getTaxPercent(), p.isActive()});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addCategoryDialog() {
        JTextField name = new JTextField();
        JTextField desc = new JTextField();

        int ok = JOptionPane.showConfirmDialog(this, new Object[]{"Nombre:", name, "Descripción:", desc},
                "Nueva Categoría", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            Map<String, Object> p = new HashMap<>();
            p.put("name", name.getText().trim());
            p.put("desc", desc.getText().trim());

            Response r = conn.send(new Request("CATEGORY_ADD", p));
            if (!r.isOk()) throw new RuntimeException(r.getMessage());
            JOptionPane.showMessageDialog(this, r.getMessage());
            reloadAll();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addProductDialog() {
        try {
            Response rCats = conn.send(new Request("CATEGORY_LIST", null));
            if (!rCats.isOk()) throw new RuntimeException(rCats.getMessage());
            List<Category> cats = (List<Category>) rCats.getData();

            JComboBox<Category> cb = new JComboBox<>(cats.toArray(new Category[0]));
            JTextField code = new JTextField();
            JTextField name = new JTextField();
            JTextField desc = new JTextField();
            JTextField price = new JTextField();
            JTextField tax = new JTextField("13");

            Object[] msg = {"Código:", code, "Nombre:", name, "Descripción:", desc,
                    "Categoría:", cb, "Precio:", price, "Impuesto(%):", tax};

            int ok = JOptionPane.showConfirmDialog(this, msg, "Nuevo Producto", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;

            Map<String, Object> p = new HashMap<>();
            p.put("code", code.getText().trim());
            p.put("name", name.getText().trim());
            p.put("desc", desc.getText().trim());
            Category c = (Category) cb.getSelectedItem();
            p.put("categoryId", c.getId());
            p.put("price", Double.parseDouble(price.getText().trim()));
            p.put("tax", Double.parseDouble(tax.getText().trim()));

            Response r = conn.send(new Request("PRODUCT_ADD", p));
            if (!r.isOk()) throw new RuntimeException(r.getMessage());
            JOptionPane.showMessageDialog(this, r.getMessage());
            reloadAll();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
