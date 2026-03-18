package client.ui;

import client.net.ServerConnection;

import javax.swing.*;
import java.awt.*;

public class MainMenuFrame extends JFrame {

    private final ServerConnection conn;

    public MainMenuFrame(ServerConnection conn) {
        this.conn = conn;

        String rol = (Session.currentUser != null) ? Session.currentUser.getRole().toString() : "";
        setTitle("Fidecompro - Menú Principal " + (rol.isEmpty() ? "" : "(" + rol + ")"));

        setSize(420, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        buildUI();
    }

    private void buildUI() {
        JPanel p = new JPanel(new GridLayout(5, 1, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton bClients = new JButton("Registro de Clientes");
        JButton bProducts = new JButton("Registro de Productos");
        JButton bInventory = new JButton("Inventario");
        JButton bInvoice = new JButton("Facturación / Exportar");
        JButton bLogout = new JButton("Cerrar sesión");

        bClients.addActionListener(e -> new ClientsFrame(conn).setVisible(true));
        bProducts.addActionListener(e -> new ProductsFrame(conn).setVisible(true));
        bInventory.addActionListener(e -> new InventoryFrame(conn).setVisible(true));
        bInvoice.addActionListener(e -> new InvoiceFrame(conn).setVisible(true));

        bLogout.addActionListener(e -> {
            Session.currentUser = null;
            new LoginFrame(conn).setVisible(true);
            dispose();
        });


        p.add(bClients);
        p.add(bProducts);
        p.add(bInventory);
        p.add(bInvoice);
        p.add(bLogout);

        add(p, BorderLayout.CENTER);
    }
}
