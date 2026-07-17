package com.company.items.service;

import com.company.items.model.dto.PageResponse;
import com.company.items.model.dto.UserRequest;
import com.company.items.model.dto.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse create(UserRequest request);

    UserResponse findById(Long id);

    PageResponse<UserResponse> findAll(Pageable pageable);

    UserResponse update(Long id, UserRequest request);

    void delete(Long id);
}
