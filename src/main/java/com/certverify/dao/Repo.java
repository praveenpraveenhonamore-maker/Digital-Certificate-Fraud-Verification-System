package com.certverify.dao;

import com.certverify.model.Cert;
import com.certverify.model.User;
import com.certverify.util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All SQL uses PreparedStatements. */
public final class Repo {
    private static final String CERT_SEL = "SELECT c.*, u.name AS institution_name FROM certificates c JOIN users u ON u.id = c.institution_id ";
    private Repo() {}
    private static IllegalStateException wrap(SQLException e) { return new IllegalStateException("Database error: " + e.getMessage(), e); }

    public static void initSchema() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150) NOT NULL, email VARCHAR(190) NOT NULL UNIQUE, password_hash VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL, approved BOOLEAN NOT NULL DEFAULT FALSE)",
            "CREATE TABLE IF NOT EXISTS certificates (id INT AUTO_INCREMENT PRIMARY KEY, certificate_id VARCHAR(40) NOT NULL UNIQUE, student_name VARCHAR(150) NOT NULL, roll_no VARCHAR(50) NOT NULL, course VARCHAR(150) NOT NULL, grade VARCHAR(30) NOT NULL, issue_date VARCHAR(10) NOT NULL, sha256_hash CHAR(64) NOT NULL UNIQUE, file_path VARCHAR(100) NOT NULL, status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE', institution_id INT NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (institution_id) REFERENCES users(id))",
            "CREATE TABLE IF NOT EXISTS verification_logs (id INT AUTO_INCREMENT PRIMARY KEY, certificate_id VARCHAR(40) NULL, uploaded_hash CHAR(64) NULL, result VARCHAR(20) NOT NULL, ai_notes TEXT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
        };
        try (Connection cn = Db.get(); Statement st = cn.createStatement()) {
            for (String s : ddl) st.executeUpdate(s);
        } catch (SQLException e) { throw wrap(e); }
    }

    // ---- users ----
    private static User user(ResultSet r) throws SQLException {
        User u = new User();
        u.setId(r.getInt("id")); u.setName(r.getString("name")); u.setEmail(r.getString("email"));
        u.setPasswordHash(r.getString("password_hash")); u.setRole(r.getString("role")); u.setApproved(r.getBoolean("approved"));
        return u;
    }
    public static User findUserByEmail(String email) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement("SELECT * FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet r = ps.executeQuery()) { return r.next() ? user(r) : null; }
        } catch (SQLException e) { throw wrap(e); }
    }
    public static void createUser(String name, String email, String hash, String role, boolean approved) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO users (name, email, password_hash, role, approved) VALUES (?,?,?,?,?)")) {
            ps.setString(1, name); ps.setString(2, email); ps.setString(3, hash); ps.setString(4, role); ps.setBoolean(5, approved);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
    }
    public static List<User> listInstitutions() {
        List<User> out = new ArrayList<>();
        try (Connection cn = Db.get(); Statement st = cn.createStatement();
             ResultSet r = st.executeQuery("SELECT * FROM users WHERE role = 'INSTITUTION' ORDER BY id")) {
            while (r.next()) out.add(user(r));
        } catch (SQLException e) { throw wrap(e); }
        return out;
    }
    public static void approve(int id) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement("UPDATE users SET approved = TRUE WHERE id = ? AND role = 'INSTITUTION'")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
    }

    // ---- certificates ----
    private static Cert cert(ResultSet r) throws SQLException {
        Cert c = new Cert();
        c.setId(r.getInt("id")); c.setCertificateId(r.getString("certificate_id")); c.setStudentName(r.getString("student_name"));
        c.setRollNo(r.getString("roll_no")); c.setCourse(r.getString("course")); c.setGrade(r.getString("grade"));
        c.setIssueDate(r.getString("issue_date")); c.setSha256Hash(r.getString("sha256_hash")); c.setFilePath(r.getString("file_path"));
        c.setStatus(r.getString("status")); c.setInstitutionId(r.getInt("institution_id"));
        c.setInstitutionName(r.getString("institution_name")); c.setCreatedAt(String.valueOf(r.getTimestamp("created_at")));
        return c;
    }
    private static Cert one(String where, String value) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(CERT_SEL + where)) {
            ps.setString(1, value);
            try (ResultSet r = ps.executeQuery()) { return r.next() ? cert(r) : null; }
        } catch (SQLException e) { throw wrap(e); }
    }
    public static Cert findByHash(String hash) { return one("WHERE c.sha256_hash = ?", hash); }
    public static Cert findById(String certificateId) { return one("WHERE c.certificate_id = ?", certificateId); }

    public static void insertCert(Cert c) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO certificates (certificate_id, student_name, roll_no, course, grade, issue_date, sha256_hash, file_path, institution_id) VALUES (?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, c.getCertificateId()); ps.setString(2, c.getStudentName()); ps.setString(3, c.getRollNo());
            ps.setString(4, c.getCourse()); ps.setString(5, c.getGrade()); ps.setString(6, c.getIssueDate());
            ps.setString(7, c.getSha256Hash()); ps.setString(8, c.getFilePath()); ps.setInt(9, c.getInstitutionId());
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
    }
    public static List<Cert> listByInstitution(int institutionId) {
        List<Cert> out = new ArrayList<>();
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(CERT_SEL + "WHERE c.institution_id = ? ORDER BY c.id DESC")) {
            ps.setInt(1, institutionId);
            try (ResultSet r = ps.executeQuery()) { while (r.next()) out.add(cert(r)); }
        } catch (SQLException e) { throw wrap(e); }
        return out;
    }
    public static List<Cert> listAll() {
        List<Cert> out = new ArrayList<>();
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(CERT_SEL + "ORDER BY c.id DESC");
             ResultSet r = ps.executeQuery()) {
            while (r.next()) out.add(cert(r));
        } catch (SQLException e) { throw wrap(e); }
        return out;
    }
    public static boolean revoke(String certificateId, int institutionId) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(
                "UPDATE certificates SET status = 'REVOKED' WHERE certificate_id = ? AND institution_id = ?")) {
            ps.setString(1, certificateId); ps.setInt(2, institutionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw wrap(e); }
    }

    // ---- logs & stats ----
    public static void insertLog(String certificateId, String uploadedHash, String result, String notes) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO verification_logs (certificate_id, uploaded_hash, result, ai_notes) VALUES (?,?,?,?)")) {
            ps.setString(1, certificateId); ps.setString(2, uploadedHash); ps.setString(3, result); ps.setString(4, notes);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(e); }
    }
    public static List<Map<String, String>> recentLogs() {
        List<Map<String, String>> out = new ArrayList<>();
        try (Connection cn = Db.get(); Statement st = cn.createStatement();
             ResultSet r = st.executeQuery("SELECT created_at, certificate_id, result, ai_notes FROM verification_logs ORDER BY id DESC LIMIT 200")) {
            while (r.next()) {
                Map<String, String> m = new LinkedHashMap<>();
                m.put("created_at", String.valueOf(r.getTimestamp("created_at"))); m.put("certificate_id", r.getString("certificate_id"));
                m.put("result", r.getString("result")); m.put("ai_notes", r.getString("ai_notes"));
                out.add(m);
            }
        } catch (SQLException e) { throw wrap(e); }
        return out;
    }
    private static long count(String sql, Integer p) {
        try (Connection cn = Db.get(); PreparedStatement ps = cn.prepareStatement(sql)) {
            if (p != null) ps.setInt(1, p);
            try (ResultSet r = ps.executeQuery()) { r.next(); return r.getLong(1); }
        } catch (SQLException e) { throw wrap(e); }
    }
    /** Returns {certificatesIssued, verifications, failedAttempts}; institutionId null = all (admin). */
    public static long[] stats(Integer institutionId) {
        String failed = "result IN ('TAMPERED','NOT_FOUND','REVOKED')";
        if (institutionId == null) {
            return new long[] { count("SELECT COUNT(*) FROM certificates", null), count("SELECT COUNT(*) FROM verification_logs", null),
                    count("SELECT COUNT(*) FROM verification_logs WHERE " + failed, null) };
        }
        String sub = "certificate_id IN (SELECT certificate_id FROM certificates WHERE institution_id = ?)";
        return new long[] { count("SELECT COUNT(*) FROM certificates WHERE institution_id = ?", institutionId),
                count("SELECT COUNT(*) FROM verification_logs WHERE " + sub, institutionId),
                count("SELECT COUNT(*) FROM verification_logs WHERE " + sub + " AND " + failed, institutionId) };
    }
}
