package num.library.adapter.web;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import num.library.core.domain.Book;
import num.library.core.domain.User;

@WebServlet(WebConstants.REDIRECT_USER_BOOKS)
public class UserBookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = ServletHelper.getLoggedInUser(request, response);
        if (user == null) return;
        String apiUrl = System.getenv("BOOK_API_URL");
        if (apiUrl == null) apiUrl = "http://book-service:8080/api/books";
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest apiRequest = HttpRequest.newBuilder().uri(URI.create(apiUrl)).GET().build();
            HttpResponse<String> apiResponse = client.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            List<Book> books = parseBooks(apiResponse.body());
            request.setAttribute("books", books);
            request.setAttribute("user", user);
            request.getRequestDispatcher(WebConstants.VIEW_USER_BOOKS).forward(request, response);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Book API call interrupted", e);
        }
    }

    private List<Book> parseBooks(String json) {
        List<Book> books = new ArrayList<>();
        if (json == null || json.trim().equals("[]")) return books;
        json = json.trim();
        if (json.startsWith("[")) json = json.substring(1);
        if (json.endsWith("]")) json = json.substring(0, json.length() - 1);
        String[] items = json.split("\\},\\s*\\{");
        for (String item : items) {
            item = item.replace("{", "").replace("}", "").trim();
            if (item.isEmpty()) continue;
            int id = 0; String title = ""; String author = ""; int totalCopies = 0; int availableCopies = 0;
            String[] fields = item.split(",(?=\\s*\")");
            for (String field : fields) {
                field = field.trim();
                if (field.startsWith("\"id\"")) id = Integer.parseInt(field.split(":")[1].trim());
                else if (field.startsWith("\"title\"")) title = extractStringValue(field);
                else if (field.startsWith("\"author\"")) author = extractStringValue(field);
                else if (field.startsWith("\"totalCopies\"")) totalCopies = Integer.parseInt(field.split(":")[1].trim());
                else if (field.startsWith("\"availableCopies\"")) availableCopies = Integer.parseInt(field.split(":")[1].trim());
            }
            books.add(new Book(id, title, author, totalCopies, availableCopies));
        }
        return books;
    }

    private String extractStringValue(String field) {
        int colonIdx = field.indexOf(":");
        String value = field.substring(colonIdx + 1).trim();
        if (value.startsWith("\"")) value = value.substring(1);
        if (value.endsWith("\"")) value = value.substring(0, value.length() - 1);
        return value;
    }
}
