package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.PlacementRecord;

public class PlacementDAO {

    private static final String BASE =
            "SELECT p.id, p.student_id, p.job_id, p.internship_id, p.package_lpa, p.ppo_status, "
          + "s.name AS student_name, COALESCE(j.role, i.role) AS role, COALESCE(cj.name, ci.name) AS company "
          + "FROM placement p JOIN student s ON p.student_id = s.id "
          + "LEFT JOIN job j ON p.job_id = j.id LEFT JOIN company cj ON j.company_id = cj.id "
          + "LEFT JOIN internship i ON p.internship_id = i.id LEFT JOIN company ci ON i.company_id = ci.id ";

    private PlacementRecord mapRow(ResultSet rs) throws SQLException {
        PlacementRecord r = new PlacementRecord(rs.getInt("id"), rs.getInt("student_id"), rs.getInt("job_id"),
                rs.getInt("internship_id"), rs.getDouble("package_lpa"), rs.getString("ppo_status"));
        r.setStudentName(rs.getString("student_name"));
        r.setRole(rs.getString("role"));
        r.setCompanyName(rs.getString("company"));
        return r;
    }

    public void insert(int studentId, int jobId, int internshipId, double packageLpa, String ppoStatus)
            throws SQLException {
        String sql = "INSERT INTO placement (student_id, job_id, internship_id, package_lpa, ppo_status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            if (jobId > 0) { ps.setInt(2, jobId); } else { ps.setNull(2, Types.INTEGER); }
            if (internshipId > 0) { ps.setInt(3, internshipId); } else { ps.setNull(3, Types.INTEGER); }
            ps.setDouble(4, packageLpa);
            ps.setString(5, ppoStatus);
            ps.executeUpdate();
        }
    }

    public boolean exists(int studentId, int jobId, int internshipId) throws SQLException {
        String sql = jobId > 0
                ? "SELECT id FROM placement WHERE student_id = ? AND job_id = ?"
                : "SELECT id FROM placement WHERE student_id = ? AND internship_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, jobId > 0 ? jobId : internshipId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<PlacementRecord> findAll() throws SQLException {
        return query(BASE + "ORDER BY p.id", 0);
    }

    public List<PlacementRecord> findByStudent(int studentId) throws SQLException {
        return query(BASE + "WHERE p.student_id = ? ORDER BY p.id", studentId);
    }

    public List<PlacementRecord> findInternshipsByCompany(int companyId) throws SQLException {
        return query(BASE + "WHERE i.company_id = ? ORDER BY p.id", companyId);
    }

    private List<PlacementRecord> query(String sql, int param) throws SQLException {
        List<PlacementRecord> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param > 0) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int updatePpo(int placementId, String ppoStatus) throws SQLException {
        String sql = "UPDATE placement SET ppo_status = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ppoStatus);
            ps.setInt(2, placementId);
            return ps.executeUpdate();
        }
    }
}
