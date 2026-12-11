package pl.vistula.bookshop.book;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.bookshop.common.NotFoundException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll(String q) {
        if (q == null || q.isBlank()) {
            return repository.findAllByOrderByTitleAsc();
        }
        return repository.search(q.trim());
    }

    public Book findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    @Transactional
    public Book create(BookRequest r) {
        return repository.save(new Book(r.title().trim(), r.author().trim(), r.description(), r.price(), r.stock()));
    }

    @Transactional
    public Book update(long id, BookRequest r) {
        Book book = findById(id);
        book.update(r.title().trim(), r.author().trim(), r.description(), r.price(), r.stock());
        return book; // saved automatically at the end of the transaction
    }

    @Transactional
    public void delete(long id) {
        repository.delete(findById(id));
    }
}
