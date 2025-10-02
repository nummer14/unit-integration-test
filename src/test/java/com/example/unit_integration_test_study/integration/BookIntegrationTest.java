package com.example.unit_integration_test_study.integration;

import com.example.unit_integration_test_study.dto.BookRequest;
import com.example.unit_integration_test_study.dto.BookResponse;
import com.example.unit_integration_test_study.entity.Book;
import com.example.unit_integration_test_study.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class BookIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void testCompleteBookFlow() throws Exception {

        BookRequest request = new BookRequest(
                "통합테스트 도서", "통합 저자",
                new BigDecimal("30000"), 15, "IT"
        );

        String responseJson = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("통합테스트 도서"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        BookResponse createdBook = objectMapper.readValue(responseJson, BookResponse.class);
        Long bookId = createdBook.getId();

        Book savedBook = bookRepository.findById(bookId).orElse(null);
        assertThat(savedBook).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo("통합테스트 도서");

        mockMvc.perform(get("/api/books/{id}", bookId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookId))
                .andExpect(jsonPath("$.title").value("통합테스트 도서"));

        mockMvc.perform(put("/api/books/{id}/stock", bookId)
                        .param("quantity", "5"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(10));

        Book updatedBook = bookRepository.findById(bookId).orElse(null);
        assertThat(updatedBook).isNotNull();
        assertThat(updatedBook.getStock()).isEqualTo(10);
    }

    @Test
    void testCategoryBasedRetrieval() throws Exception {
        BookRequest itRequest = new BookRequest(
                "Spring Boot 가이드", "김개발",
                new BigDecimal("25000"), 10, "IT"
        );

        BookRequest novelRequest = new BookRequest(
                "위대한 개츠비", "F. 스콧 피츠제럴드",
                new BigDecimal("12000"), 5, "소설"
        );

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novelRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/books").param("category", "IT"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category").value("IT"))
                .andExpect(jsonPath("$[0].title").value("Spring Boot 가이드"));
    }

    @Test
    void testBookSearch() throws Exception {
        BookRequest[] requests = {
                new BookRequest("Spring Boot 완전정복", "김스프링", new BigDecimal("30000"), 10, "IT"),
                new BookRequest("React 마스터하기", "이리액트", new BigDecimal("25000"), 8, "IT"),
                new BookRequest("Java 기초", "박자바", new BigDecimal("20000"), 12, "IT")
        };

        for (BookRequest request : requests) {
            mockMvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/books/search").param("keyword", "Spring"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Spring Boot 완전정복"));
    }

    @Test
    void testInsufficientStockException() throws Exception {
        BookRequest request = new BookRequest(
                "재고 부족 테스트", "테스트 저자",
                new BigDecimal("15000"), 3, "테스트");

        String responseJson = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        BookResponse createdBook = objectMapper.readValue(responseJson, BookResponse.class);
        Long bookId = createdBook.getId();

        mockMvc.perform(put("/api/books/{id}/stock", bookId)
                        .param("quantity", "5"))
                .andDo(print())
                .andExpect(status().isBadRequest());

        Book unchangedBook = bookRepository.findById(bookId).orElse(null);
        assertThat(unchangedBook).isNotNull();
        assertThat(unchangedBook.getStock())
                .isEqualTo(3);
    }

    @Test
    void testStockAvailabilityCheck() throws Exception {
        BookRequest inStockRequest = new BookRequest(
                "재고 있는 책", "저자1",
                new BigDecimal("15000"), 5, "IT");

        BookRequest outOfStockRequest = new BookRequest(
                "재고 없는 책", "저자2",
                new BigDecimal("20000"), 0, "IT");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inStockRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(outOfStockRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/books/availability"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}