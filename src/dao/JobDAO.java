package dao;

import model.Job;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng Jobs.
 */
public class JobDAO {

    private static final String BASE_SELECT =
        "SELECT j.jobId, j.companyId, j.categoryId, j.jobTitle, j.description, j.requirements, " +
        "j.salary, j.location, j.jobType, j.quantity, j.postedDate, j.deadline, j.status, " +
        "c.companyName, cat.categoryName " +
        "FROM Jobs j " +
        "INNER JOIN Companies c ON j.companyId = c.companyId " +
        "INNER JOIN JobCategories cat ON j.categoryId = cat.categoryId ";

    private Job mapRow(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setJobId(rs.getInt("jobId"));
        job.setCompanyId(rs.getInt("companyId"));
        job.setCategoryId(rs.getInt("categoryId"));
        job.setJobTitle(rs.getNString("jobTitle"));
        job.setDescription(rs.getNString("description"));
        job.setRequirements(rs.getNString("requirements"));
        job.setSalary(rs.getBigDecimal("salary"));
        job.setLocation(rs.getNString("location"));
        job.setJobType(rs.getNString("jobType"));
        job.setQuantity(rs.getInt("quantity"));
        Date posted = rs.getDate("postedDate");
        if (posted != null) {
            job.setPostedDate(posted.toLocalDate());
        }
        Date deadline = rs.getDate("deadline");
        if (deadline != null) {
            job.setDeadline(deadline.toLocalDate());
        }
        job.setStatus(rs.getNString("status"));
        job.setCompanyName(rs.getNString("companyName"));
        job.setCategoryName(rs.getNString("categoryName"));
        return job;
    }

    public List<Job> findAll() throws SQLException {
        List<Job> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY j.jobId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Job> findActiveJobs() throws SQLException {
        List<Job> list = new ArrayList<>();
        String sql = BASE_SELECT +
            "WHERE j.status = N'Đang tuyển' AND j.deadline >= CAST(GETDATE() AS DATE) ORDER BY j.jobId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Job findById(int jobId) throws SQLException {
        String sql = BASE_SELECT + "WHERE j.jobId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tìm kiếm việc làm theo tên công việc/doanh nghiệp, ngành nghề và địa điểm.
     */
    public List<Job> search(String keyword, Integer categoryId, String location, boolean activeOnly) throws SQLException {
        List<Job> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (activeOnly) {
            sql.append("AND j.status = N'Đang tuyển' AND j.deadline >= CAST(GETDATE() AS DATE) ");
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (j.jobTitle LIKE ? OR c.companyName LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND j.categoryId = ? ");
            params.add(categoryId);
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND j.location LIKE ? ");
            params.add("%" + location.trim() + "%");
        }
        sql.append("ORDER BY j.jobId DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) {
                    ps.setInt(i + 1, (Integer) p);
                } else {
                    ps.setNString(i + 1, (String) p);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(Job job) throws SQLException {
        String sql = "INSERT INTO Jobs (companyId, categoryId, jobTitle, description, requirements, " +
                     "salary, location, jobType, quantity, postedDate, deadline, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, job.getCompanyId());
            ps.setInt(2, job.getCategoryId());
            ps.setNString(3, job.getJobTitle());
            ps.setNString(4, job.getDescription());
            ps.setNString(5, job.getRequirements());
            ps.setBigDecimal(6, job.getSalary());
            ps.setNString(7, job.getLocation());
            ps.setNString(8, job.getJobType());
            ps.setInt(9, job.getQuantity());
            ps.setDate(10, Date.valueOf(job.getPostedDate()));
            ps.setDate(11, Date.valueOf(job.getDeadline()));
            ps.setNString(12, job.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    job.setJobId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(Job job) throws SQLException {
        String sql = "UPDATE Jobs SET companyId = ?, categoryId = ?, jobTitle = ?, description = ?, requirements = ?, " +
                     "salary = ?, location = ?, jobType = ?, quantity = ?, postedDate = ?, deadline = ?, status = ? " +
                     "WHERE jobId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, job.getCompanyId());
            ps.setInt(2, job.getCategoryId());
            ps.setNString(3, job.getJobTitle());
            ps.setNString(4, job.getDescription());
            ps.setNString(5, job.getRequirements());
            ps.setBigDecimal(6, job.getSalary());
            ps.setNString(7, job.getLocation());
            ps.setNString(8, job.getJobType());
            ps.setInt(9, job.getQuantity());
            ps.setDate(10, Date.valueOf(job.getPostedDate()));
            ps.setDate(11, Date.valueOf(job.getDeadline()));
            ps.setNString(12, job.getStatus());
            ps.setInt(13, job.getJobId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int jobId, String status) throws SQLException {
        String sql = "UPDATE Jobs SET status = ? WHERE jobId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, status);
            ps.setInt(2, jobId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasReferencedApplications(int jobId) throws SQLException {
        String sql = "SELECT 1 FROM Applications WHERE jobId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean delete(int jobId) throws SQLException {
        String sql = "DELETE FROM Jobs WHERE jobId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Jobs";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countActive() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Jobs WHERE status = N'Đang tuyển' AND deadline >= CAST(GETDATE() AS DATE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
