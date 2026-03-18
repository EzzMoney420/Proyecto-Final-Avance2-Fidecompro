package server.net;

import server.core.Database;

import java.net.ServerSocket;
import java.net.Socket;

public class ServerMain {
    public static void main(String[] args) {
        int port = 5050;
        Database db = new Database();

        System.out.println("Servidor Fidecompro iniciado en puerto " + port);

        try (ServerSocket server = new ServerSocket(port)) {
            while (true) {
                Socket client = server.accept();
                System.out.println("Cliente conectado: " + client.getInetAddress());
                Thread t = new Thread(new ClientHandler(client, db));
                t.start();
            }
        } catch (Exception e) {
            System.out.println("Error servidor: " + e.getMessage());
        }
    }
}
