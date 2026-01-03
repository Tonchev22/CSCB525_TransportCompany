package bg.nbu.cscb525.service;

import bg.nbu.cscb525.dao.TransportDao;
import bg.nbu.cscb525.model.Transport;

import java.util.List;

public class TransportService {
    private final TransportDao dao = new TransportDao();

    public List<Transport> getAll(String endPointFilter) {
        return dao.findAll(endPointFilter);
    }

    public Transport create(Transport t) {
        validate(t);
        int id = dao.insert(t);
        t.setId(id);
        return t;
    }

    public void update(Transport t) {
        if (t.getId() == null || t.getId() <= 0) throw new IllegalArgumentException("Invalid transport id.");
        validate(t);
        dao.update(t);
    }

    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid transport id.");
        dao.deleteById(id);
    }

    private void validate(Transport t) {
        if (t.getCompanyId() <= 0) throw new IllegalArgumentException("Company is required.");
        if (t.getClientId() <= 0) throw new IllegalArgumentException("Client is required.");
        if (t.getVehicleId() <= 0) throw new IllegalArgumentException("Vehicle is required.");
        if (t.getDriverId() <= 0) throw new IllegalArgumentException("Driver is required.");

        if (t.getStartPoint() == null || t.getStartPoint().trim().isEmpty()) throw new IllegalArgumentException("Start point is required.");
        if (t.getEndPoint() == null || t.getEndPoint().trim().isEmpty()) throw new IllegalArgumentException("End point is required.");
        if (t.getDepartAt() == null || t.getDepartAt().trim().isEmpty()) throw new IllegalArgumentException("Depart time is required.");
        if (t.getArriveAt() == null || t.getArriveAt().trim().isEmpty()) throw new IllegalArgumentException("Arrive time is required.");
        if (t.getCargoType() == null || t.getCargoType().trim().isEmpty()) throw new IllegalArgumentException("Cargo type is required.");

        if (t.getCargoWeight() != null && t.getCargoWeight() < 0) throw new IllegalArgumentException("Cargo weight cannot be negative.");
        if (t.getPrice() < 0) throw new IllegalArgumentException("Price cannot be negative.");
    }
}
