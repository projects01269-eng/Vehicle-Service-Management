package com.vsms.service;

import com.vsms.dto.PageResponse;
import com.vsms.dto.UserDTOs.*;
import com.vsms.entity.Role;
import com.vsms.entity.User;
import com.vsms.entity.enums.RoleName;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.RoleRepository;
import com.vsms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResponse<UserResponse> list(String search, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        Page<UserResponse> page = userRepository.searchUsers(normalized, pageable).map(this::toResponse);
        return PageResponse.from(page);
    }

    public UserResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public UserResponse create(CreateUserRequest req) {
        String username = req.getUsername().trim();
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already exists: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }
        Role role = resolveRole(req.getRoleName());
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName().trim());
        user.setPhone(req.getPhone());
        user.setRole(role);
        user.setActive(true);
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest req) {
        User user = findEntity(id);
        String email = req.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }
        user.setEmail(email);
        user.setFullName(req.getFullName().trim());
        user.setPhone(req.getPhone());
        user.setRole(resolveRole(req.getRoleName()));
        if (req.getActive() != null) {
            user.setActive(req.getActive());
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        User user = findEntity(id);
        user.setActive(false);
        userRepository.save(user);
    }

    private User findEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private Role resolveRole(String roleName) {
                try {
            String trimmed = roleName.trim().toUpperCase();
            String normalized = trimmed.startsWith("ROLE_") ? trimmed : "ROLE_" + trimmed;
            RoleName enumRole = RoleName.valueOf(normalized);
            return roleRepository.findByName(enumRole)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + normalized));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid role: " + roleName);
        }
    }

    public UserResponse toResponse(User u) {
        UserResponse r = new UserResponse();
        r.setId(u.getId());
        r.setUsername(u.getUsername());
        r.setEmail(u.getEmail());
        r.setFullName(u.getFullName());
        r.setPhone(u.getPhone());
        r.setRole(u.getRole().getName().name());
        r.setActive(u.getActive());
        r.setLastLoginAt(u.getLastLoginAt());
        r.setCreatedAt(u.getCreatedAt());
        return r;
    }
}
