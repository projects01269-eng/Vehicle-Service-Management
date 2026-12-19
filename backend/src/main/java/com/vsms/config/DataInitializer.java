package com.vsms.config;

import com.vsms.entity.Role;
import com.vsms.entity.User;
import com.vsms.entity.enums.RoleName;
import com.vsms.repository.RoleRepository;
import com.vsms.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFullName;

    public DataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.init.admin.username}") String adminUsername,
            @Value("${app.init.admin.email}") String adminEmail,
            @Value("${app.init.admin.password}") String adminPassword,
            @Value("${app.init.admin.full-name}") String adminFullName) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFullName = adminFullName;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<RoleName, String> roleDescriptions = Map.of(
                RoleName.ROLE_ADMIN, "Complete system access",
                RoleName.ROLE_RECEPTIONIST, "Customer, vehicle, and booking management",
                RoleName.ROLE_MECHANIC, "Assigned service jobs and job status updates",
                RoleName.ROLE_MANAGER, "Reports, inventory, and business overview"
        );

        for (Map.Entry<RoleName, String> entry : roleDescriptions.entrySet()) {
            roleRepository.findByName(entry.getKey())
                    .orElseGet(() -> roleRepository.save(new Role(entry.getKey(), entry.getValue())));
        }

        if (userRepository.count() == 0) {
            Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                    .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN missing"));
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setFullName(adminFullName);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(adminRole);
            admin.setActive(true);
            userRepository.save(admin);
            log.info("Initialized default administrator account with username '{}'. Please change the password after first login.", adminUsername);
        }
    }
}
