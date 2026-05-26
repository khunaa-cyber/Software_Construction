package num.library.core.service;

import java.util.List;
import num.library.core.domain.Book;
import num.library.core.port.BookRepository;

public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(int id) {
        return bookRepository.findById(id);
    }

    public void addBook(String title, String author, int copies) {
        Book book = new Book(0, title, author, copies, copies);
        bookRepository.save(book);
    }

    public void updateBook(int id, String title, String author, int totalCopies) {
        Book existing = bookRepository.findById(id);
        if (existing == null) throw new IllegalArgumentException("Book not found");
        int borrowed = existing.getTotalCopies() - existing.getAvailableCopies();
        int newAvailable = totalCopies - borrowed;
        if (newAvailable < 0) {
            throw new IllegalArgumentException("Oorchloh bolomjgu: " + borrowed);
        }
        existing.setTitle(title);
        existing.setAuthor(author);
        existing.setTotalCopies(totalCopies);
        existing.setAvailableCopies(newAvailable);
        bookRepository.update(existing);
    }

    public void deleteBook(int id) {
        bookRepository.delete(id);
    }
}
