package dao;

import model.Company;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng Companies.
 */
public class CompanyDAO {

    private Company mapRow(ResultSet rs) throws SQLException {
        Company c = new Company();
        c.setCompanyId(rs.getInt("companyId"));
        c.setCompanyName(rs.getNString("companyName"));
        c.setAddress(rs.getNString("address"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setDescription(rs.getNString("description"));
        return c;
    }

    public List<Company> findAll() throws SQLException {
        List<Company> list = new ArrayList<>();
        String sql = "SELECT companyId, companyName, address, email, phone, description FROM Companies ORDER BY companyId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Company findById(int companyId) throws SQLException {
        String sql = "SELECT companyId, companyName, address, email, phone, description FROM Companies WHERE companyId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Company> search(String keyword) throws SQLException {
        List<Company> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT companyId, companyName, address, email, phone, description FROM Companies " +
                     "WHERE companyName LIKE ? OR address LIKE ? OR email LIKE ? ORDER BY companyId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(Company company) throws SQLException {
        String sql = "INSERT INTO Companies (companyName, address, email, phone, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, company.getCompanyName());
            ps.setNString(2, company.getAddress());
            ps.setString(3, company.getEmail());
            ps.setString(4, company.getPhone());
            ps.setNString(5, company.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    company.setCompanyId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(Company company) throws SQLException {
        String sql = "UPDATE Companies SET companyName = ?, address = ?, email = ?, phone = ?, description = ? WHERE companyId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, company.getCompanyName());
            ps.setNString(2, company.getAddress());
            ps.setString(3, company.getEmail());
            ps.setString(4, company.getPhone());
            ps.setNString(5, company.getDescription());
            ps.setInt(6, company.getCompanyId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasReferencedJobs(int companyId) throws SQLException {
        String sql = "SELECT 1 FROM Jobs WHERE companyId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean delete(int companyId) throws SQLException {
        String sql = "DELETE FROM Companies WHERE companyId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Companies";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
