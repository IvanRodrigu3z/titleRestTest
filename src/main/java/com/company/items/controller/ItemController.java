package com.company.items.controller;

import com.company.items.model.dto.ApiResponse;
import com.company.items.model.dto.ItemRequest;
import com.company.items.model.dto.ItemResponse;
import com.company.items.model.dto.PageResponse;
import com.company.items.service.ItemService;
import com.company.items.validation.ValidRating;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/items", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Validated
@Tag(name = "Items", description = "Item management and rating analytics")
public class ItemController {

    private final ItemService itemService;

    @GetMapping("/titles")
    @Operation(
            summary = "Get item titles with average rating below threshold",
            description = "Returns titles of items whose average review rating is strictly lower than the given value. "
                    + "Items without reviews are treated as having average rating 0.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Titles retrieved successfully",
                    content = @Content(schema = @Schema(implementation = String.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid rating parameter")
    })
    public ResponseEntity<List<String>> getTitles(
            @Parameter(description = "Maximum exclusive average rating (0-5)", required = true, example = "4.5")
            @RequestParam("rating")
            @NotNull(message = "Rating must not be null")
            @ValidRating
            Double rating) {
        return ResponseEntity.ok(itemService.getTitles(rating));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new item")
    public ResponseEntity<ApiResponse<ItemResponse>> create(
            @Valid @RequestBody ItemRequest request,
            HttpServletRequest httpRequest) {
        ItemResponse created = itemService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(created, "Item created successfully", httpRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get item by id")
    public ResponseEntity<ApiResponse<ItemResponse>> findById(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.success(
                itemService.findById(id),
                "Item retrieved successfully",
                httpRequest.getRequestURI()));
    }

    @GetMapping
    @Operation(summary = "List items with pagination, sorting and dynamic filters")
    public ResponseEntity<ApiResponse<PageResponse<ItemResponse>>> findAll(
            @Parameter(description = "Filter by title (partial, case-insensitive)")
            @RequestParam(required = false) String title,
            @Parameter(description = "Filter by description (partial, case-insensitive)")
            @RequestParam(required = false) String description,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.success(
                itemService.findAll(title, description, pageable),
                "Items retrieved successfully",
                httpRequest.getRequestURI()));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update an existing item")
    public ResponseEntity<ApiResponse<ItemResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.success(
                itemService.update(id, request),
                "Item updated successfully",
                httpRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an item")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
