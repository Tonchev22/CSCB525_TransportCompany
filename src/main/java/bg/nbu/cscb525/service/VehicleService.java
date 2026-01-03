package bg.nbu.cscb525.service;

import bg.nbu.cscb525.dao.VehicleDao;
import bg.nbu.cscb525.model.Vehicle;

import java.util.List;

public class VehicleService {
    private final VehicleDao dao = new VehicleDao();

    public List<Vehicle> getAll() {
        return dao.findAll();
    }

    public Vehicle create(int companyId, String type, String plate, Integer capacityPeople, Double capacityWeight) {
        validate(companyId, type, plate, capacityPeople, capacityWeight);
        Vehicle v = new Vehicle(null, companyId, type.trim(), plate.trim(), capacityPeople, capacityWeight);
        int id = dao.insert(v);
        v.setId(id);
        return v;
    }

    public void update(int id, int companyId, String type, String plate, Integer capacityPeople, Double capacityWeight) {
        if (id <= 0) throw new IllegalArgumentException("Invalid vehicle id.");
        validate(companyId, type, plate, capacityPeople, capacityWeight);
        dao.update(new Vehicle(id, companyId, type.trim(), plate.trim(), capacityPeople, capacityWeight));
    }

    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid vehicle id.");
        dao.deleteById(id);
    }

    private void validate(int companyId, String type, String plate, Integer capacityPeople, Double capacityWeight) {
        if (companyId <= 0) throw new IllegalArgumentException("Company is required.");
        if (type == null || type.trim().isEmpty()) throw new IllegalArgumentException("Vehicle type is required.");
        if (plate == null || plate.trim().isEmpty()) throw new IllegalArgumentException("Vehicle plate is required.");

        if (capacityPeople != null && capacityPeople < 0) {
            throw new IllegalArgumentException("Capacity people cannot be negative.");
        }
        if (capacityWeight != null && capacityWeight < 0) {
            throw new IllegalArgumentException("Capacity weight cannot be negative.");
        }
    }
}
