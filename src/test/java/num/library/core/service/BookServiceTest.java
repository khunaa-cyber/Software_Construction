package num.library.core.service;

import static org.junit.Assert.*;
import org.junit.Test;

import num.library.core.domain.Book;

public class BookServiceTest {

    @Test
    public void testBookCreation() {
        Book book = new Book(1, "Java Programming", "James Gosling", 5, 5);
        assertEquals(1, book.getId());
        assertEquals("Java Programming", book.getTitle());
        assertEquals("James Gosling", book.getAuthor());
        assertEquals(5, book.getTotalCopies());
        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    public void testBookIsAvailable() {
        Book book = new Book(1, "Test Book", "Author", 3, 3);
        assertTrue(book.isAvailable());
    }

    @Test
    public void testBookNotAvailable() {
        Book book = new Book(1, "Test Book", "Author", 3, 0);
        assertFalse(book.isAvailable());
    }

    @Test
    public void testBreakTheBuild() {
        // This test will FAIL on purpose!
        assertEquals("This should fail", "But it won't match");
    }
}
