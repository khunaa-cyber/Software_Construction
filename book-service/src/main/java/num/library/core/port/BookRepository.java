package num.library.core.port;

import java.util.List;
import num.library.core.domain.Book;

public interface BookRepository {
    List<Book> findAll();
    Book findById(int id);
    void save(Book book);
    void update(Book book);
    void delete(int id);
    void decrementAvailable(int bookId);
    void incrementAvailable(int bookId);
}
