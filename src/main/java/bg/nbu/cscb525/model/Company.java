package bg.nbu.cscb525.model;

public class Company {
    private Integer id;
    private String name;
    private double revenue;

    public Company() {}

    public Company(Integer id, String name, double revenue) {
        this.id = id;
        this.name = name;
        this.revenue = revenue;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getRevenue() { return revenue; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
}