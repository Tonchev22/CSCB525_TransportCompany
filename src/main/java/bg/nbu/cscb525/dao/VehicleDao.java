package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;
import bg.nbu.cscb525.model.Vehicle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class VehicleDao {

    public List<Vehicle> findAll() {
        String sql = "SELECT id, company_id, type, plate, capacity_people, capacity_weight " +
                "FROM vehicles ORDER BY id DESC";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Vehicle> list = new ArrayList<>();
            while (rs.next()) {
                Integer capPeople = (Integer) rs.getObject("capacity_people");
                Double capWeight = (Double) rs.getObject("capacity_weight");

                list.add(new Vehicle(
                        rs.getInt("id"),
                        rs.getInt("company_id"),
                        rs.getString("type"),
                        rs.getString("plate"),
                        capPeople,
                        capWeight
                ));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("findAll vehicles failed: " + e.getMessage(), e);
        }
    }

    public int insert(Vehicle v) {
        String sql = "INSERT INTO vehicles(company_id, type, plate, capacity_people, capacity_weight) " +
                "VALUES(?, ?, ?, ?, ?)";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, v.getCompanyId());
            ps.setString(2, v.getType());
            ps.setString(3, v.getPlate());

            if (v.getCapacityPeople() == null) ps.setObject(4, null);
            else ps.setInt(4, v.getCapacityPeople());

            if (v.getCapacityWeight() == null) ps.setObject(5, null);
            else ps.setDouble(5, v.getCapacityWeight());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RuntimeException("No generated key returned for vehicle insert.");
        } catch (Exception e) {
            throw new RuntimeException("insert vehicle failed: " + e.getMessage(), e);
        }
    }

    public void update(Vehicle v) {
        String sql = "UPDATE vehicles SET company_id=?, type=?, plate=?, capacity_people=?, capacity_weight=? " +
                "WHERE id=?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, v.getCompanyId());
            ps.setString(2, v.getType());
            ps.setString(3, v.getPlate());

            if (v.getCapacityPeople() == null) ps.setObject(4, null);
            else ps.setInt(4, v.getCapacityPeople());

            if (v.getCapacityWeight() == null) ps.setObject(5, null);
            else ps.setDouble(5, v.getCapacityWeight());

            ps.setInt(6, v.getId());

            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("update vehicle failed: " + e.getMessage(), e);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM vehicles WHERE id=?";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("delete vehicle failed: " + e.getMessage(), e);
        }
    }
}