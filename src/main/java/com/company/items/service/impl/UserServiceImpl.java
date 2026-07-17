package com.company.items.service.impl;

import com.company.items.exception.ResourceNotFoundException;
import com.company.items.mapper.UserMapper;
import com.company.items.model.dto.PageResponse;
import com.company.items.model.dto.UserRequest;
import com.company.items.model.dto.UserResponse;
import com.company.items.model.entity.User;
import com.company.items.repository.UserRepository;
import com.company.items.service.UserService;
import com.company.items.util.PageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }
        User saved = userRepository.save(userMapper.toEntity(request));
        log.info("Created user id={}", saved.getId());
        return userMapper.toResponse(saved);
    }

    @Override
    public UserResponse findById(Long id) {
        return userMapper.toResponse(findEntityById(id));
    }

    @Override
    public PageResponse<UserResponse> findAll(Pageable pageable) {
        return PageMapper.toPageResponse(userRepository.findAll(pageable).map(userMapper::toResponse));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = findEntityById(id);
        userRepository.findByUsername(request.getUsername())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Username already exists: " + request.getUsername());
                });
        userRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Email already exists: " + request.getEmail());
                });
        userMapper.updateEntity(request, user);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", id);
        }
        userRepository.deleteById(id);
        log.info("Deleted user id={}", id);
    }

    private User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
