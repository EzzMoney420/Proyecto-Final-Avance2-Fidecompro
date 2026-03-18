package server.core;

import common.model.*;
import server.persistence.FileStore;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Database {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.dat";
    private static final String CLIENTS_FILE = DATA_DIR + "/clients.dat";
    private static final String CATEGORIES_FILE = DATA_DIR + "/categories.dat";
    private static final String PRODUCTS_FILE = DATA_DIR + "/products.dat";
    private static final String INVENTORY_FILE = DATA_DIR + "/inventory.dat";
    private static final String INVOICES_FILE = DATA_DIR + "/invoices.dat";

    private final AtomicInteger userId = new AtomicInteger(1);
    private final AtomicInteger clientId = new AtomicInteger(1);
    private final AtomicInteger categoryId = new AtomicInteger(1);
    private final AtomicInteger productId = new AtomicInteger(1);
    private final AtomicInteger invoiceId = new AtomicInteger(1);

    private List<User> users;
    private List<Client> clients;
    private List<Category> categories;
    private List<Product> products;
    private Map<String, InventoryItem> inventoryByCode;
    private List<Invoice> invoices;

    public Database() {
        new java.io.File(DATA_DIR).mkdirs();

        users = FileStore.load(USERS_FILE, new ArrayList<>());
        clients = FileStore.load(CLIENTS_FILE, new ArrayList<>());
        categories = FileStore.load(CATEGORIES_FILE, new ArrayList<>());
        products = FileStore.load(PRODUCTS_FILE, new ArrayList<>());
        inventoryByCode = FileStore.load(INVENTORY_FILE, new HashMap<>());
        invoices = FileStore.load(INVOICES_FILE, new ArrayList<>());

        // Ajustar contadores
        users.forEach(u -> userId.set(Math.max(userId.get(), u.getId()+1)));
        clients.forEach(c -> clientId.set(Math.max(clientId.get(), c.getId()+1)));
        categories.forEach(ca -> categoryId.set(Math.max(categoryId.get(), ca.getId()+1)));
        products.forEach(p -> productId.set(Math.max(productId.get(), p.getId()+1)));
        invoices.forEach(inv -> invoiceId.set(Math.max(invoiceId.get(), inv.getId()+1)));

        seedIfEmpty();
    }

    private void seedIfEmpty() {
        if (users.isEmpty()) {
            users.add(new User(userId.getAndIncrement(), "admin", "admin123", "Administrador", Role.ADMIN, true));
            users.add(new User(userId.getAndIncrement(), "cajero", "cajero123", "Cajero 1", Role.CAJERO, true));
            persistUsers();
        }
        if (categories.isEmpty()) {
            categories.add(new Category(categoryId.getAndIncrement(), "General", "Categoría por defecto"));
            persistCategories();
        }
    }

    public synchronized void persistAll() {
        FileStore.save(USERS_FILE, users);
        FileStore.save(CLIENTS_FILE, clients);
        FileStore.save(CATEGORIES_FILE, categories);
        FileStore.save(PRODUCTS_FILE, products);
        FileStore.save(INVENTORY_FILE, inventoryByCode);
        FileStore.save(INVOICES_FILE, invoices);
    }

    public synchronized void persistUsers() { FileStore.save(USERS_FILE, users); }
    public synchronized void persistClients() { FileStore.save(CLIENTS_FILE, clients); }
    public synchronized void persistCategories() { FileStore.save(CATEGORIES_FILE, categories); }
    public synchronized void persistProducts() { FileStore.save(PRODUCTS_FILE, products); }
    public synchronized void persistInventory() { FileStore.save(INVENTORY_FILE, inventoryByCode); }
    public synchronized void persistInvoices() { FileStore.save(INVOICES_FILE, invoices); }

    // ==== USERS ====
    public synchronized User login(String username, String password) {
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .filter(User::isActive)
                .filter(u -> u.getPassword().equals(password))
                .findFirst().orElse(null);
    }

    // ==== CLIENTS ====
    public synchronized List<Client> listClients() { return new ArrayList<>(clients); }

    public synchronized Client addClient(String name, String id, String phone, String email, String address) {
        boolean exists = clients.stream().anyMatch(c -> c.getIdentification().equalsIgnoreCase(id));
        if (exists) throw new IllegalArgumentException("Ya existe un cliente con esa identificación.");
        Client c = new Client(clientId.getAndIncrement(), name, id, phone, email, address);
        clients.add(c);
        persistClients();
        return c;
    }

    // ==== CATEGORIES ====
    public synchronized List<Category> listCategories() { return new ArrayList<>(categories); }

    public synchronized Category addCategory(String name, String description) {
        boolean exists = categories.stream().anyMatch(c -> c.getName().equalsIgnoreCase(name));
        if (exists) throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
        Category cat = new Category(categoryId.getAndIncrement(), name, description);
        categories.add(cat);
        persistCategories();
        return cat;
    }

    // ==== PRODUCTS ====
    public synchronized List<Product> listProducts() { return new ArrayList<>(products); }

    public synchronized Product addProduct(String code, String name, String desc, int categoryId, double price, double tax) {
        boolean exists = products.stream().anyMatch(p -> p.getCode().equalsIgnoreCase(code));
        if (exists) throw new IllegalArgumentException("Ya existe un producto con ese código.");

        Category cat = categories.stream().filter(c -> c.getId() == categoryId).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada."));

        Product p = new Product(productId.getAndIncrement(), code, name, desc, cat, price, tax);
        products.add(p);

        // inventario inicial
        inventoryByCode.put(code, new InventoryItem(code, 0, 5));
        persistProducts();
        persistInventory();
        return p;
    }

    public synchronized InventoryItem getInventory(String productCode) {
        return inventoryByCode.get(productCode);
    }

    public synchronized void adjustInventory(String productCode, int addQty, int removeQty, int minStock) {
        InventoryItem it = inventoryByCode.get(productCode);
        if (it == null) throw new IllegalArgumentException("Producto no tiene inventario.");
        if (minStock >= 0) it.setMinStock(minStock);
        if (addQty > 0) it.add(addQty);
        if (removeQty > 0) {
            boolean ok = it.remove(removeQty);
            if (!ok) throw new IllegalArgumentException("Stock insuficiente para disminuir.");
        }
        persistInventory();
    }

    // ==== INVOICES ====
    public synchronized Invoice createInvoice(int clientId, User user) {
        Client client = clients.stream().filter(c -> c.getId() == clientId).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));
        String number = String.format("FAC-%06d", invoiceId.get());
        return new Invoice(invoiceId.getAndIncrement(), number, client, user);
    }

    public synchronized void addInvoiceLine(Invoice invoice, String productCode, int qty) {
        Product p = products.stream().filter(pr -> pr.getCode().equalsIgnoreCase(productCode)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));

        InventoryItem it = inventoryByCode.get(productCode);
        if (it == null || it.getStock() < qty) throw new IllegalArgumentException("Stock insuficiente.");

        invoice.addLine(new InvoiceLine(p.getCode(), p.getName(), qty, p.getUnitPrice(), p.getTaxPercent()));
    }

    public synchronized Invoice emitInvoice(Invoice invoice, PaymentMethod method) {
        if (invoice.getLines().isEmpty()) throw new IllegalArgumentException("La factura no puede emitirse sin detalles.");
        invoice.setPaymentMethod(method);

        // rebajar inventario
        invoice.getLines().forEach(line -> {
            InventoryItem it = inventoryByCode.get(line.getProductCode());
            boolean ok = it.remove(line.getQty());
            if (!ok) throw new IllegalArgumentException("Stock insuficiente al emitir (cambió inventario).");
        });

        invoices.add(invoice);
        persistInventory();
        persistInvoices();
        return invoice;
    }

    public synchronized List<Invoice> listInvoices() { return new ArrayList<>(invoices); }
}
