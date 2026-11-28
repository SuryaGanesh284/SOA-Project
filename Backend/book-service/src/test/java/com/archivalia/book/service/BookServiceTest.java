package com.archivalia.book.service;

import com.archivalia.book.dto.BookCopyDto;
import com.archivalia.book.dto.BookDto;
import com.archivalia.book.dto.BookUpsertRequest;
import com.archivalia.book.entity.Book;
import com.archivalia.book.entity.BookCopy;
import com.archivalia.book.entity.CopyStatus;
import com.archivalia.book.repository.BookCopyRepository;
import com.archivalia.book.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookCopyRepository bookCopyRepository;

    @InjectMocks
    private BookService bookService;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Book(
                "Designing Data-Intensive Applications",
                "Martin Kleppmann",
                2017,
                5,
                "from-amber-500 to-orange-950",
                "ebooks,papers",
                "Reliable, scalable, and maintainable distributed systems."
        );
        sampleBook.setId(1L);
        sampleBook.addCopy("CPY-101", CopyStatus.AVAILABLE, "Floor 2, Shelf D-4");
    }

    @Test
    @DisplayName("Should fetch all active books when no filter is provided")
    void testGetAllBooks_NoFilter() {
        when(bookRepository.findByActiveTrue()).thenReturn(List.of(sampleBook));

        List<BookDto> books = bookService.getAllBooks(null, null);

        assertThat(books).hasSize(1);
        assertThat(books.get(0).getTitle()).isEqualTo("Designing Data-Intensive Applications");
        assertThat(books.get(0).getAuthor()).isEqualTo("Martin Kleppmann");
        assertThat(books.get(0).getCopies()).hasSize(1);
        assertThat(books.get(0).getCopies().get(0).getCode()).isEqualTo("CPY-101");
    }

    @Test
    @DisplayName("Should filter books by search query")
    void testGetAllBooks_WithSearchQuery() {
        when(bookRepository.searchBooks("Martin")).thenReturn(List.of(sampleBook));

        List<BookDto> books = bookService.getAllBooks("Martin", null);

        assertThat(books).hasSize(1);
        assertThat(books.get(0).getAuthor()).contains("Martin");
        verify(bookRepository).searchBooks("Martin");
    }

    @Test
    @DisplayName("Should retrieve a specific book by ID")
    void testGetBookById_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        BookDto result = bookService.getBookById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Designing Data-Intensive Applications");
        assertThat(result.getYear()).isEqualTo(2017);
    }

    @Test
    @DisplayName("Should throw exception when book ID is not found")
    void testGetBookById_NotFound_ThrowsException() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(999L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Book not found with id: 999");
    }

    @Test
    @DisplayName("Should create a new book and holding copies")
    void testCreateBook_Success() {
        BookUpsertRequest request = new BookUpsertRequest();
        request.setTitle("Clean Architecture");
        request.setAuthor("Robert C. Martin");
        request.setYear(2017);
        request.setFormat("ebooks");
        request.setDescription("Software structure and design guide");
        request.setLocation("Shelf A1");

        when(bookRepository.findByTitleIgnoreCase("Clean Architecture")).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(2L);
            return b;
        });

        BookDto saved = bookService.createOrUpdateBook(request);

        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Clean Architecture");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("Should fetch all copies")
    void testGetAllCopies() {
        when(bookCopyRepository.findAll()).thenReturn(sampleBook.getCopies());

        List<BookCopyDto> copies = bookService.getAllCopies();

        assertThat(copies).hasSize(1);
        assertThat(copies.get(0).getCode()).isEqualTo("CPY-101");
    }
}
