package num.library.adapter.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import num.library.core.domain.Book;
import num.library.core.service.BookService;
import num.library.core.port.BookRepository;
import num.library.adapter.persistence.JdbcBookRepository;

@WebServlet("/api/books")
public class BookApiServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private BookService bookService;

    @Override
    public void init() {
        BookRepository bookRepo = new JdbcBookRepository();
        this.bookService = new BookService(bookRepo);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        List<Book> books = bookService.getAllBooks();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            if (i > 0) json.append(",");
            json.append("{")
                .append("\"id\":").append(b.getId()).append(",")
                .append("\"title\":\"").append(escapeJson(b.getTitle())).append("\",")
                .append("\"author\":\"").append(escapeJson(b.getAuthor())).append("\",")
                .append("\"totalCopies\":").append(b.getTotalCopies()).append(",")
                .append("\"availableCopies\":").append(b.getAvailableCopies()).append(",")
                .append("\"available\":").append(b.isAvailable())
                .append("}");
        }
        json.append("]");
        PrintWriter out = resp.getWriter();
        out.print(json.toString());
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
