package bg.nbu.cscb525.model;

public class Employee {
    private Integer id;
    private int companyId;
    private String fullName;
    private String role;      // e.g. DRIVER
    private double salary;

    public Employee() {}

    public Employee(Integer id, int companyId, String fullName, String role, double salary) {
        this.id = id;
        this.companyId = companyId;
        this.fullName = fullName;
        this.role = role;
        this.salary = salary;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
}