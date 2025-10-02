package com.example.unit_integration_test_study.slice;

import com.example.unit_integration_test_study.entity.Book;
import com.example.unit_integration_test_study.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
public class BookRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void testBookRetrievalByCategory() {
        Book itBook = createBook("Spring Boot", "김철수", "IT");
        Book novelBook = createBook("해리포터", "J.K. 롤링", "소설");

        entityManager.persistAndFlush(itBook);
        entityManager.persistAndFlush(novelBook);

        List<Book> itBooks = bookRepository.findByCategory("소설");

        assertThat(itBooks).hasSize(1);
        assertThat(itBooks.get(0).getTitle()).isEqualTo("해리포터");
    }

    @Test
    void testInStockBookRetrieval() {
        Book inStockBook = createBook("재고 있음", "저자1", "IT");
        inStockBook.setStock(5);

        Book outOfStockBook = createBook("재고 없음", "저자2", "IT");
        outOfStockBook.setStock(0);

        entityManager.persistAndFlush(inStockBook);
        entityManager.persistAndFlush(outOfStockBook);

        List<Book> availableBooks = bookRepository.findByStockGreaterThan(0);

        assertThat(availableBooks).hasSize(1);
        assertThat(availableBooks.get(0).getTitle()).isEqualTo("재고 있음");
    }

    @Test
    void testBookRetrievalByPriceRange() {
        Book cheapBook = createBook("저렴한 책", "저자1", "IT");
        cheapBook.setPrice(new BigDecimal("5000"));

        Book expensiveBook = createBook("비싼 책", "저자2", "IT");
        expensiveBook.setPrice(new BigDecimal("50000"));

        entityManager.persistAndFlush(cheapBook);
        entityManager.persistAndFlush(expensiveBook);

        List<Book> affordableBooks = bookRepository.findByPriceRange(new BigDecimal("0"), new BigDecimal("10000"));

        assertThat(affordableBooks).hasSize(1);
        assertThat(affordableBooks.get(0).getTitle()).isEqualTo("저렴한 책");
    }

    @Test
    void testTitleSearchFunctionality() {
        Book springBook = createBook("Spring Boot 완전정복", "김개발", "IT");
        Book reactBook = createBook("React 마스터하기", "이프론트", "IT");

        entityManager.persistAndFlush(springBook);
        entityManager.persistAndFlush(reactBook);

        List<Book> searchResults = bookRepository.findByTitleContainingIgnoreCase("spring");

        assertThat(searchResults).hasSize(1);
        assertThat(searchResults.get(0).getTitle()).contains("Spring");
    }

    @Test
    void testOutOfStockBookCount() {
        Book book1 = createBook("책1", "저자1", "IT");
        book1.setStock(0);

        Book book2 = createBook("책2", "저자2", "IT");
        book2.setStock(0);

        Book book3 = createBook("책3", "저자3", "IT");
        book3.setStock(5);

        entityManager.persistAndFlush(book1);
        entityManager.persistAndFlush(book2);
        entityManager.persistAndFlush(book3);

        long outOfStockCount = bookRepository.countOutOfStockBooks();

        assertThat(outOfStockCount).isEqualTo(2);
    }

    private Book createBook(String title, String author, String category)
    {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
        book.setPrice(new BigDecimal("15000"));
        book.setStock(10);
        return book;
    }
}