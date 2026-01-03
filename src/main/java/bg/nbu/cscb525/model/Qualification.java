package bg.nbu.cscb525.model;

public class Qualification {
    private Integer id;
    private String name;

    public Qualification() {}

    public Qualification(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
