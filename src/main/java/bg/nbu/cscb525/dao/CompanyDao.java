package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;
import bg.nbu.cscb525.model.Company;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CompanyDao {

    public List<Company> findAll(String orderBy) {
        String orderSql = switch (orderBy) {
            case "NAME" -> "ORDER BY name ASC";
            case "REVENUE" -> "ORDER BY revenue DESC";
            default -> "ORDER BY id DESC";
        };

        String sql = "SELECT id, name, revenue FROM companies " + orderSql;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Company> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Company(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("revenue")
                ));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("findAll companies failed: " + e.getMessage(), e);
        }
    }

    public int insert(Company c) {
        String sql = "INSERT INTO companies(name, revenue) VALUES(?, ?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getName());
            ps.setDouble(2, c.getRevenue());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RuntimeException("No generated key returned for company insert.");
        } catch (Exception e) {
            throw new RuntimeException("insert company failed: " + e.getMessage(), e);
        }
    }

    public void update(Company c) {
        String sql = "UPDATE companies SET name = ?, revenue = ? WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setDouble(2, c.getRevenue());
            ps.setInt(3, c.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("update company failed: " + e.getMessage(), e);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM companies WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("delete company failed: " + e.getMessage(), e);
        }
    }
}
