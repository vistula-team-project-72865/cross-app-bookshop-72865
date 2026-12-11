package pl.vistula.bookshop.product;

import org.springframework.web.bind.annotation.*;
import pl.vistula.bookshop.book.Book;
import pl.vistula.bookshop.book.BookService;

import java.util.List;

/**
 * The PUBLIC API used by the partner application.
 * It returns ONLY our own (local) products, never the partner's products,
 * so the two applications never call each other in a loop.
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin // read-only public data, safe to allow from any origin
public class ProductController {

    public static final String SUPPLIER = "Bookshop 72865";

    private final BookService books;

    public ProductController(BookService books) {
        this.books = books;
    }

    @GetMapping
    public List<ProductDto> list() {
        return books.findAll(null).stream().map(ProductController::toProduct).toList();
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable long id) {
        return toProduct(books.findById(id));
    }

    static ProductDto toProduct(Book b) {
        String description = "by " + b.getAuthor()
                + (b.getDescription() == null || b.getDescription().isBlank() ? "" : " – " + b.getDescription());
        return new ProductDto(b.getId(), b.getTitle(), description, b.getPrice(),
                "PLN", b.getStock(), "Books", SUPPLIER);
    }
}
