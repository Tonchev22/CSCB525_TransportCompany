package bg.nbu.cscb525.model;

public class Transport {
    private Integer id;
    private int companyId;
    private int clientId;
    private int vehicleId;
    private int driverId;

    private String startPoint;
    private String endPoint;
    private String departAt;   // ISO text (пример: 2026-01-03 12:30)
    private String arriveAt;   // ISO text
    private String cargoType;  // PEOPLE или CARGO (или просто текст)
    private Double cargoWeight; // nullable
    private double price;
    private boolean isPaid;

    public Transport() {}

    public Transport(Integer id, int companyId, int clientId, int vehicleId, int driverId,
                     String startPoint, String endPoint, String departAt, String arriveAt,
                     String cargoType, Double cargoWeight, double price, boolean isPaid) {
        this.id = id;
        this.companyId = companyId;
        this.clientId = clientId;
        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.startPoint = startPoint;
        this.endPoint = endPoint;
        this.departAt = departAt;
        this.arriveAt = arriveAt;
        this.cargoType = cargoType;
        this.cargoWeight = cargoWeight;
        this.price = price;
        this.isPaid = isPaid;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getDriverId() { return driverId; }
    public void setDriverId(int driverId) { this.driverId = driverId; }

    public String getStartPoint() { return startPoint; }
    public void setStartPoint(String startPoint) { this.startPoint = startPoint; }

    public String getEndPoint() { return endPoint; }
    public void setEndPoint(String endPoint) { this.endPoint = endPoint; }

    public String getDepartAt() { return departAt; }
    public void setDepartAt(String departAt) { this.departAt = departAt; }

    public String getArriveAt() { return arriveAt; }
    public void setArriveAt(String arriveAt) { this.arriveAt = arriveAt; }

    public String getCargoType() { return cargoType; }
    public void setCargoType(String cargoType) { this.cargoType = cargoType; }

    public Double getCargoWeight() { return cargoWeight; }
    public void setCargoWeight(Double cargoWeight) { this.cargoWeight = cargoWeight; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }
}
