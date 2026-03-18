package client;

import client.net.ServerConnection;
import client.ui.LoginFrame;

import javax.swing.*;

public class ClientMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ServerConnection conn = new ServerConnection("localhost", 5050);
                conn.connect();
                new LoginFrame(conn).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "No se pudo conectar al servidor: " + e.getMessage());
            }
        });
    }
}
