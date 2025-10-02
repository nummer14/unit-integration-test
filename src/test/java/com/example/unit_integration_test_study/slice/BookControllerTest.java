package com.example.unit_integration_test_study.slice;

import com.example.unit_integration_test_study.controller.BookController;
import com.example.unit_integration_test_study.dto.BookRequest;
import com.example.unit_integration_test_study.dto.BookResponse;
import com.example.unit_integration_test_study.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    @Test
    void testBookCreationAPI() throws Exception {
        BookRequest request = new BookRequest("테스트 도서", "테스트 저자",
                new BigDecimal("15000"), 10, "IT");

        BookResponse response = new BookResponse(1L, "테스트 도서", "테스트 저자",
                new BigDecimal("15000"), 10, "IT",
                true, LocalDateTime.now());

        given(bookService.createBook(any(BookRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("테스트 도서"))
                .andExpect(jsonPath("$.author").value("테스트 저자"))
                .andExpect(jsonPath("$.price").value(15000));
    }

    @Test
    void testBookRetrievalAPI() throws Exception {
        Long bookId = 1L;
        BookResponse response = new BookResponse(
                bookId, "Spring Boot", "김개발",
                new BigDecimal("25000"), 5, "IT",
                true, LocalDateTime.now()
        );

        given(bookService.getBook(bookId)).willReturn(response);

        mockMvc.perform(get("/api/books/{id}", bookId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Spring Boot"));
    }

    @Test
    void testGetAllBooksListAPI() throws Exception {
        List<BookResponse> books = Arrays.asList(
                new BookResponse(1L, "책1", "저자1", new BigDecimal("10000"),
                        5, "IT", true, LocalDateTime.now()),
                new BookResponse(2L, "책2", "저자2", new BigDecimal("20000"),
                        3, "소설", true, LocalDateTime.now())
        );

        given(bookService.getAllBooks()).willReturn(books);

        mockMvc.perform(get("/api/books"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("책1"))
                .andExpect(jsonPath("$[1].title").value("책2"));
    }

    @Test
    void testGetBooksByCategoryAPI() throws Exception {
        String category = "IT";
        List<BookResponse> itBooks = List.of(
                new BookResponse(1L, "Spring Boot", "김개발", new BigDecimal("25000"), 5, "IT", true, LocalDateTime.now())
        );

        given(bookService.getBooksByCategory(category)).willReturn(itBooks);

        mockMvc.perform(get("/api/books").param("category", category))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category").value("IT"));
    }

    @Test
    void testStockUpdateAPI() throws Exception {
        Long bookId = 1L;
        int quantity = 3;

        BookResponse response = new BookResponse(
                bookId, "Spring Boot", "김개발",
                new BigDecimal("25000"), 7, "IT",
                true, LocalDateTime.now());

        given(bookService.updateStock(bookId, quantity)).willReturn(response);

        mockMvc.perform(put("/api/books/{id}/stock", bookId)
                        .param("quantity", String.valueOf(quantity)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    void testValidationFailure() throws Exception {
        BookRequest invalidRequest = new BookRequest(
                "", "저자", new BigDecimal("15000"), 10, "IT");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testBookSearchAPI() throws Exception {
        String keyword = "Spring";
        List<BookResponse> searchResults = List.of(
                new BookResponse(1L, "Spring Boot", "김개발", new BigDecimal("25000"), 5, "IT", true, LocalDateTime.now())
        );

        given(bookService.searchBooks(keyword)).willReturn(searchResults);

        mockMvc.perform(get("/api/books/search").param("keyword", keyword))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Spring Boot"));
    }
}