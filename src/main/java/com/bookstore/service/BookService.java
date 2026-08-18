package com.bookstore.service;

import com.bookstore.dto.BookDto;
import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.AuthorRepository;
import com.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public BookDto createBook(BookDto bookDto) {
        Book book = Book.builder()
                .title(bookDto.getTitle())
                .isbn(bookDto.getIsbn())
                .price(bookDto.getPrice())
                .quantity(bookDto.getQuantity())
                .publishedDate(bookDto.getPublishedDate())
                .author(authorRepository.findById(bookDto.getAuthorName())
                        .map(a -> a)
                        .orElseThrow(() -> new RuntimeException("Author not found")))
                .category(categoryRepository.findById(bookDto.getCategoryName())
                        .map(c -> c)
                        .orElseThrow(() -> new RuntimeException("Category not found")))
                .build();

        Book savedBook = bookRepository.save(book);
        return convertToDto(savedBook);
    }

    @Transactional(readOnly = true)
    public BookDto getBookById(Long id) {
        return bookRepository.findById(id)
                .map(this::convertToDto)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public BookDto getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .map(this::convertToDto)
                .orElseThrow(() -> new RuntimeException("Book not found with isbn: " + isbn));
    }

    @Transactional(readOnly = true)
    public java.util.List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookDto updateBook(Long id, BookDto bookDto) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        existing.setTitle(bookDto.getTitle());
        existing.setIsbn(bookDto.getIsbn());
        existing.setPrice(bookDto.getPrice());
        existing.setQuantity(bookDto.getQuantity());
        existing.setPublishedDate(bookDto.getPublishedDate());

        Book updated = bookRepository.save(existing);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    private BookDto convertToDto(Book book) {
        return BookDto.builder()
                .id(book.getId())
                .title(book.getTitle())
                .isbn(book.getIsbn())
                .price(book.getPrice())
                .quantity(book.getQuantity())
                .publishedDate(book.getPublishedDate())
                .authorName(book.getAuthor() != null ? book.getAuthor().getFirstName() + " " + book.getAuthor().getLastName() : null)
                .categoryName(book.getCategory() != null ? book.getCategory().getName() : null)
                .build();
    }
}