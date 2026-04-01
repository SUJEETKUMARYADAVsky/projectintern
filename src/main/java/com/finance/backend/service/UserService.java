package com.finance.backend.service;

import com.finance.backend.dto.user.UserResponse;
import com.finance.backend.entity.Role;
import com.finance.backend.entity.User;
import com.finance.backend.entity.UserStatus;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.UserRepository;
import com.finance.backend.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(MapperUtil::toUserResponse)
                .toList();
    }

    @Transactional
    public UserResponse assignRole(Long userId, Role role) {
        User user = findUserOrThrow(userId);
        user.setRole(role);
        return MapperUtil.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateStatus(Long userId, UserStatus status) {
        User user = findUserOrThrow(userId);
        user.setStatus(status);
        return MapperUtil.toUserResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public User findUserOrThrow(Long userId) {
        return userRepository.findById(Objects.requireNonNull(userId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
