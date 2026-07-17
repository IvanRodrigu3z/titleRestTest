package com.company.items.service.impl;

import com.company.items.exception.ResourceNotFoundException;
import com.company.items.mapper.ItemMapper;
import com.company.items.model.dto.ItemRequest;
import com.company.items.model.dto.ItemResponse;
import com.company.items.model.dto.PageResponse;
import com.company.items.model.entity.Item;
import com.company.items.model.entity.Review;
import com.company.items.repository.ItemRepository;
import com.company.items.service.ItemService;
import com.company.items.specification.ItemSpecification;
import com.company.items.util.PageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    @Override
    public List<String> getTitles(Double rating) {
        log.debug("Fetching item titles with average rating lower than {}", rating);
        // Persistence logic lives in the repository; service only orchestrates and projects titles.
        List<Item> items = itemRepository.findItemsWithAverageRatingLowerThan(rating);
        List<String> titles = items.stream().map(Item::getTitle).toList();
        log.info("Found {} item titles with average rating < {}", titles.size(), rating);
        return titles;
    }

    @Override
    @Transactional
    public ItemResponse create(ItemRequest request) {
        Item item = itemMapper.toEntity(request);
        Item saved = itemRepository.save(item);
        log.info("Created item id={}", saved.getId());
        return toResponse(saved);
    }

    @Override
    public ItemResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Override
    public PageResponse<ItemResponse> findAll(String title, String description, Pageable pageable) {
        Page<ItemResponse> page = itemRepository
                .findAll(ItemSpecification.withFilters(title, description), pageable)
                .map(this::toResponse);
        return PageMapper.toPageResponse(page);
    }

    @Override
    @Transactional
    public ItemResponse update(Long id, ItemRequest request) {
        Item item = findEntityById(id);
        itemMapper.updateEntity(request, item);
        Item saved = itemRepository.save(item);
        log.info("Updated item id={}", saved.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item", id);
        }
        itemRepository.deleteById(id);
        log.info("Deleted item id={}", id);
    }

    private Item findEntityById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item", id));
    }

    private ItemResponse toResponse(Item item) {
        ItemResponse response = itemMapper.toResponse(item);
        List<Review> reviews = item.getReviews();
        if (reviews == null || reviews.isEmpty()) {
            response.setAverageRating(0.0);
            response.setReviewCount(0L);
        } else {
            double average = reviews.stream()
                    .mapToDouble(Review::getRating)
                    .average()
                    .orElse(0.0);
            response.setAverageRating(average);
            response.setReviewCount((long) reviews.size());
        }
        return response;
    }
}
