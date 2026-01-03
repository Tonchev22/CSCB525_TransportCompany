package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;
import bg.nbu.cscb525.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDao {

    public List<Employee> findAll() {
        String sql = "SELECT id, company_id, full_name, role, salary FROM employees ORDER BY id DESC";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Employee> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("id"),
                        rs.getInt("company_id"),
                        rs.getString("full_name"),
                        rs.getString("role"),
                        rs.getDouble("salary")
                ));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("findAll employees failed: " + e.getMessage(), e);
        }
    }

    public int insert(Employee e) {
        String sql = "INSERT INTO employees(company_id, full_name, role, salary) VALUES(?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, e.getCompanyId());
            ps.setString(2, e.getFullName());
            ps.setString(3, e.getRole());
            ps.setDouble(4, e.getSalary());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RuntimeException("No generated key returned for employee insert.");
        } catch (Exception ex) {
            throw new RuntimeException("insert employee failed: " + ex.getMessage(), ex);
        }
    }

    public void update(Employee e) {
        String sql = "UPDATE employees SET company_id=?, full_name=?, role=?, salary=? WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, e.getCompanyId());
            ps.setString(2, e.getFullName());
            ps.setString(3, e.getRole());
            ps.setDouble(4, e.getSalary());
            ps.setInt(5, e.getId());
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("update employee failed: " + ex.getMessage(), ex);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM employees WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new RuntimeException("delete employee failed: " + ex.getMessage(), ex);
        }
    }
}
