package com.company.items.controller;

import com.company.items.exception.GlobalExceptionHandler;
import com.company.items.service.ItemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ItemController.class)
@Import(GlobalExceptionHandler.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @Test
    @DisplayName("GET /api/v1/items/titles returns titles as JSON")
    void getTitles_ok() throws Exception {
        when(itemService.getTitles(4.5)).thenReturn(List.of("Book A", "Book C", "Book E"));

        mockMvc.perform(get("/api/v1/items/titles")
                        .param("rating", "4.5")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0]").value("Book A"))
                .andExpect(jsonPath("$[1]").value("Book C"))
                .andExpect(jsonPath("$[2]").value("Book E"));

        verify(itemService).getTitles(4.5);
    }

    @Test
    @DisplayName("GET /api/v1/items/titles rejects missing rating")
    void getTitles_missingRating() throws Exception {
        mockMvc.perform(get("/api/v1/items/titles")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    @DisplayName("GET /api/v1/items/titles rejects rating above 5")
    void getTitles_ratingTooHigh() throws Exception {
        mockMvc.perform(get("/api/v1/items/titles")
                        .param("rating", "5.5")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));

        verifyNoInteractions(itemService);
    }

    @Test
    @DisplayName("GET /api/v1/items/titles rejects negative rating")
    void getTitles_ratingNegative() throws Exception {
        mockMvc.perform(get("/api/v1/items/titles")
                        .param("rating", "-1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }
}
