package com.sliit.ecommerce.service;


import com.sliit.ecommerce.Entitys.User;
import com.sliit.ecommerce.dto.AdministratorDTO;
import com.sliit.ecommerce.dto.AdministratorUpdateRequest;
import com.sliit.ecommerce.dto.ChangePasswordRequest;
import com.sliit.ecommerce.exception.ApiException;
import com.sliit.ecommerce.repository.UserRepository;
import com.sliit.ecommerce.util.Role;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AdministratorProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdministratorService administratorService;

    public AdministratorProfileService(UserRepository userRepository,
                                       PasswordEncoder passwordEncoder,
                                       AdministratorService administratorService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.administratorService = administratorService;
    }

    @Transactional
    public AdministratorDTO updateProfile(String id, AdministratorUpdateRequest req) {
        User admin = findStaffUser(id);

        if (req.getEmail() != null && !req.getEmail().trim().isEmpty()) {
            String email = req.getEmail().trim().toLowerCase();
            if (!email.equals(admin.getEmail()) && userRepository.existsByEmail(email)) {
                throw new ApiException(HttpStatus.CONFLICT, "Email is already registered.");
            }
            admin.setEmail(email);
        }

        if (req.getName() != null && !req.getName().trim().isEmpty()) {
            admin.setName(req.getName().trim());
        }
        if (req.getPhone() != null) {
            admin.setPhone(req.getPhone().trim());
        }
        if (req.getUserImage() != null && !req.getUserImage().trim().isEmpty()) {
            admin.setUserImage(req.getUserImage().trim());
        }
        if (req.getAddress() != null) {
            admin.setAddress(req.getAddress());
        }

        userRepository.save(admin);

        return administratorService.getAdministrator(id);
    }

    @Transactional
    public void changePassword(String id, ChangePasswordRequest req) {
        User admin = findStaffUser(id);

        // 400 (not 401) on purpose: a 401 can make the front end treat the session as expired.
        if (!passwordEncoder.matches(req.getCurrentPassword(), admin.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }

        if (passwordEncoder.matches(req.getNewPassword(), admin.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "New password must be different from the current password.");
        }

        admin.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(admin);
    }

    private User findStaffUser(String id) {
        return userRepository.findById(id)
                .filter(u -> u.getRole() != null && u.getRole() != Role.CUSTOMER)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff member not found."));
    }
}