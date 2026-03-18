package common.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Client implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String identification;
    private String phone;
    private String email;
    private String address;
    private LocalDate createdAt;
    private boolean active;

    public Client(int id, String name, String identification, String phone, String email, String address) {
        this.id = id;
        this.name = name;
        this.identification = identification;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.createdAt = LocalDate.now();
        this.active = true;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getIdentification() { return identification; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return name + " (" + identification + ")";
    }
}
