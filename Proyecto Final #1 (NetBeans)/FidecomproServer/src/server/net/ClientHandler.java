package server.net;

import common.model.*;
import common.net.Request;
import common.net.Response;
import server.core.Database;
import server.core.InvoiceExporter;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Map;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Database db;

    public ClientHandler(Socket socket, Database db) {
        this.socket = socket;
        this.db = db;
    }

    @Override
    public void run() {
        try (
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            while (true) {
                Object obj = in.readObject();
                if (!(obj instanceof Request)) break;

                Request req = (Request) obj;
                Response resp = handle(req);
                out.writeObject(resp);
                out.flush();
            }
        } catch (Exception e) {
            // cliente desconectó o error
        }
    }

    @SuppressWarnings("unchecked")
    private Response handle(Request req) {
        try {
            switch (req.getAction()) {

                case "LOGIN": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    String u = (String) p.get("username");
                    String pw = (String) p.get("password");
                    User user = db.login(u, pw);
                    if (user == null) return Response.fail("Credenciales inválidas o usuario inactivo.");
                    return Response.ok(user, "Login exitoso.");
                }

                case "CLIENT_LIST":
                    return Response.ok(db.listClients(), "OK");

                case "CLIENT_ADD": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    Client c = db.addClient(
                            (String) p.get("name"),
                            (String) p.get("ident"),
                            (String) p.get("phone"),
                            (String) p.get("email"),
                            (String) p.get("address")
                    );
                    return Response.ok(c, "Cliente registrado.");
                }

                case "CATEGORY_LIST":
                    return Response.ok(db.listCategories(), "OK");

                case "CATEGORY_ADD": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    Category cat = db.addCategory((String)p.get("name"), (String)p.get("desc"));
                    return Response.ok(cat, "Categoría creada.");
                }

                case "PRODUCT_LIST":
                    return Response.ok(db.listProducts(), "OK");

                case "PRODUCT_ADD": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    Product pr = db.addProduct(
                            (String)p.get("code"),
                            (String)p.get("name"),
                            (String)p.get("desc"),
                            (Integer)p.get("categoryId"),
                            (Double)p.get("price"),
                            (Double)p.get("tax")
                    );
                    return Response.ok(pr, "Producto registrado.");
                }

                case "INV_GET": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    String code = (String)p.get("code");
                    InventoryItem it = db.getInventory(code);
                    if (it == null) return Response.fail("No hay inventario para ese producto.");
                    return Response.ok(it, "OK");
                }

                case "INV_ADJUST": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    db.adjustInventory(
                            (String)p.get("code"),
                            (Integer)p.get("add"),
                            (Integer)p.get("remove"),
                            (Integer)p.get("minStock")
                    );
                    return Response.ok(null, "Inventario actualizado.");
                }

                case "INVOICE_CREATE": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    int clientId = (Integer)p.get("clientId");
                    User user = (User)p.get("user");
                    Invoice inv = db.createInvoice(clientId, user);
                    return Response.ok(inv, "Factura creada.");
                }

                case "INVOICE_ADD_LINE": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    Invoice inv = (Invoice)p.get("invoice");
                    String code = (String)p.get("code");
                    int qty = (Integer)p.get("qty");
                    db.addInvoiceLine(inv, code, qty);
                    return Response.ok(inv, "Detalle agregado.");
                }

                case "INVOICE_EMIT": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    Invoice inv = (Invoice)p.get("invoice");
                    PaymentMethod pm = (PaymentMethod)p.get("payment");
                    Invoice saved = db.emitInvoice(inv, pm);
                    return Response.ok(saved, "Factura emitida.");
                }

                case "INVOICE_LIST":
                    return Response.ok(db.listInvoices(), "OK");

                case "INVOICE_EXPORT_TXT": {
                    Map<String, Object> p = (Map<String, Object>) req.getPayload();
                    Invoice inv = (Invoice)p.get("invoice");
                    String path = (String)p.get("path");

                    server.core.export.InvoiceExportStrategy exporter = new server.core.export.TxtInvoiceExportStrategy();
                    java.io.File f = exporter.export(inv, path);

                    return Response.ok(f, "Factura exportada.");
                }

                default:
                    return Response.fail("Acción no soportada: " + req.getAction());
            }
        } catch (Exception ex) {
            return Response.fail(ex.getMessage());
        }
    }
}
