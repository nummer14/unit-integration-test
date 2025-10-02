package com.example.unit_integration_test_study.unit;

import com.example.unit_integration_test_study.dto.BookRequest;
import com.example.unit_integration_test_study.dto.BookResponse;
import com.example.unit_integration_test_study.entity.Book;
import com.example.unit_integration_test_study.repository.BookRepository;
import com.example.unit_integration_test_study.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class BookServiceUnitTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void testBookCreation() {
        BookRequest request = new BookRequest("테스트 도서", "테스트 저자",
                new BigDecimal("15000"), 10, "IT");

        Book savedBook = new Book();
        savedBook.setId(1L);
        savedBook.setTitle(request.getTitle());
        savedBook.setAuthor(request.getAuthor());
        savedBook.setPrice(request.getPrice());
        savedBook.setStock(request.getStock());
        savedBook.setCategory(request.getCategory());

        given(bookRepository.save(any(Book.class))).willReturn(savedBook);

        BookResponse response = bookService.createBook(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("테스트 도서");

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void testNonExistentBookRetrieval() {
        Long bookId = 1L;
        given(bookRepository.findById(bookId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBook(bookId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("도서를 찾을 수 없습니다: " + bookId);
    }

    @Test
    void testStockUpdate() {
        Long bookId = 1L;
        Book existingBook = new Book();
        existingBook.setId(bookId);
        existingBook.setStock(10);

        Book updatedBook = new Book();
        updatedBook.setId(bookId);
        updatedBook.setStock(7);

        given(bookRepository.findById(bookId)).willReturn(Optional.of(existingBook));
        given(bookRepository.save(any(Book.class))).willReturn(updatedBook);

        BookResponse response = bookService.updateStock(bookId, 3);

        assertThat(response.getStock()).isEqualTo(7);

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(bookCaptor.capture());

        Book capturedBook = bookCaptor.getValue();
        assertThat(capturedBook.getStock()).isEqualTo(7);
    }

    @Test
    void testBulkDiscountPriceCalculation() {
        List<Long> bookIds = Arrays.asList(1L, 2L);
        BigDecimal discountRate = new BigDecimal("0.1");

        Book book1 = new Book();
        book1.setPrice(new BigDecimal("10000"));

        Book book2 = new Book();
        book2.setPrice(new BigDecimal("20000"));

        given(bookRepository.findAllById(bookIds))
                .willReturn(Arrays.asList(book1, book2));

        BigDecimal totalDiscountPrice = bookService.calculateBulkDiscountPrice(bookIds, discountRate);

        assertThat(totalDiscountPrice).isEqualByComparingTo("27000"); // (10000 + 20000) * 0.9
    }
}