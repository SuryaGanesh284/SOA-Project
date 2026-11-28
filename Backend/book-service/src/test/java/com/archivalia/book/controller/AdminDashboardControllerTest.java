package com.archivalia.book.controller;

import com.archivalia.book.entity.CopyStatus;
import com.archivalia.book.repository.BookCopyRepository;
import com.archivalia.book.repository.BookRepository;
import com.archivalia.book.repository.RequirementRepository;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminDashboardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookCopyRepository bookCopyRepository;

    @Mock
    private RequirementRepository requirementRepository;

    @InjectMocks
    private AdminDashboardController adminDashboardController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminDashboardController).build();
    }

    @Test
    @DisplayName("GET /api/v1/admin/dashboard returns 200 OK with aggregated system KPIs")
    void testGetDashboardSummary_ReturnsKpis() throws Exception {
        when(bookRepository.count()).thenReturn(10L);
        when(bookCopyRepository.count()).thenReturn(12L);
        when(bookCopyRepository.countByStatus(CopyStatus.AVAILABLE)).thenReturn(10L);
        when(bookCopyRepository.countByStatus(CopyStatus.BORROWED)).thenReturn(2L);
        when(bookCopyRepository.countByStatus(CopyStatus.MAINTENANCE)).thenReturn(0L);
        when(requirementRepository.countByStatus("OPEN")).thenReturn(1L);
        when(requirementRepository.countByStatus("FULFILLED")).thenReturn(2L);

        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titles").value(10))
                .andExpect(jsonPath("$.copies").value(12))
                .andExpect(jsonPath("$.availableCopies").value(10))
                .andExpect(jsonPath("$.borrowedCopies").value(2))
                .andExpect(jsonPath("$.openRequirements").value(1));
    }
}
