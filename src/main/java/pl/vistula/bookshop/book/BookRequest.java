package pl.vistula.bookshop.book;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** JSON body for creating / updating a book. Invalid input -> 400 Bad Request. */
public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 120) String author,
        @Size(max = 1000) String description,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotNull @Min(0) Integer stock) {
}
