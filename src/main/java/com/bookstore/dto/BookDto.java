package com.bookstore.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDto {
    private Long id;
    private String title;
    private String isbn;
    private BigDecimal price;
    private Integer quantity;
    private LocalDate publishedDate;
    private String authorName;
    private String categoryName;
}