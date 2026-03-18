package client.net;

import common.net.Request;
import common.net.Response;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ServerConnection {
    private final String host;
    private final int port;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ServerConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws Exception {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    public Response send(Request req) throws Exception {
        out.writeObject(req);
        out.flush();
        return (Response) in.readObject();
    }

    public void close() {
        try { socket.close(); } catch (Exception ignored) {}
    }
}
