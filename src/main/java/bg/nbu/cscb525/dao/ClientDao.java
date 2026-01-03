package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;
import bg.nbu.cscb525.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ClientDao {

    public List<Client> findAll() {
        String sql = "SELECT id, company_id, name, email, phone, has_paid FROM clients ORDER BY id DESC";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Client> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Client(
                        rs.getInt("id"),
                        rs.getInt("company_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getInt("has_paid") == 1
                ));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("findAll clients failed: " + e.getMessage(), e);
        }
    }

    public int insert(Client c) {
        String sql = "INSERT INTO clients(company_id, name, email, phone, has_paid) VALUES(?, ?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, c.getCompanyId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhone());
            ps.setInt(5, c.isHasPaid() ? 1 : 0);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RuntimeException("No generated key returned for client insert.");
        } catch (Exception e) {
            throw new RuntimeException("insert client failed: " + e.getMessage(), e);
        }
    }

    public void update(Client c) {
        String sql = "UPDATE clients SET company_id=?, name=?, email=?, phone=?, has_paid=? WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, c.getCompanyId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhone());
            ps.setInt(5, c.isHasPaid() ? 1 : 0);
            ps.setInt(6, c.getId());

            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("update client failed: " + e.getMessage(), e);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM clients WHERE id=?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("delete client failed: " + e.getMessage(), e);
        }
    }
}