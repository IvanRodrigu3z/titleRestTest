package com.company.items.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {

    private Long id;
    private Double rating;
    private String comment;
    private Long userId;
    private String username;
    private Long itemId;
    private String itemTitle;
}
