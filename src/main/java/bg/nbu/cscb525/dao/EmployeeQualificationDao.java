package bg.nbu.cscb525.dao;

import bg.nbu.cscb525.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EmployeeQualificationDao {

    public List<String> findQualificationNamesByEmployeeId(int employeeId) {
        String sql = """
                SELECT q.name
                FROM employee_qualifications eq
                JOIN qualifications q ON q.id = eq.qualification_id
                WHERE eq.employee_id = ?
                ORDER BY q.name ASC
                """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> names = new ArrayList<>();
                while (rs.next()) names.add(rs.getString("name"));
                return names;
            }
        } catch (Exception e) {
            throw new RuntimeException("find employee qualifications failed: " + e.getMessage(), e);
        }
    }

    public void setQualifications(int employeeId, List<Integer> qualificationIds) {
        // прост “reset”: delete old, insert new
        String del = "DELETE FROM employee_qualifications WHERE employee_id = ?";
        String ins = "INSERT INTO employee_qualifications(employee_id, qualification_id) VALUES(?, ?)";

        try (Connection con = Db.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psDel = con.prepareStatement(del)) {
                psDel.setInt(1, employeeId);
                psDel.executeUpdate();
            }

            try (PreparedStatement psIns = con.prepareStatement(ins)) {
                for (Integer qid : qualificationIds) {
                    psIns.setInt(1, employeeId);
                    psIns.setInt(2, qid);
                    psIns.addBatch();
                }
                psIns.executeBatch();
            }

            con.commit();
            con.setAutoCommit(true);
        } catch (Exception e) {
            throw new RuntimeException("set employee qualifications failed: " + e.getMessage(), e);
        }
    }
}
