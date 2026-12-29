package com.sliit.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SystemUserCreateRequest {
    @NotBlank @Size(max = 120) private String name;
    @NotBlank @Email private String email;
    @NotBlank @Size(min = 6, max = 100) private String password;
    @NotBlank private String role;
    private String phone;
    private String userImage;
    private Boolean enabled;
    private String accessLevel;
    private String warehouseLoc;
    private String department;
    private String vehicleNo;
    private String licenseNo;

    public SystemUserCreateRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUserImage() { return userImage; }
    public void setUserImage(String userImage) { this.userImage = userImage; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }

    public String getWarehouseLoc() { return warehouseLoc; }
    public void setWarehouseLoc(String warehouseLoc) { this.warehouseLoc = warehouseLoc; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getVehicleNo() { return vehicleNo; }
    public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }

    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }
}
