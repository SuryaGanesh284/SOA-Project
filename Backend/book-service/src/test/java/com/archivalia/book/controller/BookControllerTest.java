package com.archivalia.book.controller;

import com.archivalia.book.dto.BookDto;
import com.archivalia.book.dto.BookUpsertRequest;
import com.archivalia.book.exception.GlobalExceptionHandler;
import com.archivalia.book.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("GET /api/v1/books should return 200 OK with books list")
    void testGetBooks_ReturnsOk() throws Exception {
        BookDto book = new BookDto(1L, "Clean Code", "Robert C. Martin", 2008, 5, "emerald", List.of("physical"), "A Handbook of Agile Software Craftsmanship", Collections.emptyList());
        when(bookService.getAllBooks(null, null)).thenReturn(List.of(book));

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    @DisplayName("POST /api/v1/books should return 400 Bad Request with validation errors on blank title")
    void testCreateBook_ValidationFailure_ReturnsBadRequest() throws Exception {
        BookUpsertRequest invalidRequest = new BookUpsertRequest();
        invalidRequest.setTitle(""); // Blank title violates @NotBlank
        invalidRequest.setAuthor("Martin Fowler");
        invalidRequest.setYear(2018);

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    @DisplayName("POST /api/v1/books should return 201 Created on valid payload")
    void testCreateBook_ValidPayload_ReturnsCreated() throws Exception {
        BookUpsertRequest validRequest = new BookUpsertRequest(null, "Refactoring", "Martin Fowler", 2018, "ebooks", "Improving the Design of Existing Code");
        BookDto created = new BookDto(2L, "Refactoring", "Martin Fowler", 2018, 5, "amber", List.of("ebooks"), "Improving the Design of Existing Code", Collections.emptyList());

        when(bookService.createOrUpdateBook(any(BookUpsertRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.title").value("Refactoring"));
    }
}
