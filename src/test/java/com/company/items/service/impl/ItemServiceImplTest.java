package com.company.items.service.impl;

import com.company.items.mapper.ItemMapper;
import com.company.items.model.dto.ItemRequest;
import com.company.items.model.dto.ItemResponse;
import com.company.items.model.entity.Item;
import com.company.items.repository.ItemRepository;
import com.company.items.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    @Test
    @DisplayName("getTitles returns only titles from repository items")
    void getTitles_returnsTitles() {
        Item bookA = Item.builder().id(1L).title("Book A").build();
        Item bookC = Item.builder().id(3L).title("Book C").build();
        when(itemRepository.findItemsWithAverageRatingLowerThan(4.5)).thenReturn(List.of(bookA, bookC));

        List<String> titles = itemService.getTitles(4.5);

        assertThat(titles).containsExactly("Book A", "Book C");
        verify(itemRepository).findItemsWithAverageRatingLowerThan(4.5);
    }

    @Test
    @DisplayName("create maps request, persists and returns response")
    void create_persistsItem() {
        ItemRequest request = ItemRequest.builder().title("New Book").description("Desc").build();
        Item entity = Item.builder().title("New Book").description("Desc").build();
        Item saved = Item.builder().id(10L).title("New Book").description("Desc").build();
        ItemResponse response = ItemResponse.builder().id(10L).title("New Book").description("Desc").build();

        when(itemMapper.toEntity(request)).thenReturn(entity);
        when(itemRepository.save(entity)).thenReturn(saved);
        when(itemMapper.toResponse(saved)).thenReturn(response);

        ItemResponse result = itemService.create(request);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getTitle()).isEqualTo("New Book");
        assertThat(result.getAverageRating()).isEqualTo(0.0);
        assertThat(result.getReviewCount()).isZero();
    }

    @Test
    @DisplayName("findById throws when item does not exist")
    void findById_notFound() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("delete throws when item does not exist")
    void delete_notFound() {
        when(itemRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> itemService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("delete removes existing item")
    void delete_success() {
        when(itemRepository.existsById(1L)).thenReturn(true);

        itemService.delete(1L);

        verify(itemRepository).deleteById(1L);
    }
}
