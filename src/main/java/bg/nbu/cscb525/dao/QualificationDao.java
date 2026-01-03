package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;
import bg.nbu.cscb525.model.Qualification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class QualificationDao {

    public List<Qualification> findAll() {
        String sql = "SELECT id, name FROM qualifications ORDER BY name ASC";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Qualification> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Qualification(rs.getInt("id"), rs.getString("name")));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("findAll qualifications failed: " + e.getMessage(), e);
        }
    }

    public Integer findIdByName(String name) {
        String sql = "SELECT id FROM qualifications WHERE name = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
                return null;
            }
        } catch (Exception e) {
            throw new RuntimeException("find qualification id failed: " + e.getMessage(), e);
        }
    }

    public int insert(String name) {
        String sql = "INSERT INTO qualifications(name) VALUES(?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RuntimeException("No generated key returned for qualification insert.");
        } catch (Exception e) {
            throw new RuntimeException("insert qualification failed: " + e.getMessage(), e);
        }
    }
}
