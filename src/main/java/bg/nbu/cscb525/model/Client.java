package bg.nbu.cscb525.model;

public class Client {
    private Integer id;
    private int companyId;
    private String name;
    private String email;
    private String phone;
    private boolean hasPaid;

    public Client() {}

    public Client(Integer id, int companyId, String name, String email, String phone, boolean hasPaid) {
        this.id = id;
        this.companyId = companyId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.hasPaid = hasPaid;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isHasPaid() { return hasPaid; }
    public void setHasPaid(boolean hasPaid) { this.hasPaid = hasPaid; }
}