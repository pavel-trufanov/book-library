package com.example.booklibrary.controller;

import com.example.booklibrary.dto.BookRequest;
import com.example.booklibrary.dto.BookResponse;
import com.example.booklibrary.exception.BookNotFoundException;
import com.example.booklibrary.exception.GlobalExceptionHandler;
import com.example.booklibrary.service.BookService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({BookController.class, GlobalExceptionHandler.class})
@WithMockUser(username = "admin", roles = "USER")
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final BookResponse SAMPLE_RESPONSE = new BookResponse(
            1L, "Clean Code", "Robert C. Martin",
            "978-0-13-235088-4", "Technology", 2008, true);

    private static final BookRequest SAMPLE_REQUEST = new BookRequest(
            "Clean Code", "Robert C. Martin",
            "978-0-13-235088-4", "Technology", 2008);

    @Test
    @DisplayName("GET /api/books returns 200 with a list of books")
    void getAllBooks_returns200WithList() throws Exception {
        when(bookService.getAllBooks()).thenReturn(List.of(SAMPLE_RESPONSE));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].isbn").value("978-0-13-235088-4"));
    }

    @Test
    @DisplayName("GET /api/books/{id} returns 200 with the book when it exists")
    void getBookById_existingId_returns200() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(SAMPLE_RESPONSE);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.author").value("Robert C. Martin"));
    }

    @Test
    @DisplayName("GET /api/books/{id} returns 404 when the book does not exist")
    void getBookById_missingId_returns404() throws Exception {
        when(bookService.getBookById(99L)).thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    @DisplayName("POST /api/books returns 201 with the created book")
    void createBook_validRequest_returns201() throws Exception {
        when(bookService.createBook(any(BookRequest.class))).thenReturn(SAMPLE_RESPONSE);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(SAMPLE_REQUEST)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    @DisplayName("POST /api/books returns 400 when required fields are missing")
    void createBook_missingTitle_returns400() throws Exception {
        BookRequest invalid = new BookRequest("", "Author", "123-isbn", "Tech", 2020);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    @DisplayName("PUT /api/books/{id} returns 200 with the updated book")
    void updateBook_existingId_returns200() throws Exception {
        when(bookService.updateBook(eq(1L), any(BookRequest.class))).thenReturn(SAMPLE_RESPONSE);

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(SAMPLE_REQUEST)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    @DisplayName("PUT /api/books/{id} returns 404 when the book does not exist")
    void updateBook_missingId_returns404() throws Exception {
        when(bookService.updateBook(eq(99L), any(BookRequest.class)))
                .thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(put("/api/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(SAMPLE_REQUEST)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/books/{id} returns 204 when the book exists")
    void deleteBook_existingId_returns204() throws Exception {
        doNothing().when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/books/{id} returns 404 when the book does not exist")
    void deleteBook_missingId_returns404() throws Exception {
        doThrow(new BookNotFoundException(99L)).when(bookService).deleteBook(99L);

        mockMvc.perform(delete("/api/books/99"))
                .andExpect(status().isNotFound());
    }

    // ─── Search by title (your task) ──────────────────────────────────────────
    //
    // TODO: Once you have added the GET /api/books/search endpoint, add a test
    // here. The bookService is mocked, so you control what it returns. Add at
    // least:
    //
    //   1. GET /api/books/search?title=clean returns 200 with the matching books
    //      (when(bookService.searchBooksByTitle("clean"))
    //              .thenReturn(List.of(SAMPLE_RESPONSE)); then assert isOk() and
    //       jsonPath("$[0].title").value("Clean Code"))
    //
    // Tip: the existing getAllBooks_returns200WithList test is a good template;
    // the only new piece is sending the ?title=... query parameter with
    // get("/api/books/search").param("title", "clean").
}
