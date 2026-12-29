package com.sliit.ecommerce.dto;

import com.sliit.ecommerce.Entitys.Address;
import java.time.LocalDate;

public class SystemUserDTO {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String userImage;
    private String role;
    private boolean enabled;
    private String status;
    private LocalDate registeredDate;
    private String accessLevel;
    private String warehouseLoc;
    private String department;
    private String vehicleNo;
    private String licenseNo;
    private Address address;

    public SystemUserDTO() {}

    public SystemUserDTO(String userId, String name, String email, String phone, String userImage, String role, boolean enabled, String status, LocalDate registeredDate, String accessLevel, String warehouseLoc, String department, String vehicleNo, String licenseNo, Address address) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.userImage = userImage;
        this.role = role;
        this.enabled = enabled;
        this.status = status;
        this.registeredDate = registeredDate;
        this.accessLevel = accessLevel;
        this.warehouseLoc = warehouseLoc;
        this.department = department;
        this.vehicleNo = vehicleNo;
        this.licenseNo = licenseNo;
        this.address = address;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUserImage() { return userImage; }
    public void setUserImage(String userImage) { this.userImage = userImage; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getRegisteredDate() { return registeredDate; }
    public void setRegisteredDate(LocalDate registeredDate) { this.registeredDate = registeredDate; }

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

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
}
