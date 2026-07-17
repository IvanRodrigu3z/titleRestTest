package com.company.items.service;

import com.company.items.model.dto.ItemRequest;
import com.company.items.model.dto.ItemResponse;
import com.company.items.model.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ItemService {

    List<String> getTitles(Double rating);

    ItemResponse create(ItemRequest request);

    ItemResponse findById(Long id);

    PageResponse<ItemResponse> findAll(String title, String description, Pageable pageable);

    ItemResponse update(Long id, ItemRequest request);

    void delete(Long id);
}
