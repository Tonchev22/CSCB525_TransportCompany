package bg.nbu.cscb525.model;

public class Vehicle {
    private Integer id;
    private int companyId;
    private String type;
    private String plate;
    private Integer capacityPeople;   // може да е null
    private Double capacityWeight;    // може да е null

    public Vehicle() {}

    public Vehicle(Integer id, int companyId, String type, String plate, Integer capacityPeople, Double capacityWeight) {
        this.id = id;
        this.companyId = companyId;
        this.type = type;
        this.plate = plate;
        this.capacityPeople = capacityPeople;
        this.capacityWeight = capacityWeight;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }

    public Integer getCapacityPeople() { return capacityPeople; }
    public void setCapacityPeople(Integer capacityPeople) { this.capacityPeople = capacityPeople; }

    public Double getCapacityWeight() { return capacityWeight; }
    public void setCapacityWeight(Double capacityWeight) { this.capacityWeight = capacityWeight; }
}
