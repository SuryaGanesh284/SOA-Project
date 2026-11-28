package com.archivalia.borrow.service;

import com.archivalia.borrow.client.BookServiceClient;
import com.archivalia.borrow.dto.BorrowRequest;
import com.archivalia.borrow.dto.LoanDto;
import com.archivalia.borrow.entity.Loan;
import com.archivalia.borrow.entity.LoanStatus;
import com.archivalia.borrow.repository.LoanRepository;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookServiceClient bookServiceClient;

    @InjectMocks
    private BorrowService borrowService;

    private Loan sampleLoan;

    @BeforeEach
    void setUp() {
        sampleLoan = new Loan(
                "loan-test-101",
                "USR-101",
                "Ben Bradle",
                "user@archivalia.test",
                "CPY-101",
                "Designing Data-Intensive Applications",
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(9)
        );
        sampleLoan.setId(1L);
        sampleLoan.setStatus(LoanStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should fetch all active loans for a specific user")
    void testGetUserLoans() {
        when(loanRepository.findByUserIdOrderByBorrowedAtDesc("USR-101"))
                .thenReturn(List.of(sampleLoan));

        List<LoanDto> loans = borrowService.getUserLoans("USR-101");

        assertThat(loans).hasSize(1);
        assertThat(loans.get(0).getTitle()).isEqualTo("Designing Data-Intensive Applications");
        assertThat(loans.get(0).getUserId()).isEqualTo("USR-101");
        assertThat(loans.get(0).getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("Should successfully borrow a book and record circulation loan")
    void testBorrowBook_Success() {
        BorrowRequest request = new BorrowRequest();
        request.setTitle("Designing Data-Intensive Applications");
        request.setUserId("USR-101");
        request.setUserName("Ben Bradle");
        request.setUserEmail("user@archivalia.test");
        request.setCopyCode("CPY-101");
        request.setDays(14);

        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> {
            Loan l = inv.getArgument(0);
            l.setId(2L);
            return l;
        });

        LoanDto result = borrowService.borrowBook(request);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Designing Data-Intensive Applications");
        assertThat(result.getCopyCode()).isEqualTo("CPY-101");
        verify(bookServiceClient).borrowCopy("CPY-101");
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    @DisplayName("Should throw exception if title is missing when borrowing")
    void testBorrowBook_MissingTitle_ThrowsException() {
        BorrowRequest request = new BorrowRequest();
        request.setTitle("");

        assertThatThrownBy(() -> borrowService.borrowBook(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Book title is required.");
    }

    @Test
    @DisplayName("Should return a borrowed book and mark loan as RETURNED")
    void testReturnBook_Success() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanDto returned = borrowService.returnBook(1L);

        assertThat(returned).isNotNull();
        assertThat(returned.getStatus()).isEqualTo("RETURNED");
        assertThat(returned.getReturnedAt()).isNotNull();
        verify(bookServiceClient).releaseCopy("CPY-101");
    }
}
