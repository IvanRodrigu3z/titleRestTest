package com.company.items.service;

import com.company.items.model.dto.PageResponse;
import com.company.items.model.dto.ReviewRequest;
import com.company.items.model.dto.ReviewResponse;
import org.springframework.data.domain.Pageable;

public interface ReviewService {

    ReviewResponse create(ReviewRequest request);

    ReviewResponse findById(Long id);

    PageResponse<ReviewResponse> findByItemId(Long itemId, Pageable pageable);

    PageResponse<ReviewResponse> findByUserId(Long userId, Pageable pageable);

    void delete(Long id);
}
