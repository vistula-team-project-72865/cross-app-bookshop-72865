package pl.vistula.bookshop.book;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** JSON returned by /api/books. */
public record BookResponse(Long id, String title, String author, String description,
                           BigDecimal price, int stock,
                           OffsetDateTime createdAt, OffsetDateTime updatedAt) {

    static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getDescription(),
                b.getPrice(), b.getStock(), b.getCreatedAt(), b.getUpdatedAt());
    }
}
