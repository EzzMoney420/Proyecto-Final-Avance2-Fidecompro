package client.ui;

import client.net.ServerConnection;
import common.model.Client;
import common.net.Request;
import common.net.Response;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientsFrame extends JFrame {
    private final ServerConnection conn;
    private DefaultTableModel model;

    public ClientsFrame(ServerConnection conn) {
        this.conn = conn;
        setTitle("Clientes");
        setSize(800, 420);
        setLocationRelativeTo(null);
        buildUI();
        loadClients();
    }

    private void buildUI() {
        model = new DefaultTableModel(new Object[]{"ID", "Nombre", "Identificación", "Tel", "Email", "Activo"}, 0);
        JTable table = new JTable(model);

        JButton bAdd = new JButton("Nuevo");
        JButton bRefresh = new JButton("Refrescar");

        bAdd.addActionListener(e -> addClientDialog());
        bRefresh.addActionListener(e -> loadClients());

        JPanel top = new JPanel();
        top.add(bAdd);
        top.add(bRefresh);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadClients() {
        try {
            Response r = conn.send(new Request("CLIENT_LIST", null));
            if (!r.isOk()) throw new RuntimeException(r.getMessage());
            List<Client> list = (List<Client>) r.getData();

            model.setRowCount(0);
            for (Client c : list) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getIdentification(), c.getPhone(), c.getEmail(), c.isActive()});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addClientDialog() {
        JTextField name = new JTextField();
        JTextField ident = new JTextField();
        JTextField phone = new JTextField();
        JTextField email = new JTextField();
        JTextField address = new JTextField();

        Object[] msg = {
                "Nombre:", name,
                "Identificación:", ident,
                "Teléfono:", phone,
                "Correo:", email,
                "Dirección:", address
        };

        int ok = JOptionPane.showConfirmDialog(this, msg, "Nuevo Cliente", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            Map<String, Object> p = new HashMap<>();
            p.put("name", name.getText().trim());
            p.put("ident", ident.getText().trim());
            p.put("phone", phone.getText().trim());
            p.put("email", email.getText().trim());
            p.put("address", address.getText().trim());

            Response r = conn.send(new Request("CLIENT_ADD", p));
            if (!r.isOk()) throw new RuntimeException(r.getMessage());
            JOptionPane.showMessageDialog(this, r.getMessage());
            loadClients();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
