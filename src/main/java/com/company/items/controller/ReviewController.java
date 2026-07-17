package com.company.items.controller;

import com.company.items.model.dto.ApiResponse;
import com.company.items.model.dto.PageResponse;
import com.company.items.model.dto.ReviewRequest;
import com.company.items.model.dto.ReviewResponse;
import com.company.items.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/reviews", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Review management")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new review")
    public ResponseEntity<ApiResponse<ReviewResponse>> create(
            @Valid @RequestBody ReviewRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(
                        reviewService.create(request),
                        "Review created successfully",
                        httpRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get review by id")
    public ResponseEntity<ApiResponse<ReviewResponse>> findById(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.success(
                reviewService.findById(id),
                "Review retrieved successfully",
                httpRequest.getRequestURI()));
    }

    @GetMapping
    @Operation(summary = "List reviews filtered by item or user")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> findAll(
            @RequestParam(required = false) Long itemId,
            @RequestParam(required = false) Long userId,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest httpRequest) {
        PageResponse<ReviewResponse> page;
        if (itemId != null) {
            page = reviewService.findByItemId(itemId, pageable);
        } else if (userId != null) {
            page = reviewService.findByUserId(userId, pageable);
        } else {
            throw new IllegalArgumentException("Either itemId or userId query parameter is required");
        }
        return ResponseEntity.ok(ApiResponse.success(page, "Reviews retrieved successfully", httpRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a review")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
