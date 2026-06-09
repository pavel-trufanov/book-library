package com.example.booklibrary.service;

import com.example.booklibrary.dto.BookRequest;
import com.example.booklibrary.dto.BookResponse;
import com.example.booklibrary.entity.Book;
import com.example.booklibrary.exception.BookNotFoundException;
import com.example.booklibrary.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book sampleBook;
    private BookRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleBook = new Book("Clean Code", "Robert C. Martin",
                "978-0-13-235088-4", "Technology", 2008, true);
        sampleBook.setId(1L);

        sampleRequest = new BookRequest(
                "Clean Code", "Robert C. Martin",
                "978-0-13-235088-4", "Technology", 2008);
    }

    @Test
    @DisplayName("getAllBooks returns a list of BookResponse for every book in the database")
    void getAllBooks_returnsMappedList() {
        when(bookRepository.findAll()).thenReturn(List.of(sampleBook));

        List<BookResponse> result = bookService.getAllBooks();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().title()).isEqualTo("Clean Code");
        assertThat(result.getFirst().isbn()).isEqualTo("978-0-13-235088-4");
    }

    @Test
    @DisplayName("getAllBooks returns an empty list when no books exist")
    void getAllBooks_emptyDatabase_returnsEmptyList() {
        when(bookRepository.findAll()).thenReturn(List.of());

        List<BookResponse> result = bookService.getAllBooks();

        assertThat(result).isEmpty();
    }


    @Test
    @DisplayName("getBookById returns the correct book when it exists")
    void getBookById_existingId_returnsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        BookResponse result = bookService.getBookById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Clean Code");
    }

    @Test
    @DisplayName("getBookById throws BookNotFoundException when the book does not exist")
    void getBookById_missingId_throwsNotFoundException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("createBook saves the book and returns the persisted response")
    void createBook_validRequest_saveAndReturn() {
        when(bookRepository.save(any(Book.class))).thenReturn(sampleBook);

        BookResponse result = bookService.createBook(sampleRequest);

        assertThat(result.title()).isEqualTo("Clean Code");
        assertThat(result.author()).isEqualTo("Robert C. Martin");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("updateBook modifies the existing book and returns updated response")
    void updateBook_existingId_updatesAndReturns() {
        BookRequest updateRequest = new BookRequest(
                "Clean Code (2nd ed.)", "Robert C. Martin",
                "978-0-13-235088-4", "Technology", 2024);

        Book updatedBook = new Book("Clean Code (2nd ed.)", "Robert C. Martin",
                "978-0-13-235088-4", "Technology", 2024, true);
        updatedBook.setId(1L);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.save(any(Book.class))).thenReturn(updatedBook);

        BookResponse result = bookService.updateBook(1L, updateRequest);

        assertThat(result.title()).isEqualTo("Clean Code (2nd ed.)");
        assertThat(result.publishedYear()).isEqualTo(2024);
    }

    @Test
    @DisplayName("updateBook throws BookNotFoundException when the book does not exist")
    void updateBook_missingId_throwsNotFoundException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.updateBook(99L, sampleRequest))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("99");

        verify(bookRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteBook calls repository.deleteById when the book exists")
    void deleteBook_existingId_deletesBook() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.deleteBook(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteBook throws BookNotFoundException when the book does not exist")
    void deleteBook_missingId_throwsNotFoundException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> bookService.deleteBook(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("99");

        verify(bookRepository, never()).deleteById(any());
    }

    // ─── Search by title (your task) ─────────────────────────────────────────
    //
    // TODO: Once you have added searchBooksByTitle(...) to BookService, add a
    // test here that verifies it asks the repository for matches and maps them
    // to BookResponse objects. For example:
    //
    //   when(bookRepository.findByTitleContainingIgnoreCase("clean"))
    //           .thenReturn(List.of(<a Book entity>));
    //   List<BookResponse> result = bookService.searchBooksByTitle("clean");
    //   assertThat(result).hasSize(1);
    //   assertThat(result.get(0).title()).isEqualTo("Clean Code");
    //
    // (The getAllBooks tests above are a good template for the mocking style.)
}
