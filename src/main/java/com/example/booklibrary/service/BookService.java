package com.example.booklibrary.service;

import com.example.booklibrary.dto.BookRequest;
import com.example.booklibrary.dto.BookResponse;
import com.example.booklibrary.entity.Book;
import com.example.booklibrary.exception.BookNotFoundException;
import com.example.booklibrary.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return toResponse(book);
    }

    // TODO (your task): add a searchBooksByTitle(String title) method here.
    //
    // It should call the repository's findByTitleContainingIgnoreCase(title)
    // method (already provided), then map each Book to a BookResponse and return
    // the list. Use getAllBooks() above as a template — the only difference is
    // which repository method you call.
    //
    //   public List<BookResponse> searchBooksByTitle(String title) { ... }

    public BookResponse createBook(BookRequest request) {
        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setGenre(request.genre());
        book.setPublishedYear(request.publishedYear());
        book.setAvailable(true);

        return toResponse(bookRepository.save(book));
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setGenre(request.genre());
        book.setPublishedYear(request.publishedYear());

        return toResponse(bookRepository.save(book));
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getGenre(),
                book.getPublishedYear(),
                book.isAvailable()
        );
    }
}
