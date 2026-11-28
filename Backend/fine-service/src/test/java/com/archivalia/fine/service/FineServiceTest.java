package com.archivalia.fine.service;

import com.archivalia.fine.dto.CreateFineRequest;
import com.archivalia.fine.dto.FineDto;
import com.archivalia.fine.entity.Fine;
import com.archivalia.fine.entity.FineStatus;
import com.archivalia.fine.repository.FineRepository;
import com.archivalia.fine.repository.PaymentOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FineServiceTest {

    @Mock
    private FineRepository fineRepository;

    @Mock
    private PaymentOrderRepository paymentOrderRepository;

    @InjectMocks
    private FineService fineService;

    private Fine sampleFine;

    @BeforeEach
    void setUp() {
        sampleFine = new Fine(
                "fine-test-101",
                10L,
                "USR-101",
                "Ben Bradle",
                "user@archivalia.test",
                "Designing Data-Intensive Applications",
                45,
                "Returned 3 days late",
                LocalDate.now().minusDays(2)
        );
        sampleFine.setId(1L);
        sampleFine.setStatus(FineStatus.PENDING);
    }

    @Test
    @DisplayName("Should fetch all pending fines for a specific user")
    void testGetUserFines() {
        when(fineRepository.findByUserIdOrderByIssuedAtDesc("USR-101"))
                .thenReturn(List.of(sampleFine));

        List<FineDto> fines = fineService.getUserFines("USR-101");

        assertThat(fines).hasSize(1);
        assertThat(fines.get(0).getTitle()).isEqualTo("Designing Data-Intensive Applications");
        assertThat(fines.get(0).getAmount()).isEqualTo(45);
        assertThat(fines.get(0).getStatus()).isEqualTo("PENDING");
    }

    @Test
    @DisplayName("Should create a new overdue fine record")
    void testCreateFine_Success() {
        CreateFineRequest request = new CreateFineRequest();
        request.setLoanId(10L);
        request.setUserId("USR-101");
        request.setUserName("Ben Bradle");
        request.setUserEmail("user@archivalia.test");
        request.setTitle("Refactoring");
        request.setAmount(30);
        request.setReason("Overdue textbook return");

        when(fineRepository.save(any(Fine.class))).thenAnswer(inv -> {
            Fine f = inv.getArgument(0);
            f.setId(2L);
            return f;
        });

        FineDto created = fineService.createFine(request);

        assertThat(created).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Refactoring");
        assertThat(created.getAmount()).isEqualTo(30);
        verify(fineRepository).save(any(Fine.class));
    }

    @Test
    @DisplayName("Should waive a fine and update status to WAIVED")
    void testWaiveFine_Success() {
        when(fineRepository.findById(1L)).thenReturn(Optional.of(sampleFine));
        when(fineRepository.save(any(Fine.class))).thenAnswer(inv -> inv.getArgument(0));

        FineDto waived = fineService.waiveFine(1L, "First-time fee concession approved");

        assertThat(waived).isNotNull();
        assertThat(waived.getStatus()).isEqualTo("WAIVED");
        assertThat(waived.getReason()).contains("First-time fee concession approved");
    }

    @Test
    @DisplayName("Should pay fine and update status to PAID")
    void testPayFine_Success() {
        when(fineRepository.findById(1L)).thenReturn(Optional.of(sampleFine));
        when(fineRepository.save(any(Fine.class))).thenAnswer(inv -> inv.getArgument(0));

        FineDto paid = fineService.payFine(1L, "pay_mock_12345", "RAZORPAY_SANDBOX");

        assertThat(paid).isNotNull();
        assertThat(paid.getStatus()).isEqualTo("PAID");
        assertThat(paid.getPaidAt()).isNotNull();
    }
}
