package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportsDao {

    public int countTransports() {
        String sql = "SELECT COUNT(*) AS c FROM transports";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("c") : 0;
        } catch (Exception e) {
            throw new RuntimeException("count transports failed: " + e.getMessage(), e);
        }
    }

    public double sumTransportPrices() {
        String sql = "SELECT COALESCE(SUM(price), 0) AS s FROM transports";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("s") : 0.0;
        } catch (Exception e) {
            throw new RuntimeException("sum prices failed: " + e.getMessage(), e);
        }
    }

    public Map<String, Integer> transportsPerDriver() {
        String sql = """
                SELECT e.full_name AS driver, COUNT(t.id) AS cnt
                FROM transports t
                JOIN employees e ON e.id = t.driver_id
                GROUP BY e.id, e.full_name
                ORDER BY cnt DESC
                """;
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<String, Integer> map = new LinkedHashMap<>();
            while (rs.next()) map.put(rs.getString("driver"), rs.getInt("cnt"));
            return map;
        } catch (Exception e) {
            throw new RuntimeException("transports per driver failed: " + e.getMessage(), e);
        }
    }

    public double revenueBetween(String fromIncl, String toIncl) {
        // depart_at е TEXT; приемаме, че пазиш ISO-like формат, за да работи сравнение като текст
        String sql = "SELECT COALESCE(SUM(price), 0) AS s FROM transports WHERE depart_at >= ? AND depart_at <= ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fromIncl);
            ps.setString(2, toIncl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("s") : 0.0;
            }
        } catch (Exception e) {
            throw new RuntimeException("revenueBetween failed: " + e.getMessage(), e);
        }
    }

    public Map<String, Double> revenuePerDriver() {
        String sql = """
                SELECT e.full_name AS driver, COALESCE(SUM(t.price), 0) AS revenue
                FROM transports t
                JOIN employees e ON e.id = t.driver_id
                GROUP BY e.id, e.full_name
                ORDER BY revenue DESC
                """;
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<String, Double> map = new LinkedHashMap<>();
            while (rs.next()) map.put(rs.getString("driver"), rs.getDouble("revenue"));
            return map;
        } catch (Exception e) {
            throw new RuntimeException("revenue per driver failed: " + e.getMessage(), e);
        }
    }
}
