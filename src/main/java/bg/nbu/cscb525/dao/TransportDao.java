package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;
import bg.nbu.cscb525.model.Transport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TransportDao {

    public List<Transport> findAll(String endPointFilter) {
        boolean hasFilter = endPointFilter != null && !endPointFilter.trim().isEmpty();

        String base = "SELECT id, company_id, client_id, vehicle_id, driver_id, start_point, end_point, " +
                "depart_at, arrive_at, cargo_type, cargo_weight, price, is_paid FROM transports ";
        String where = hasFilter ? "WHERE LOWER(end_point) LIKE ? " : "";
        String order = "ORDER BY id DESC";

        String sql = base + where + order;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (hasFilter) ps.setString(1, "%" + endPointFilter.trim().toLowerCase() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                List<Transport> list = new ArrayList<>();
                while (rs.next()) {
                    Double cargoWeight = (Double) rs.getObject("cargo_weight");
                    list.add(new Transport(
                            rs.getInt("id"),
                            rs.getInt("company_id"),
                            rs.getInt("client_id"),
                            rs.getInt("vehicle_id"),
                            rs.getInt("driver_id"),
                            rs.getString("start_point"),
                            rs.getString("end_point"),
                            rs.getString("depart_at"),
                            rs.getString("arrive_at"),
                            rs.getString("cargo_type"),
                            cargoWeight,
                            rs.getDouble("price"),
                            rs.getInt("is_paid") == 1
                    ));
                }
                return list;
            }
        } catch (Exception e) {
            throw new RuntimeException("findAll transports failed: " + e.getMessage(), e);
        }
    }

    public int insert(Transport t) {
        String sql = """
                INSERT INTO transports(
                    company_id, client_id, vehicle_id, driver_id,
                    start_point, end_point, depart_at, arrive_at,
                    cargo_type, cargo_weight, price, is_paid
                ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, t.getCompanyId());
            ps.setInt(2, t.getClientId());
            ps.setInt(3, t.getVehicleId());
            ps.setInt(4, t.getDriverId());

            ps.setString(5, t.getStartPoint());
            ps.setString(6, t.getEndPoint());
            ps.setString(7, t.getDepartAt());
            ps.setString(8, t.getArriveAt());

            ps.setString(9, t.getCargoType());
            if (t.getCargoWeight() == null) ps.setObject(10, null);
            else ps.setDouble(10, t.getCargoWeight());

            ps.setDouble(11, t.getPrice());
            ps.setInt(12, t.isPaid() ? 1 : 0);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RuntimeException("No generated key returned for transport insert.");
        } catch (Exception e) {
            throw new RuntimeException("insert transport failed: " + e.getMessage(), e);
        }
    }

    public void update(Transport t) {
        String sql = """
                UPDATE transports SET
                    company_id=?, client_id=?, vehicle_id=?, driver_id=?,
                    start_point=?, end_point=?, depart_at=?, arrive_at=?,
                    cargo_type=?, cargo_weight=?, price=?, is_paid=?
                WHERE id=?
                """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, t.getCompanyId());
            ps.setInt(2, t.getClientId());
            ps.setInt(3, t.getVehicleId());
            ps.setInt(4, t.getDriverId());

            ps.setString(5, t.getStartPoint());
            ps.setString(6, t.getEndPoint());
            ps.setString(7, t.getDepartAt());
            ps.setString(8, t.getArriveAt());

            ps.setString(9, t.getCargoType());
            if (t.getCargoWeight() == null) ps.setObject(10, null);
            else ps.setDouble(10, t.getCargoWeight());

            ps.setDouble(11, t.getPrice());
            ps.setInt(12, t.isPaid() ? 1 : 0);

            ps.setInt(13, t.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("update transport failed: " + e.getMessage(), e);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM transports WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("delete transport failed: " + e.getMessage(), e);
        }
    }
}
