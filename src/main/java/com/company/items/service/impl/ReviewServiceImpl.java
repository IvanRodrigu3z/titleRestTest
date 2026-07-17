package com.company.items.service.impl;

import com.company.items.exception.ResourceNotFoundException;
import com.company.items.mapper.ReviewMapper;
import com.company.items.model.dto.PageResponse;
import com.company.items.model.dto.ReviewRequest;
import com.company.items.model.dto.ReviewResponse;
import com.company.items.model.entity.Item;
import com.company.items.model.entity.Review;
import com.company.items.model.entity.User;
import com.company.items.repository.ItemRepository;
import com.company.items.repository.ReviewRepository;
import com.company.items.repository.UserRepository;
import com.company.items.service.ReviewService;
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
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewResponse create(ReviewRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item", request.getItemId()));

        Review review = reviewMapper.toEntity(request);
        review.setUser(user);
        review.setItem(item);

        Review saved = reviewRepository.save(review);
        log.info("Created review id={} for item id={}", saved.getId(), item.getId());
        return reviewMapper.toResponse(saved);
    }

    @Override
    public ReviewResponse findById(Long id) {
        return reviewMapper.toResponse(findEntityById(id));
    }

    @Override
    public PageResponse<ReviewResponse> findByItemId(Long itemId, Pageable pageable) {
        if (!itemRepository.existsById(itemId)) {
            throw new ResourceNotFoundException("Item", itemId);
        }
        return PageMapper.toPageResponse(
                reviewRepository.findByItemId(itemId, pageable).map(reviewMapper::toResponse));
    }

    @Override
    public PageResponse<ReviewResponse> findByUserId(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        return PageMapper.toPageResponse(
                reviewRepository.findByUserId(userId, pageable).map(reviewMapper::toResponse));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResourceNotFoundException("Review", id);
        }
        reviewRepository.deleteById(id);
        log.info("Deleted review id={}", id);
    }

    private Review findEntityById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", id));
    }
}
