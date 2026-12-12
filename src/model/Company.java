package model;

/**
 * Thực thể Company ánh xạ bảng Companies trong cơ sở dữ liệu.
 */
public class Company {
    private int companyId;
    private String companyName;
    private String address;
    private String email;
    private String phone;
    private String description;

    public Company() {
    }

    public Company(int companyId, String companyName, String address, String email, String phone, String description) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.description = description;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return companyName;
    }
}
