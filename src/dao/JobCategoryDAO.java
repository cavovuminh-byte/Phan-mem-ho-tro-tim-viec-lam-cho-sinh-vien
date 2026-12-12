package dao;

import model.JobCategory;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng JobCategories.
 */
public class JobCategoryDAO {

    private JobCategory mapRow(ResultSet rs) throws SQLException {
        JobCategory cat = new JobCategory();
        cat.setCategoryId(rs.getInt("categoryId"));
        cat.setCategoryName(rs.getNString("categoryName"));
        cat.setDescription(rs.getNString("description"));
        return cat;
    }

    public List<JobCategory> findAll() throws SQLException {
        List<JobCategory> list = new ArrayList<>();
        String sql = "SELECT categoryId, categoryName, description FROM JobCategories ORDER BY categoryId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public JobCategory findById(int categoryId) throws SQLException {
        String sql = "SELECT categoryId, categoryName, description FROM JobCategories WHERE categoryId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByName(String categoryName, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM JobCategories WHERE categoryName = ? AND categoryId <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, categoryName);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<JobCategory> search(String keyword) throws SQLException {
        List<JobCategory> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT categoryId, categoryName, description FROM JobCategories " +
                     "WHERE categoryName LIKE ? OR description LIKE ? ORDER BY categoryId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(JobCategory category) throws SQLException {
        String sql = "INSERT INTO JobCategories (categoryName, description) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, category.getCategoryName());
            ps.setNString(2, category.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    category.setCategoryId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(JobCategory category) throws SQLException {
        String sql = "UPDATE JobCategories SET categoryName = ?, description = ? WHERE categoryId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, category.getCategoryName());
            ps.setNString(2, category.getDescription());
            ps.setInt(3, category.getCategoryId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasReferencedJobs(int categoryId) throws SQLException {
        String sql = "SELECT 1 FROM Jobs WHERE categoryId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean delete(int categoryId) throws SQLException {
        String sql = "DELETE FROM JobCategories WHERE categoryId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            return ps.executeUpdate() > 0;
        }
    }
}
