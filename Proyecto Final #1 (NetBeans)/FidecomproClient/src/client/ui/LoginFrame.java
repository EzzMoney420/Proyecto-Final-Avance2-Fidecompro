package client.ui;

import client.net.ServerConnection;
import common.net.Request;
import common.net.Response;
import common.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class LoginFrame extends JFrame {
    private final ServerConnection conn;
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginFrame(ServerConnection conn) {
        this.conn = conn;
        setTitle("Fidecompro - Login");
        setSize(380, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        p.add(new JLabel("Usuario:"));
        txtUser = new JTextField();
        p.add(txtUser);

        p.add(new JLabel("Contraseña:"));
        txtPass = new JPasswordField();
        p.add(txtPass);

        JButton btnLogin = new JButton("Entrar");
        JButton btnExit = new JButton("Salir");

        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));

        p.add(btnLogin);
        p.add(btnExit);

        JLabel hint = new JLabel("Usuarios demo: admin/admin123, cajero/cajero123");
        hint.setFont(hint.getFont().deriveFont(11f));

        add(p, BorderLayout.CENTER);
        add(hint, BorderLayout.SOUTH);
    }

    private void doLogin() {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("username", txtUser.getText().trim());
            payload.put("password", new String(txtPass.getPassword()));

            Response r = conn.send(new Request("LOGIN", payload));
            if (!r.isOk()) {
                JOptionPane.showMessageDialog(this, r.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Session.currentUser = (User) r.getData();
            JOptionPane.showMessageDialog(this, "Bienvenido: " + Session.currentUser.getFullName());

            new MainMenuFrame(conn).setVisible(true);
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
}
