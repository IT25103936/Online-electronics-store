package com.sliit.ecommerce.service;

import com.sliit.ecommerce.Entitys.Administrator;
import com.sliit.ecommerce.Entitys.DeliveryStaff;
import com.sliit.ecommerce.Entitys.SupportStaff;
import com.sliit.ecommerce.Entitys.User;
import com.sliit.ecommerce.Entitys.WarehouseStaff;
import com.sliit.ecommerce.dto.ChangePasswordRequest;
import com.sliit.ecommerce.dto.SystemUserCreateRequest;
import com.sliit.ecommerce.dto.SystemUserDTO;
import com.sliit.ecommerce.dto.SystemUserUpdateRequest;
import com.sliit.ecommerce.exception.ApiException;
import com.sliit.ecommerce.repository.UserRepository;
import com.sliit.ecommerce.util.IdGenerator;
import com.sliit.ecommerce.util.Role;
import com.sliit.ecommerce.util.StaffRoles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class SystemUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SystemUserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /* ---------------- READ ---------------- */

    @Transactional(readOnly = true)
    public List<SystemUserDTO> getAll() {
        return userRepository.findAll().stream()
                .filter(this::isStaff)
                .sorted(Comparator.comparing(User::getRegisteredDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SystemUserDTO getById(String id) {
        return toDto(findStaff(id));
    }

    /* ---------------- CREATE ---------------- */

    @Transactional
    public SystemUserDTO create(SystemUserCreateRequest req) {
        Role role = StaffRoles.parse(req.getRole());
        String email = req.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered.");
        }

        User user = switch (role) {
            case ADMINISTRATOR -> {
                Administrator a = new Administrator();
                a.setAccessLevel(required(req.getAccessLevel(), "Access level"));
                yield a;
            }
            case WAREHOUSE_STAFF -> {
                WarehouseStaff w = new WarehouseStaff();
                w.setWarehouseLoc(required(req.getWarehouseLoc(), "Warehouse location"));
                yield w;
            }
            case SUPPORT_STAFF -> {
                SupportStaff s = new SupportStaff();
                s.setDepartment(required(req.getDepartment(), "Department"));
                yield s;
            }
            case DELIVERY_STAFF -> {
                DeliveryStaff d = new DeliveryStaff();
                d.setVehicleNo(required(req.getVehicleNo(), "Vehicle number"));
                d.setLicenseNo(required(req.getLicenseNo(), "License number"));
                yield d;
            }
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid staff role.");
        };

        user.setUserId(IdGenerator.nextId(prefixFor(role),
                userRepository.findAll().stream().map(User::getUserId).toList()));
        user.setName(req.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setPhone(req.getPhone());
        user.setUserImage(req.getUserImage());
        user.setRole(role);
        user.setRegisteredDate(LocalDate.now());
        user.setEnabled(req.getEnabled() == null || req.getEnabled());

        return toDto(userRepository.save(user));
    }

    /* ---------------- UPDATE ---------------- */

    @Transactional
    public SystemUserDTO update(String id, SystemUserUpdateRequest req) {
        User user = findStaff(id);

        if (isSuperAdmin(user)) {
            if (req.getAccessLevel() != null && !req.getAccessLevel().equalsIgnoreCase("FULL_ACCESS") && !req.getAccessLevel().equalsIgnoreCase("SUPER_ADMIN")) {
                throw new ApiException(HttpStatus.FORBIDDEN,
                        "Super Admin access level cannot be changed.");
            }
            if (req.getEnabled() != null && !req.getEnabled()) {
                throw new ApiException(HttpStatus.FORBIDDEN,
                        "Super Admin cannot be disabled.");
            }
        }

        if (req.getName() != null) {
            user.setName(required(req.getName(), "Name"));
        }

        if (req.getEmail() != null) {
            String email = required(req.getEmail(), "Email").toLowerCase();
            if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new ApiException(HttpStatus.CONFLICT, "Email is already registered.");
            }
            user.setEmail(email);
        }

        if (req.getPhone() != null) {
            user.setPhone(req.getPhone().trim());
        }
        if (req.getUserImage() != null) {
            user.setUserImage(req.getUserImage().trim());
        }

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            if (req.getPassword().length() < 6) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Password must contain at least 6 characters.");
            }
            user.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        if (req.getEnabled() != null && req.getEnabled() != user.isEnabled()) {
            if (!req.getEnabled()) {
                assertNotLastEnabledAdmin(user);
            }
            user.setEnabled(req.getEnabled());
        }

        if (user instanceof Administrator a && req.getAccessLevel() != null) {
            a.setAccessLevel(required(req.getAccessLevel(), "Access level"));
        } else if (user instanceof WarehouseStaff w && req.getWarehouseLoc() != null) {
            w.setWarehouseLoc(required(req.getWarehouseLoc(), "Warehouse location"));
        } else if (user instanceof SupportStaff s && req.getDepartment() != null) {
            s.setDepartment(required(req.getDepartment(), "Department"));
        } else if (user instanceof DeliveryStaff d) {
            if (req.getVehicleNo() != null) d.setVehicleNo(required(req.getVehicleNo(), "Vehicle number"));
            if (req.getLicenseNo() != null) d.setLicenseNo(required(req.getLicenseNo(), "License number"));
        }

        if (req.getAddress() != null) {
            user.setAddress(req.getAddress());
        }

        return toDto(userRepository.save(user));
    }

    /* ---------------- CHANGE PASSWORD ---------------- */

    @Transactional
    public void changePassword(String id, ChangePasswordRequest req) {
        User user = findStaff(id);

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }

        if (passwordEncoder.matches(req.getNewPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "New password must be different from the current password.");
        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    /* ---------------- STATUS ---------------- */

    @Transactional
    public SystemUserDTO setEnabled(String id, boolean enabled) {
        User user = findStaff(id);

        if (isSuperAdmin(user)) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Super Admin status cannot be altered.");
        }

        if (!enabled) {
            assertNotLastEnabledAdmin(user);
        }
        user.setEnabled(enabled);

        return toDto(userRepository.save(user));
    }

    /* ---------------- DELETE ---------------- */

    // Deliberately NOT @Transactional: the repository's own transaction commits
    // inside delete(), so a foreign-key failure is caught right here.
    public void delete(String id) {
        User user = findStaff(id);

        if (isSuperAdmin(user)) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Super Admin cannot be deleted.");
        }

        assertNotLastEnabledAdmin(user);

        try {
            userRepository.delete(user);
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This user has linked records and cannot be deleted. Disable the account instead.");
        }
    }

    /* ---------------- HELPERS ---------------- */

    public boolean isSuperAdmin(User u) {
        if (u == null) return false;
        if (u instanceof Administrator a) {
            String level = a.getAccessLevel();
            if (level != null && (level.equalsIgnoreCase("FULL_ACCESS") || level.equalsIgnoreCase("SUPER_ADMIN"))) {
                return true;
            }
        }
        if (u.getUserId() != null && u.getUserId().equalsIgnoreCase("ADM001")) {
            return true;
        }
        if (u.getEmail() != null && u.getEmail().toLowerCase().contains("superadmin")) {
            return true;
        }
        if (u.getName() != null && u.getName().toLowerCase().contains("super admin")) {
            return true;
        }
        return false;
    }

    private boolean isStaff(User u) {
        return u.getRole() != null && u.getRole() != Role.CUSTOMER;
    }

    private User findStaff(String id) {
        return userRepository.findById(id)
                .filter(this::isStaff)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "System user not found."));
    }

    private String required(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, label + " is required.");
        }
        return value.trim();
    }

  // Never allow the system to end up with zero active administrators.
    private void assertNotLastEnabledAdmin(User target) {
        if (target.getRole() != Role.ADMINISTRATOR || !target.isEnabled()) {
            return;
        }

        long enabledAdmins = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMINISTRATOR && u.isEnabled())
                .count();

        if (enabledAdmins <= 1) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "At least one active administrator must remain.");
        }
    }

    private String prefixFor(Role role) {
        return switch (role) {
            case ADMINISTRATOR -> "ADM";
            case WAREHOUSE_STAFF -> "WH";
            case SUPPORT_STAFF -> "SUP";
            case DELIVERY_STAFF -> "DEL";
            default -> "CUS";
        };
    }

    private SystemUserDTO toDto(User u) {
        String accessLevel = null, warehouseLoc = null, department = null, vehicleNo = null, licenseNo = null;

        if (u instanceof Administrator a) {
            accessLevel = a.getAccessLevel();
        } else if (u instanceof WarehouseStaff w) {
            warehouseLoc = w.getWarehouseLoc();
        } else if (u instanceof SupportStaff s) {
            department = s.getDepartment();
        } else if (u instanceof DeliveryStaff d) {
            vehicleNo = d.getVehicleNo();
            licenseNo = d.getLicenseNo();
        }

        return new SystemUserDTO(
                u.getUserId(),
                u.getName(),
                u.getEmail(),
                u.getPhone(),
                u.getUserImage(),
                u.getRole().name(),
                u.isEnabled(),
                u.isEnabled() ? "Active" : "Inactive",
                u.getRegisteredDate(),
                accessLevel, warehouseLoc, department, vehicleNo, licenseNo,
                u.getAddress()
        );
    }
}